package lhdiff;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * Maps each line of an old file to its line in a new file, or to -1 when it has no counterpart.
 *
 * <p>Pipeline (Steps 1-5 follow LHDiff, Asaduzzaman et al., ICSM 2013):
 * <ol>
 *   <li>Preprocessing - normalize every line ({@link Preprocessor})</li>
 *   <li>Unchanged lines - LCS over normalized lines ({@link DiffDetector})</li>
 *   <li>Candidates - top-k SimHash matches for each unmatched line ({@link CandidateGenerator})</li>
 *   <li>Conflict resolution - exact scores, threshold, one-to-one ({@link ConflictResolver})</li>
 *   <li>Line splits ({@link LineSplitDetector}) and, as an extension, merges
 *       ({@link LineMergeDetector})</li>
 *   <li>Output - one {@link LineMapping} per old line</li>
 * </ol>
 */
public class LHDiff {

    private final Options options;

    public LHDiff() {
        this(Options.full());
    }

    public LHDiff(Options options) {
        this.options = options;
    }

    public Options getOptions() {
        return options;
    }

    public List<LineMapping> map(List<String> oldLines, List<String> newLines) {
        int[] result = mapIndices(oldLines, newLines);
        List<LineMapping> mappings = new ArrayList<>(result.length);
        for (int i = 0; i < result.length; i++) {
            mappings.add(new LineMapping(i + 1, result[i] == -1 ? -1 : result[i] + 1));
        }
        return mappings;
    }

    /** Same as {@link #map} but with 0-based indices; -1 means no counterpart. */
    public int[] mapIndices(List<String> oldLines, List<String> newLines) {
        // Step 1: preprocessing
        Preprocessor pre = new Preprocessor(options.normalization, options.stripComments);
        List<String> oldNorm = pre.normalizeAll(oldLines);
        List<String> newNorm = pre.normalizeAll(newLines);

        // Step 2: unchanged lines
        int[] mapping = new DiffDetector().match(oldNorm, newNorm);
        if (!options.matchChangedLines) {
            return mapping;
        }
        boolean[] newUsed = new boolean[newLines.size()];
        for (int r : mapping) {
            if (r >= 0) {
                newUsed[r] = true;
            }
        }
        List<Integer> left = new ArrayList<>();
        for (int i = 0; i < mapping.length; i++) {
            if (mapping[i] == -1) {
                left.add(i);
            }
        }
        List<Integer> right = new ArrayList<>();
        for (int j = 0; j < newUsed.length; j++) {
            if (!newUsed[j]) {
                right.add(j);
            }
        }
        if (left.isEmpty() || right.isEmpty()) {
            return mapping;
        }

        SourceFile oldFile = new SourceFile(oldNorm);
        SourceFile newFile = new SourceFile(newNorm);

        // Step 3: candidate generation
        Map<Integer, List<Integer>> candidates =
                new CandidateGenerator(Options.CANDIDATES_K).generate(oldFile, newFile, left, right);

        // Step 4: conflict resolution
        List<Integer> mappedInStep4 = new ConflictResolver(Options.MATCH_THRESHOLD, options.globalAssignment)
                .resolve(oldFile, newFile, candidates, left, mapping, newUsed);

        // Step 5: line splits
        LineSplitDetector splits = new LineSplitDetector(Options.SPLIT_THRESHOLD, Options.MAX_SPLIT_LINES);
        if (options.splitRefinement) {
            splits.refine(oldFile, newFile, mappedInStep4, mapping, newUsed);
        }
        if (options.splitDetection) {
            splits.detect(oldFile, newFile, candidates, left, mapping, newUsed);
        }
        if (options.mergeDetection) {
            new LineMergeDetector(Options.SPLIT_THRESHOLD, Options.MAX_SPLIT_LINES)
                    .detect(oldFile, newFile, candidates, right, mapping);
        }
        return mapping;
    }

    @Override
    public String toString() {
        return "LHDiff[" + options.name + "]";
    }

    /** Convenience for tests and examples. */
    public static int[] mapIndices(String[] oldLines, String[] newLines) {
        return new LHDiff().mapIndices(Arrays.asList(oldLines), Arrays.asList(newLines));
    }
}
