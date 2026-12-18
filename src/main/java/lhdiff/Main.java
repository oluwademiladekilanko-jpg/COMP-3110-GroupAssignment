package lhdiff;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Command-line entry point.
 *
 * <pre>
 *   java lhdiff.Main [--config NAME] &lt;oldFile&gt; &lt;newFile&gt;
 * </pre>
 *
 * Prints one line per line of the old file: "oldLine newLine", one-based, with -1 when the old
 * line has no counterpart in the new file. The default configuration is "full".
 */
public class Main {

    public static void main(String[] args) {
        List<String> rest = new ArrayList<>(Arrays.asList(args));
        Options options = Options.full();
        int idx = rest.indexOf("--config");
        if (idx >= 0) {
            if (idx + 1 >= rest.size()) {
                usage();
            }
            try {
                options = Options.preset(rest.get(idx + 1));
            } catch (IllegalArgumentException e) {
                System.err.println(e.getMessage());
                System.exit(1);
            }
            rest.remove(idx + 1);
            rest.remove(idx);
        }
        if (rest.size() != 2) {
            usage();
        }

        try {
            List<String> oldLines = FileReaderUtil.readLines(rest.get(0));
            List<String> newLines = FileReaderUtil.readLines(rest.get(1));
            System.out.println("Old New");
            for (LineMapping m : new LHDiff(options).map(oldLines, newLines)) {
                System.out.println(m);
            }
        } catch (IOException e) {
            System.err.println("Could not read file: " + e.getMessage());
            System.exit(1);
        }
    }

    private static void usage() {
        System.err.println("Usage: java lhdiff.Main [--config NAME] <oldFile> <newFile>");
        System.err.println("  NAME is one of " + Options.presetNames() + " (default: full)");
        System.exit(1);
    }
}
