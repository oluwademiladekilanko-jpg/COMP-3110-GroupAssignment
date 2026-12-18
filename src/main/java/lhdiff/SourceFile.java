package lhdiff;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * One version of a file with everything the pipeline needs per line: the normalized text, its
 * context (the four non-blank lines above and the four below), SimHash fingerprints of both, and
 * the token-frequency vector of the context. Values are computed once and cached.
 */
class SourceFile {

    /** Number of non-blank lines taken above and below a line to form its context. */
    static final int CONTEXT_LINES = 4;

    final List<String> normalized;
    private final String[] context;
    private final long[] contentHash;
    private final long[] contextHash;
    private final List<Map<String, Integer>> contextTf;

    SourceFile(List<String> normalizedLines) {
        this.normalized = normalizedLines;
        int n = normalizedLines.size();
        context = new String[n];
        contentHash = new long[n];
        contextHash = new long[n];
        contextTf = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            context[i] = buildContext(i);
            contentHash[i] = SimHash.of(normalizedLines.get(i));
            contextHash[i] = SimHash.of(context[i]);
            contextTf.add(SimilarityUtil.termFrequencies(context[i]));
        }
    }

    int size() {
        return normalized.size();
    }

    String line(int i) {
        return normalized.get(i);
    }

    boolean isBlank(int i) {
        return normalized.get(i).isEmpty();
    }

    String context(int i) {
        return context[i];
    }

    long contentHash(int i) {
        return contentHash[i];
    }

    long contextHash(int i) {
        return contextHash[i];
    }

    Map<String, Integer> contextTf(int i) {
        return contextTf.get(i);
    }

    /** Joins lines from..to (inclusive) with spaces, as used for line-split detection. */
    String join(int from, int to) {
        StringBuilder sb = new StringBuilder();
        for (int k = from; k <= to; k++) {
            String s = normalized.get(k);
            if (s.isEmpty()) {
                continue;
            }
            if (sb.length() > 0) {
                sb.append(' ');
            }
            sb.append(s);
        }
        return sb.toString();
    }

    private String buildContext(int i) {
        List<String> parts = new ArrayList<>();
        int found = 0;
        List<String> above = new ArrayList<>();
        for (int k = i - 1; k >= 0 && found < CONTEXT_LINES; k--) {
            if (!normalized.get(k).isEmpty()) {
                above.add(0, normalized.get(k));
                found++;
            }
        }
        parts.addAll(above);
        found = 0;
        for (int k = i + 1; k < normalized.size() && found < CONTEXT_LINES; k++) {
            if (!normalized.get(k).isEmpty()) {
                parts.add(normalized.get(k));
                found++;
            }
        }
        return String.join(" ", parts);
    }
}
