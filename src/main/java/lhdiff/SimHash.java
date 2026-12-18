package lhdiff;

import java.nio.charset.StandardCharsets;

/**
 * 64-bit SimHash fingerprints (Charikar, STOC 2002). Similar token strings give fingerprints with
 * a small Hamming distance, which lets us compare lines cheaply before computing exact scores.
 */
public final class SimHash {

    private SimHash() {
    }

    /** Fingerprint of a whitespace-separated token string. An empty string gives 0. */
    public static long of(String text) {
        int[] votes = new int[64];
        boolean any = false;
        for (String token : text.split(" ")) {
            if (token.isEmpty()) {
                continue;
            }
            any = true;
            long h = hash64(token);
            for (int bit = 0; bit < 64; bit++) {
                votes[bit] += ((h >>> bit) & 1L) == 1L ? 1 : -1;
            }
        }
        if (!any) {
            return 0L;
        }
        long fingerprint = 0L;
        for (int bit = 0; bit < 64; bit++) {
            if (votes[bit] > 0) {
                fingerprint |= 1L << bit;
            }
        }
        return fingerprint;
    }

    /** Number of differing bits. */
    public static int hammingDistance(long a, long b) {
        return Long.bitCount(a ^ b);
    }

    /** Similarity in [0, 1]: 1 - Hamming distance / 64. */
    public static double similarity(long a, long b) {
        return 1.0 - hammingDistance(a, b) / 64.0;
    }

    /** FNV-1a followed by a MurmurHash3 finalizer so that all 64 bits are well mixed. */
    static long hash64(String token) {
        long h = 0xcbf29ce484222325L;
        for (byte b : token.getBytes(StandardCharsets.UTF_8)) {
            h ^= (b & 0xff);
            h *= 0x100000001b3L;
        }
        h ^= h >>> 33;
        h *= 0xff51afd7ed558ccdL;
        h ^= h >>> 33;
        h *= 0xc4ceb9fe1a85ec53L;
        h ^= h >>> 33;
        return h;
    }
}
