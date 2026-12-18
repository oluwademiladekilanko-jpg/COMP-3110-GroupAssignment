package lhdiff;

import java.util.Arrays;
import java.util.List;

/**
 * Which parts of the pipeline to run. Named presets make the evaluation repeatable:
 *
 * <ul>
 *   <li>{@code baseline} - exact matching of trimmed lines with LCS (our first version)</li>
 *   <li>{@code diff} - LHDiff normalization + LCS (Steps 1-2)</li>
 *   <li>{@code lhdiff} - Steps 1-5 as described in the LHDiff paper</li>
 *   <li>{@code full} - Steps 1-5 plus our three extensions (default)</li>
 *   <li>{@code no-comments}, {@code no-operators}, {@code no-global}, {@code no-refine},
 *       {@code no-merge} - full minus one extension</li>
 * </ul>
 */
public final class Options {

    // Parameter values reported in the LHDiff paper (Asaduzzaman et al., ICSM 2013).
    public static final double CONTENT_WEIGHT = 0.6;
    public static final double CONTEXT_WEIGHT = 0.4;
    public static final int CANDIDATES_K = 15;
    public static final double MATCH_THRESHOLD = 0.45;
    public static final double SPLIT_THRESHOLD = 0.85;
    public static final int MAX_SPLIT_LINES = 8;

    public final String name;
    public final Preprocessor.Mode normalization;
    /** Extension: remove comments from lines that also hold code. */
    public final boolean stripComments;
    /** Steps 3-4: SimHash candidates and conflict resolution. */
    public final boolean matchChangedLines;
    /** Extension: assign candidate pairs globally by score instead of line by line. */
    public final boolean globalAssignment;
    /** Step 5: line-split detection. */
    public final boolean splitDetection;
    /** Extension: move a Step-4 mapping to the first fragment of a split line. */
    public final boolean splitRefinement;
    /** Extension: map several old lines merged into one new line to that line. */
    public final boolean mergeDetection;

    private Options(String name, Preprocessor.Mode normalization, boolean stripComments,
            boolean matchChangedLines, boolean globalAssignment, boolean splitDetection,
            boolean splitRefinement, boolean mergeDetection) {
        this.name = name;
        this.normalization = normalization;
        this.stripComments = stripComments;
        this.matchChangedLines = matchChangedLines;
        this.globalAssignment = globalAssignment;
        this.splitDetection = splitDetection;
        this.splitRefinement = splitRefinement;
        this.mergeDetection = mergeDetection;
    }

    public static Options full() {
        return preset("full");
    }

    public static List<String> presetNames() {
        return Arrays.asList("baseline", "diff", "lhdiff", "no-comments", "no-operators", "no-global",
                "no-refine", "no-merge", "full");
    }

    public static Options preset(String name) {
        Preprocessor.Mode lh = Preprocessor.Mode.LHDIFF;
        Preprocessor.Mode ops = Preprocessor.Mode.KEEP_OPERATORS;
        switch (name) {
            case "baseline":
                return new Options(name, Preprocessor.Mode.TRIM, false, false, false, false, false, false);
            case "diff":
                return new Options(name, lh, false, false, false, false, false, false);
            case "lhdiff":
                return new Options(name, lh, false, true, false, true, false, false);
            case "no-comments":
                return new Options(name, ops, false, true, true, true, true, true);
            case "no-operators":
                return new Options(name, lh, true, true, true, true, true, true);
            case "no-global":
                return new Options(name, ops, true, true, false, true, true, true);
            case "no-refine":
                return new Options(name, ops, true, true, true, true, false, true);
            case "no-merge":
                return new Options(name, ops, true, true, true, true, true, false);
            case "full":
                return new Options(name, ops, true, true, true, true, true, true);
            default:
                throw new IllegalArgumentException("Unknown configuration '" + name
                        + "'. Choose one of " + presetNames());
        }
    }
}
