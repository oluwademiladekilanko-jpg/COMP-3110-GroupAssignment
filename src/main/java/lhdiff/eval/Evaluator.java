package lhdiff.eval;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lhdiff.FileReaderUtil;
import lhdiff.LHDiff;
import lhdiff.LineMapping;
import lhdiff.Options;

/**
 * Runs LHDiff on every file pair in one or more dataset folders and compares the result with the
 * expected mappings in the XML files.
 *
 * <pre>
 * Usage: java lhdiff.eval.Evaluator [-v] [--config NAME | --compare] &lt;datasetFolder&gt; ...
 *   -v         also print every incorrect mapping
 *   --config   run one configuration (default: full)
 *   --compare  run every configuration and print one table each
 * </pre>
 *
 * Errors are classified with Reiss's categories: change (mapped to the wrong line), spurious
 * (mapped although the line was deleted) and eliminate (reported deleted although it still
 * exists). A missing prediction counts as incorrect.
 */
public class Evaluator {

    /** Counts for one dataset. */
    public static class Result {
        public int total;
        public int correct;
        public int change;
        public int spurious;
        public int eliminate;

        void add(Result o) {
            total += o.total;
            correct += o.correct;
            change += o.change;
            spurious += o.spurious;
            eliminate += o.eliminate;
        }

        public double accuracy() {
            return total == 0 ? 0 : 100.0 * correct / total;
        }
    }

    public static void main(String[] args) throws Exception {
        List<String> folders = new ArrayList<>(Arrays.asList(args));
        boolean verbose = folders.remove("-v");
        boolean compare = folders.remove("--compare");
        List<String> configs = new ArrayList<>();
        int idx = folders.indexOf("--config");
        if (idx >= 0 && idx + 1 < folders.size()) {
            configs.add(folders.get(idx + 1));
            folders.remove(idx + 1);
            folders.remove(idx);
        }
        if (compare) {
            configs = Options.presetNames();
        } else if (configs.isEmpty()) {
            configs.add("full");
        }
        if (folders.isEmpty()) {
            System.err.println("Usage: java lhdiff.eval.Evaluator [-v] [--config NAME | --compare] <datasetFolder> ...");
            System.exit(1);
        }

        for (String config : configs) {
            LHDiff lhdiff = new LHDiff(Options.preset(config));
            System.out.println("Configuration: " + config);
            System.out.printf("%-14s %6s %8s %10s %9s   %6s %8s %9s%n",
                    "Dataset", "Total", "Correct", "Incorrect", "Accuracy", "Change", "Spurious", "Eliminate");
            Result all = new Result();
            for (String folder : folders) {
                Result r = evaluateFolder(new File(folder), lhdiff, verbose);
                all.add(r);
                printRow(new File(folder).getName(), r);
            }
            if (folders.size() > 1) {
                printRow("Combined", all);
            }
            System.out.println();
        }
    }

    /** Evaluates every XML file in the folder. */
    public static Result evaluateFolder(File folder, LHDiff lhdiff, boolean verbose) throws Exception {
        Result result = new Result();
        File[] xmlFiles = folder.listFiles((d, name) -> name.toLowerCase().endsWith(".xml"));
        if (xmlFiles == null || xmlFiles.length == 0) {
            System.err.println("No XML files found in " + folder);
            return result;
        }
        Arrays.sort(xmlFiles);

        for (File xml : xmlFiles) {
            for (GroundTruthParser.FilePair pair : GroundTruthParser.parse(xml)) {
                if (!pair.oldFile.exists() || !pair.newFile.exists()) {
                    System.err.println("Skipping missing file pair: " + pair.oldFile.getName()
                            + " / " + pair.newFile.getName());
                    continue;
                }
                List<LineMapping> predicted = lhdiff.map(
                        FileReaderUtil.readLines(pair.oldFile.getPath()),
                        FileReaderUtil.readLines(pair.newFile.getPath()));
                Map<Integer, Integer> answer = new HashMap<>();
                for (LineMapping m : predicted) {
                    answer.put(m.getOldLine(), m.getNewLine());
                }

                for (GroundTruthParser.Expected e : pair.expected) {
                    result.total++;
                    Integer got = answer.get(e.oldLine);
                    if (got != null && got == e.newLine) {
                        result.correct++;
                        continue;
                    }
                    if (e.newLine == -1) {
                        result.spurious++;
                    } else if (got == null || got == -1) {
                        result.eliminate++;
                    } else {
                        result.change++;
                    }
                    if (verbose) {
                        System.out.printf("  WRONG %s -> %s  line %d: expected %d, got %s%n",
                                pair.oldFile.getName(), pair.newFile.getName(),
                                e.oldLine, e.newLine, got == null ? "nothing" : got.toString());
                    }
                }
            }
        }
        return result;
    }

    private static void printRow(String name, Result r) {
        System.out.printf("%-14s %6d %8d %10d %8.2f%%   %6d %8d %9d%n", name, r.total, r.correct,
                r.total - r.correct, r.accuracy(), r.change, r.spurious, r.eliminate);
    }
}
