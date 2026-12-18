package lhdiff.szz;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import lhdiff.LHDiff;
import lhdiff.Options;
import lhdiff.Preprocessor;

/**
 * Bonus task: finds bug-introducing commits from bug-fixing commits (an SZZ-style approach,
 * Sliwerski, Zimmermann and Zeller, MSR 2005) using our line tracker instead of git blame.
 *
 * <ol>
 *   <li>Fix commits: commits whose subject matches {@link #FIX_PATTERN}.</li>
 *   <li>Fixed lines: lines of the file before the fix that the tracker maps to -1, or to a line
 *       whose normalized text differs. Blank and brace-only lines are ignored.</li>
 *   <li>Tracing: walk back through the commits that changed the file. For each pair of
 *       consecutive versions, run the tracker and look for the line's predecessor. When there is
 *       none, or its normalized text differs, the newer commit introduced the line.</li>
 * </ol>
 *
 * Because normalization ignores whitespace and comments, a line that was only moved, re-indented
 * or commented is followed past that commit, where git blame would stop.
 *
 * <pre>  java lhdiff.szz.BugIntroducingFinder &lt;pathToGitRepository&gt;</pre>
 */
public class BugIntroducingFinder {

    /** Commit subjects that mark a bug fix. */
    public static final Pattern FIX_PATTERN =
            Pattern.compile("(?i)\\b(fix(e[sd])?|bug|defect|patch)\\b|#[0-9]+");

    /** One fixed line: the commit and the line number (1-based) in the version before the fix. */
    public static final class FixedLine {
        public final String path;
        public final int line;
        public final String text;

        FixedLine(String path, int line, String text) {
            this.path = path;
            this.line = line;
            this.text = text;
        }
    }

    private final GitRepo git;
    private final LHDiff tracker = new LHDiff(Options.full());
    private final Preprocessor normalizer = new Preprocessor(Preprocessor.Mode.KEEP_OPERATORS, true);
    private final Map<String, int[]> mappingCache = new HashMap<>();

    public BugIntroducingFinder(GitRepo git) {
        this.git = git;
    }

    public static void main(String[] args) throws Exception {
        if (args.length != 1) {
            System.err.println("Usage: java lhdiff.szz.BugIntroducingFinder <pathToGitRepository>");
            System.exit(1);
        }
        GitRepo git = new GitRepo(new File(args[0]));
        BugIntroducingFinder finder = new BugIntroducingFinder(git);
        for (GitRepo.Commit fix : finder.fixCommits()) {
            System.out.println("Fix " + fix);
            Map<String, List<FixedLine>> found = finder.findForFix(fix.hash);
            if (found.isEmpty()) {
                System.out.println("    no changed lines to trace (the fix only adds code)");
            }
            for (Map.Entry<String, List<FixedLine>> e : found.entrySet()) {
                System.out.println("    introduced by " + e.getKey().substring(0, 8) + " "
                        + git.subject(e.getKey()));
                for (FixedLine fl : e.getValue()) {
                    System.out.println("        " + fl.path + ":" + fl.line + "  " + fl.text.trim());
                }
            }
        }
    }

    /** Commits whose subject marks them as bug fixes, oldest first. */
    public List<GitRepo.Commit> fixCommits() throws IOException {
        List<GitRepo.Commit> out = new ArrayList<>();
        for (GitRepo.Commit c : git.commits()) {
            if (FIX_PATTERN.matcher(c.subject).find() && git.hasParent(c.hash)) {
                out.add(c);
            }
        }
        return out;
    }

    /** Lines changed or deleted by a fix, in the version of each file just before the fix. */
    public List<FixedLine> fixedLines(String fix) throws IOException {
        List<FixedLine> out = new ArrayList<>();
        String parent = fix + "^";
        for (GitRepo.ChangedFile f : git.changedFiles(fix)) {
            List<String> before = git.fileAt(parent, f.oldPath);
            List<String> after = git.fileAt(fix, f.newPath);
            int[] map = tracker.mapIndices(before, after);
            for (int i = 0; i < before.size(); i++) {
                String norm = normalizer.normalize(before.get(i));
                if (norm.isEmpty() || norm.equals("{") || norm.equals("}")) {
                    continue; // cosmetic lines are not traced
                }
                boolean changed = map[i] == -1 || !norm.equals(normalizer.normalize(after.get(map[i])));
                if (changed) {
                    out.add(new FixedLine(f.oldPath, i + 1, before.get(i)));
                }
            }
        }
        return out;
    }

    /** Candidate bug-introducing commits for one fix, each with the fixed lines it introduced. */
    public Map<String, List<FixedLine>> findForFix(String fix) throws IOException {
        Map<String, List<FixedLine>> result = new LinkedHashMap<>();
        for (FixedLine fl : fixedLines(fix)) {
            String introducer = trace(fix + "^", fl.path, fl.line - 1);
            result.computeIfAbsent(introducer, k -> new ArrayList<>()).add(fl);
        }
        return result;
    }

    /** All candidate commits for a fix (convenience for evaluation). */
    public Set<String> candidates(String fix) throws IOException {
        return new LinkedHashSet<>(findForFix(fix).keySet());
    }

    /**
     * Follows one line back from {@code start} and returns the commit that introduced it in its
     * current form.
     */
    String trace(String start, String path, int lineIndex) throws IOException {
        List<String[]> history = git.history(start, path);
        if (history.isEmpty()) {
            throw new IOException("No history for " + path);
        }
        String[] v = history.get(0);
        int line = lineIndex;
        for (int i = 1; i < history.size(); i++) {
            String[] p = history.get(i);
            List<String> older = git.fileAt(p[0], p[1]);
            List<String> newer = git.fileAt(v[0], v[1]);
            int[] map = mapping(p, v, older, newer);
            int predecessor = -1;
            for (int k = 0; k < map.length; k++) {
                if (map[k] == line) {
                    predecessor = k;
                    break;
                }
            }
            if (predecessor == -1
                    || !normalizer.normalize(older.get(predecessor)).equals(normalizer.normalize(newer.get(line)))) {
                return v[0];
            }
            v = p;
            line = predecessor;
        }
        return v[0]; // the line was there when the file was created
    }

    private int[] mapping(String[] older, String[] newer, List<String> a, List<String> b) {
        String key = older[0] + ":" + older[1] + ">" + newer[0] + ":" + newer[1];
        return mappingCache.computeIfAbsent(key, k -> tracker.mapIndices(a, b));
    }
}
