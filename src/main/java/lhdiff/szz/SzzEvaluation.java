package lhdiff.szz;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Compares our tracker-based approach with git blame on a repository whose bug-introducing
 * commits are known.
 *
 * <pre>  java lhdiff.szz.SzzEvaluation &lt;repo&gt; &lt;groundTruth.tsv&gt;</pre>
 *
 * Ground truth file: one line per fix commit, "fix subject &lt;TAB&gt; introducing subject(s)"
 * with several introducing subjects separated by " | ". Lines starting with # are ignored.
 *
 * All approaches use the same fix commits and the same fixed lines, so only the tracing step
 * differs. Precision = correct candidates / all candidates; recall = true introducing commits
 * found / all true introducing commits.
 */
public class SzzEvaluation {

    public static void main(String[] args) throws Exception {
        if (args.length != 2) {
            System.err.println("Usage: java lhdiff.szz.SzzEvaluation <repo> <groundTruth.tsv>");
            System.exit(1);
        }
        GitRepo git = new GitRepo(new File(args[0]));
        Map<String, String> bySubject = new HashMap<>();
        for (GitRepo.Commit c : git.commits()) {
            bySubject.put(c.subject, c.hash);
        }
        Map<String, Set<String>> truth = new LinkedHashMap<>();
        for (String line : Files.readAllLines(new File(args[1]).toPath(), StandardCharsets.UTF_8)) {
            if (line.isBlank() || line.startsWith("#")) {
                continue;
            }
            String[] parts = line.split("\t");
            String fix = require(bySubject, parts[0].trim());
            Set<String> intro = new LinkedHashSet<>();
            for (String s : parts[1].split(" \\| ")) {
                intro.add(require(bySubject, s.trim()));
            }
            truth.put(fix, intro);
        }

        BugIntroducingFinder finder = new BugIntroducingFinder(git);
        List<String> fixesFound = new ArrayList<>();
        for (GitRepo.Commit c : finder.fixCommits()) {
            fixesFound.add(c.hash);
        }

        String[] names = {"git blame", "git blame -w -M", "Ours (line tracker)"};
        int[] tp = new int[3];
        int[] predicted = new int[3];
        int[] fixesCorrect = new int[3];
        int relevant = 0;

        System.out.printf("%-48s %-14s %-14s %-14s%n", "Fix commit", "blame", "blame -w -M", "ours");
        for (Map.Entry<String, Set<String>> e : truth.entrySet()) {
            String fix = e.getKey();
            Set<String> expected = e.getValue();
            relevant += expected.size();
            List<Set<String>> results = new ArrayList<>();
            if (fixesFound.contains(fix)) {
                results.add(blame(git, finder, fix));
                results.add(blame(git, finder, fix, "-w", "-M"));
                results.add(finder.candidates(fix));
            } else {
                for (int k = 0; k < 3; k++) {
                    results.add(new LinkedHashSet<>()); // fix not recognized by its message
                }
            }
            String[] cells = new String[3];
            for (int k = 0; k < 3; k++) {
                Set<String> got = results.get(k);
                int hit = 0;
                for (String h : got) {
                    if (expected.contains(h)) {
                        hit++;
                    }
                }
                tp[k] += hit;
                predicted[k] += got.size();
                if (got.equals(expected)) {
                    fixesCorrect[k]++;
                }
                cells[k] = hit + "/" + expected.size() + (got.size() > hit ? " +" + (got.size() - hit) + " wrong" : "");
            }
            String subject = git.subject(fix);
            System.out.printf("%-48s %-14s %-14s %-14s%n",
                    subject.length() > 47 ? subject.substring(0, 47) : subject, cells[0], cells[1], cells[2]);
        }

        System.out.println();
        System.out.printf("%-22s %12s %10s %10s%n", "Approach", "Exact fixes", "Precision", "Recall");
        for (int k = 0; k < 3; k++) {
            double precision = predicted[k] == 0 ? 0 : 100.0 * tp[k] / predicted[k];
            double recall = relevant == 0 ? 0 : 100.0 * tp[k] / relevant;
            System.out.printf("%-22s %8d/%-3d %9.1f%% %9.1f%%%n", names[k], fixesCorrect[k], truth.size(),
                    precision, recall);
        }
    }

    private static Set<String> blame(GitRepo git, BugIntroducingFinder finder, String fix, String... options)
            throws IOException {
        Set<String> out = new LinkedHashSet<>();
        Map<String, String[]> cache = new HashMap<>();
        for (BugIntroducingFinder.FixedLine fl : finder.fixedLines(fix)) {
            String[] blamed = cache.computeIfAbsent(fl.path, p -> {
                try {
                    return git.blame(fix + "^", p, options);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            });
            out.add(expand(git, blamed[fl.line - 1]));
        }
        return out;
    }

    /** git blame may print abbreviated boundary hashes; expand them to full hashes. */
    private static String expand(GitRepo git, String hash) throws IOException {
        if (hash.length() == 40) {
            return hash;
        }
        for (GitRepo.Commit c : git.commits()) {
            if (c.hash.startsWith(hash)) {
                return c.hash;
            }
        }
        return hash;
    }

    private static String require(Map<String, String> bySubject, String subject) {
        String h = bySubject.get(subject);
        if (h == null) {
            throw new IllegalArgumentException("No commit with subject: " + subject
                    + "\nKnown subjects: " + Arrays.toString(bySubject.keySet().toArray()));
        }
        return h;
    }
}
