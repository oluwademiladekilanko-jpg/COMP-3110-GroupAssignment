package lhdiff;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Step 5: detects old lines that were split into several new lines.
 *
 * <p>Starting from an unmatched new line, successive unmatched new lines are joined one at a time
 * (at most eight) while the Levenshtein similarity with the old line keeps increasing. If the best
 * similarity reaches 0.85, the old line maps to the first fragment.
 *
 * <p>Start positions are limited to the old line's SimHash candidates and the few lines above
 * each of them, which keeps the step fast on large files.
 *
 * <p>Extension ({@link #refine}): a split can also mislead Step 4, which may pick a later
 * fragment because it is longer. Refinement moves such a mapping up to the first fragment when
 * joining the line above raises the similarity.
 */
public class LineSplitDetector {

    private final double threshold;
    private final int maxLines;

    public LineSplitDetector(double threshold, int maxLines) {
        this.threshold = threshold;
        this.maxLines = maxLines;
    }

    public void detect(SourceFile oldFile, SourceFile newFile, Map<Integer, List<Integer>> candidates,
            List<Integer> left, int[] mapping, boolean[] newUsed) {
        for (int l : left) {
            if (mapping[l] != -1 || oldFile.isBlank(l)) {
                continue;
            }
            Set<Integer> starts = new LinkedHashSet<>();
            for (int r : candidates.getOrDefault(l, List.of())) {
                for (int d = 0; d < maxLines; d++) {
                    starts.add(r - d);
                }
            }
            double bestSim = -1;
            int bestStart = -1;
            int bestEnd = -1;
            for (int s : starts) {
                if (s < 0 || newUsed[s] || newFile.isBlank(s)) {
                    continue;
                }
                double sim = SimilarityUtil.levenshteinSimilarity(oldFile.line(l), newFile.line(s));
                int end = s;
                for (int e = s + 1; e < newFile.size() && e < s + maxLines && !newUsed[e]; e++) {
                    double joined = SimilarityUtil.levenshteinSimilarity(oldFile.line(l), newFile.join(s, e));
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
                mapping[l] = bestStart;
                for (int k = bestStart; k <= bestEnd; k++) {
                    newUsed[k] = true;
                }
            }
        }
    }

    /** Extension: moves Step-4 mappings to the first fragment of a split line. */
    public void refine(SourceFile oldFile, SourceFile newFile, List<Integer> mappedInStep4,
            int[] mapping, boolean[] newUsed) {
        for (int l : mappedInStep4) {
            int r = mapping[l];
            String old = oldFile.line(l);
            int start = r;
            int end = r;
            double best = SimilarityUtil.levenshteinSimilarity(old, newFile.line(r));
            boolean grew = true;
            while (grew && end - start + 1 < maxLines) {
                grew = false;
                if (start - 1 >= 0 && !newUsed[start - 1] && !newFile.isBlank(start - 1)) {
                    double s = SimilarityUtil.levenshteinSimilarity(old, newFile.join(start - 1, end));
                    if (s > best) {
                        best = s;
                        start--;
                        grew = true;
                        continue;
                    }
                }
                if (end + 1 < newFile.size() && !newUsed[end + 1] && !newFile.isBlank(end + 1)) {
                    double s = SimilarityUtil.levenshteinSimilarity(old, newFile.join(start, end + 1));
                    if (s > best) {
                        best = s;
                        end++;
                        grew = true;
                    }
                }
            }
            if (start != r || end != r) {
                mapping[l] = start;
                for (int k = start; k <= end; k++) {
                    newUsed[k] = true;
                }
            }
        }
    }
}
