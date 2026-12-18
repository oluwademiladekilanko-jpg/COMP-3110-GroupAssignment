package lhdiff;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Step 4: scores every candidate pair exactly and keeps a one-to-one set of mappings.
 *
 * <pre>  score = 0.6 * normalized Levenshtein similarity of the lines
 *        + 0.4 * cosine similarity of their contexts</pre>
 *
 * A pair is accepted only if its score is at least the threshold (0.45).
 */
public class ConflictResolver {

    private final double threshold;
    private final boolean global;

    /**
     * @param global true: sort all pairs by score and accept them greedily (our extension);
     *               false: each old line, in file order, takes its best free candidate (LHDiff)
     */
    public ConflictResolver(double threshold, boolean global) {
        this.threshold = threshold;
        this.global = global;
    }

    public static double score(SourceFile oldFile, int l, SourceFile newFile, int r) {
        double content = SimilarityUtil.levenshteinSimilarity(oldFile.line(l), newFile.line(r));
        double context = SimilarityUtil.cosine(oldFile.contextTf(l), newFile.contextTf(r));
        return Options.CONTENT_WEIGHT * content + Options.CONTEXT_WEIGHT * context;
    }

    /**
     * Fills mapping[l] for the left lines it can resolve and marks the chosen new lines as used.
     *
     * @return the old lines mapped by this step
     */
    public List<Integer> resolve(SourceFile oldFile, SourceFile newFile,
            Map<Integer, List<Integer>> candidates, List<Integer> left, int[] mapping, boolean[] newUsed) {
        List<Integer> mapped = new ArrayList<>();
        if (global) {
            List<double[]> pairs = new ArrayList<>();
            for (int l : left) {
                for (int r : candidates.get(l)) {
                    double s = score(oldFile, l, newFile, r);
                    if (s >= threshold) {
                        pairs.add(new double[] {s, l, r});
                    }
                }
            }
            pairs.sort((a, b) -> {
                if (a[0] != b[0]) {
                    return Double.compare(b[0], a[0]);
                }
                if (a[1] != b[1]) {
                    return Double.compare(a[1], b[1]);
                }
                return Double.compare(a[2], b[2]);
            });
            for (double[] p : pairs) {
                int l = (int) p[1];
                int r = (int) p[2];
                if (mapping[l] == -1 && !newUsed[r]) {
                    mapping[l] = r;
                    newUsed[r] = true;
                    mapped.add(l);
                }
            }
        } else {
            for (int l : left) {
                double bestScore = -1;
                int best = -1;
                for (int r : candidates.get(l)) {
                    if (newUsed[r]) {
                        continue;
                    }
                    double s = score(oldFile, l, newFile, r);
                    if (s >= threshold && s > bestScore) {
                        bestScore = s;
                        best = r;
                    }
                }
                if (best >= 0) {
                    mapping[l] = best;
                    newUsed[best] = true;
                    mapped.add(l);
                }
            }
        }
        return mapped;
    }
}
