package lhdiff;

import java.util.ArrayList;
import java.util.List;

/**
 * Main line-tracking algorithm. Maps each line of the old file to a line of the new file.
 *
 * TEMPORARY VERSION: only matches lines whose text is exactly identical, in order (LCS).
 * Steps 1-6 (Preprocessor, SimHash, similarity, conflict resolution, line split)
 * will replace this.
 */
public class LHDiff {

    public List<LineMapping> map(List<String> oldLines, List<String> newLines) {
        int n = oldLines.size();
        int m = newLines.size();

        // lcs[i][j] = length of the longest common subsequence of oldLines[i..] and newLines[j..]
        int[][] lcs = new int[n + 1][m + 1];
        for (int i = n - 1; i >= 0; i--) {
            for (int j = m - 1; j >= 0; j--) {
                if (oldLines.get(i).trim().equals(newLines.get(j).trim())) {
                    lcs[i][j] = lcs[i + 1][j + 1] + 1;
                } else {
                    lcs[i][j] = Math.max(lcs[i + 1][j], lcs[i][j + 1]);
                }
            }
        }

        int[] result = new int[n];
        java.util.Arrays.fill(result, -1);
        int i = 0, j = 0;
        while (i < n && j < m) {
            if (oldLines.get(i).trim().equals(newLines.get(j).trim())) {
                result[i] = j + 1;   // one-based line numbers
                i++;
                j++;
            } else if (lcs[i + 1][j] >= lcs[i][j + 1]) {
                i++;
            } else {
                j++;
            }
        }

        List<LineMapping> mappings = new ArrayList<>();
        for (int k = 0; k < n; k++) {
            mappings.add(new LineMapping(k + 1, result[k]));
        }
        return mappings;
    }
}
