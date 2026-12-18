package lhdiff.szz;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Thin wrapper that runs git commands in one repository and returns their output. */
public class GitRepo {

    /** A commit with its full hash and subject line. */
    public static final class Commit {
        public final String hash;
        public final String subject;

        Commit(String hash, String subject) {
            this.hash = hash;
            this.subject = subject;
        }

        public String shortHash() {
            return hash.substring(0, Math.min(8, hash.length()));
        }

        @Override
        public String toString() {
            return shortHash() + " " + subject;
        }
    }

    /** One file changed by a commit: its path before and after the commit. */
    public static final class ChangedFile {
        public final String oldPath;
        public final String newPath;

        ChangedFile(String oldPath, String newPath) {
            this.oldPath = oldPath;
            this.newPath = newPath;
        }
    }

    private final File dir;
    private final Map<String, List<String>> fileCache = new HashMap<>();
    private final Map<String, String> subjects = new HashMap<>();

    public GitRepo(File dir) {
        this.dir = dir;
    }

    /** All commits, oldest first. */
    public List<Commit> commits() throws IOException {
        List<Commit> out = new ArrayList<>();
        for (String line : run("git", "log", "--reverse", "--format=%H%x09%s")) {
            int tab = line.indexOf('\t');
            if (tab > 0) {
                Commit c = new Commit(line.substring(0, tab), line.substring(tab + 1));
                subjects.put(c.hash, c.subject);
                out.add(c);
            }
        }
        return out;
    }

    public String subject(String hash) throws IOException {
        if (!subjects.containsKey(hash)) {
            List<String> s = run("git", "log", "-1", "--format=%s", hash);
            subjects.put(hash, s.isEmpty() ? "" : s.get(0));
        }
        return subjects.get(hash);
    }

    /** True if the commit has a parent (the first commit has none). */
    public boolean hasParent(String hash) throws IOException {
        List<String> parents = run("git", "log", "-1", "--format=%P", hash);
        return !parents.isEmpty() && !parents.get(0).trim().isEmpty();
    }

    /** Files modified or renamed by the commit (added and deleted files are skipped). */
    public List<ChangedFile> changedFiles(String hash) throws IOException {
        List<ChangedFile> out = new ArrayList<>();
        for (String line : run("git", "diff-tree", "--no-commit-id", "-r", "-M", "--name-status", hash)) {
            String[] parts = line.split("\t");
            if (parts.length == 2 && parts[0].equals("M")) {
                out.add(new ChangedFile(parts[1], parts[1]));
            } else if (parts.length == 3 && parts[0].startsWith("R")) {
                out.add(new ChangedFile(parts[1], parts[2]));
            }
        }
        return out;
    }

    /** Contents of a file at a commit, as lines. */
    public List<String> fileAt(String hash, String path) throws IOException {
        String key = hash + ":" + path;
        List<String> cached = fileCache.get(key);
        if (cached == null) {
            cached = run("git", "show", key);
            fileCache.put(key, cached);
        }
        return cached;
    }

    /**
     * Commits that changed the file, newest first, starting at {@code start} and following
     * renames. Each entry is {commitHash, pathAtThatCommit}.
     */
    public List<String[]> history(String start, String path) throws IOException {
        List<String[]> out = new ArrayList<>();
        String current = null;
        for (String line : run("git", "log", "--follow", "--format=%H", "--name-only", start, "--", path)) {
            if (line.matches("[0-9a-f]{40}")) {
                current = line;
            } else if (!line.isEmpty() && current != null) {
                out.add(new String[] {current, line});
                current = null;
            }
        }
        return out;
    }

    /**
     * git blame for every line of a file at a commit. Returns commit hashes indexed by 0-based
     * line number. Extra options such as -w and -M can be passed.
     */
    public String[] blame(String hash, String path, String... options) throws IOException {
        List<String> cmd = new ArrayList<>(Arrays.asList("git", "blame", "-l", "-s"));
        cmd.addAll(Arrays.asList(options));
        cmd.addAll(Arrays.asList(hash, "--", path));
        List<String> lines = run(cmd.toArray(new String[0]));
        String[] out = new String[lines.size()];
        for (int i = 0; i < lines.size(); i++) {
            String sha = lines.get(i).split(" ", 2)[0];
            out[i] = sha.startsWith("^") ? sha.substring(1) : sha;
        }
        return out;
    }

    private List<String> run(String... command) throws IOException {
        File errFile = File.createTempFile("git-err", ".txt");
        try {
            ProcessBuilder pb = new ProcessBuilder(command).directory(dir)
                    .redirectError(ProcessBuilder.Redirect.to(errFile));
            Process p = pb.start();
            byte[] out;
            try (InputStream in = p.getInputStream()) {
                out = readAll(in);
            }
            int code = p.waitFor();
            if (code != 0) {
                String err = new String(java.nio.file.Files.readAllBytes(errFile.toPath()), StandardCharsets.UTF_8);
                throw new IOException(String.join(" ", command) + " failed: " + err.trim());
            }
            String text = new String(out, StandardCharsets.UTF_8);
            if (text.isEmpty()) {
                return new ArrayList<>();
            }
            List<String> lines = new ArrayList<>(Arrays.asList(text.split("\\r?\\n", -1)));
            if (!lines.isEmpty() && lines.get(lines.size() - 1).isEmpty()) {
                lines.remove(lines.size() - 1); // trailing newline
            }
            return lines;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("interrupted", e);
        } finally {
            errFile.delete();
        }
    }

    private static byte[] readAll(InputStream in) throws IOException {
        ByteArrayOutputStream buf = new ByteArrayOutputStream();
        byte[] chunk = new byte[8192];
        int n;
        while ((n = in.read(chunk)) > 0) {
            buf.write(chunk, 0, n);
        }
        return buf.toByteArray();
    }
}
