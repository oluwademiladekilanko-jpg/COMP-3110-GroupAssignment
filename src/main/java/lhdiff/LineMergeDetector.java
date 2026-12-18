package lhdiff;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Extension: detects several old lines that were merged into one new line, the mirror image of a
 * line split. LHDiff only detects splits, so a merge leaves all but one of the old lines
 * unmapped.
 *
 * <p>For a new line r that was not matched in Step 2, we join consecutive old lines one at a time
 * (at most eight) while their Levenshtein similarity with r keeps increasing. If the best
 * similarity reaches 0.85 and at least two old lines were joined, every one of them maps to r.
 * Only old lines that are still unmapped, or already mapped to r, can take part. Start positions
 * are limited to old lines that have r among their SimHash candidates and the lines above them.
 */
public class LineMergeDetector {

    private final double threshold;
    private final int maxLines;

    public LineMergeDetector(double threshold, int maxLines) {
        this.threshold = threshold;
        this.maxLines = maxLines;
    }

    public void detect(SourceFile oldFile, SourceFile newFile, Map<Integer, List<Integer>> candidates,
            List<Integer> right, int[] mapping) {
        for (int r : right) {
            if (newFile.isBlank(r)) {
                continue;
            }
            Set<Integer> starts = new LinkedHashSet<>();
            for (Map.Entry<Integer, List<Integer>> e : candidates.entrySet()) {
                if (e.getValue().contains(r)) {
                    for (int d = 0; d < maxLines; d++) {
                        starts.add(e.getKey() - d);
                    }
                }
            }
            String target = newFile.line(r);
            double bestSim = -1;
            int bestStart = -1;
            int bestEnd = -1;
            for (int s : starts) {
                if (s < 0 || !free(mapping, s, r) || oldFile.isBlank(s)) {
                    continue;
                }
                double sim = SimilarityUtil.levenshteinSimilarity(oldFile.line(s), target);
                int end = s;
                for (int e = s + 1; e < oldFile.size() && e < s + maxLines && free(mapping, e, r); e++) {
                    double joined = SimilarityUtil.levenshteinSimilarity(oldFile.join(s, e), target);
                    if (joined <= sim) {
                        break;
                    }
                    sim = joined;
                    end = e;
                }
                if (end > s && sim > bestSim) {
                    bestSim = sim;
                    bestStart = s;
                    bestEnd = end;
                }
            }
            if (bestStart >= 0 && bestSim >= threshold) {
                for (int k = bestStart; k <= bestEnd; k++) {
                    if (!oldFile.isBlank(k)) {
                        mapping[k] = r;
                    }
                }
            }
        }
    }

    private static boolean free(int[] mapping, int oldLine, int r) {
        return mapping[oldLine] == -1 || mapping[oldLine] == r;
    }
}
