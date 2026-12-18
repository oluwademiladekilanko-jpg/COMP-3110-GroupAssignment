package lhdiff;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Step 3: for every unmatched old line, keeps the k unmatched new lines whose SimHash fingerprints
 * are most similar. The score mixes content and context fingerprints:
 *
 * <pre>  s = 0.6 * (1 - H(content)/64) + 0.4 * (1 - H(context)/64)</pre>
 */
public class CandidateGenerator {

    private final int k;

    public CandidateGenerator(int k) {
        this.k = k;
    }

    /** Returns, for each left line, up to k right lines ordered from most to least similar. */
    public Map<Integer, List<Integer>> generate(SourceFile oldFile, SourceFile newFile,
            List<Integer> left, List<Integer> right) {
        Map<Integer, List<Integer>> candidates = new HashMap<>();
        for (int l : left) {
            List<double[]> scored = new ArrayList<>(right.size());
            for (int r : right) {
                double s = Options.CONTENT_WEIGHT
                        * SimHash.similarity(oldFile.contentHash(l), newFile.contentHash(r))
                        + Options.CONTEXT_WEIGHT
                        * SimHash.similarity(oldFile.contextHash(l), newFile.contextHash(r));
                scored.add(new double[] {s, r});
            }
            // highest score first; ties broken by position so results are deterministic
            scored.sort((a, b) -> a[0] != b[0] ? Double.compare(b[0], a[0]) : Double.compare(a[1], b[1]));
            List<Integer> best = new ArrayList<>(Math.min(k, scored.size()));
            for (int i = 0; i < scored.size() && i < k; i++) {
                best.add((int) scored.get(i)[1]);
            }
            candidates.put(l, best);
        }
        return candidates;
    }
}
