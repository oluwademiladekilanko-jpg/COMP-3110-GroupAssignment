package lhdiff.eval;

import java.io.File;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lhdiff.FileReaderUtil;
import lhdiff.LHDiff;
import lhdiff.LineMapping;

/**
 * Runs LHDiff on every file pair in one or more dataset folders and compares
 * the result with the expected mappings in the XML files.
 *
 * Usage: java lhdiff.eval.Evaluator [-v] <datasetFolder> [<datasetFolder> ...]
 *   -v  also print every incorrect mapping (useful for the report's error analysis)
 */
public class Evaluator {

    private static boolean verbose = false;

    public static void main(String[] args) throws Exception {
        List<String> folders = new java.util.ArrayList<>(Arrays.asList(args));
        if (folders.remove("-v")) {
            verbose = true;
        }
        if (folders.isEmpty()) {
            System.err.println("Usage: java lhdiff.eval.Evaluator [-v] <datasetFolder> [<datasetFolder> ...]");
            System.exit(1);
        }

        System.out.printf("%-20s %7s %8s %10s %9s%n", "Dataset", "Total", "Correct", "Incorrect", "Accuracy");
        int allTotal = 0, allCorrect = 0;
        for (String folder : folders) {
            int[] result = evaluateFolder(new File(folder));
            allTotal += result[0];
            allCorrect += result[1];
            printRow(new File(folder).getName(), result[0], result[1]);
        }
        if (folders.size() > 1) {
            printRow("Combined", allTotal, allCorrect);
        }
    }

    /** Returns {total, correct} for every XML file in the folder. */
    private static int[] evaluateFolder(File folder) throws Exception {
        File[] xmlFiles = folder.listFiles((d, name) -> name.toLowerCase().endsWith(".xml"));
        if (xmlFiles == null || xmlFiles.length == 0) {
            System.err.println("No XML files found in " + folder);
            return new int[] {0, 0};
        }
        Arrays.sort(xmlFiles);

        LHDiff lhdiff = new LHDiff();
        int total = 0, correct = 0;

        for (File xml : xmlFiles) {
            for (GroundTruthParser.FilePair pair : GroundTruthParser.parse(xml)) {
                if (!pair.oldFile.exists() || !pair.newFile.exists()) {
                    System.err.println("Skipping missing file pair: " + pair.oldFile.getName()
                            + " / " + pair.newFile.getName());
                    continue;
                }

                // Run our tool and store its answers as oldLine -> newLine
                List<LineMapping> predicted = lhdiff.map(
                        FileReaderUtil.readLines(pair.oldFile.getPath()),
                        FileReaderUtil.readLines(pair.newFile.getPath()));
                Map<Integer, Integer> answer = new HashMap<>();
                for (LineMapping m : predicted) {
                    answer.put(m.getOldLine(), m.getNewLine());
                }

                // Compare with the ground truth. A missing prediction counts as incorrect.
                for (GroundTruthParser.Expected e : pair.expected) {
                    total++;
                    Integer got = answer.get(e.oldLine);
                    if (got != null && got == e.newLine) {
                        correct++;
                    } else if (verbose) {
                        System.out.printf("  WRONG %s -> %s  line %d: expected %d, got %s%n",
                                pair.oldFile.getName(), pair.newFile.getName(),
                                e.oldLine, e.newLine, got == null ? "nothing" : got.toString());
                    }
                }
            }
        }
        return new int[] {total, correct};
    }

    private static void printRow(String name, int total, int correct) {
        double accuracy = total == 0 ? 0 : 100.0 * correct / total;
        System.out.printf("%-20s %7d %8d %10d %8.2f%%%n", name, total, correct, total - correct, accuracy);
    }
}