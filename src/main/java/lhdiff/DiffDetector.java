package lhdiff;

import java.util.Arrays;
import java.util.List;

/**
 * Step 2: finds unchanged lines with a longest common subsequence (LCS), the idea behind Unix
 * diff. Matching lines are mapped to each other and those mappings are final.
 *
 * <p>The common prefix and suffix are matched first so the dynamic-programming table only covers
 * the changed middle part of the files.
 */
public class DiffDetector {

    /**
     * Returns an array where result[i] is the index (0-based) of the new line matched to old line
     * i, or -1 when old line i is not part of the LCS.
     */
    public int[] match(List<String> oldLines, List<String> newLines) {
        int n = oldLines.size();
        int m = newLines.size();
        int[] result = new int[n];
        Arrays.fill(result, -1);

        int prefix = 0;
        while (prefix < n && prefix < m && oldLines.get(prefix).equals(newLines.get(prefix))) {
            result[prefix] = prefix;
            prefix++;
        }
        int suffix = 0;
        while (suffix < n - prefix && suffix < m - prefix
                && oldLines.get(n - 1 - suffix).equals(newLines.get(m - 1 - suffix))) {
            result[n - 1 - suffix] = m - 1 - suffix;
            suffix++;
        }

        int rows = n - prefix - suffix;
        int cols = m - prefix - suffix;
        if (rows == 0 || cols == 0) {
            return result;
        }

        // lcs[i][j] = LCS length of old[prefix+i ..] and new[prefix+j ..] within the middle part
        int[][] lcs = new int[rows + 1][cols + 1];
        for (int i = rows - 1; i >= 0; i--) {
            String a = oldLines.get(prefix + i);
            for (int j = cols - 1; j >= 0; j--) {
                if (a.equals(newLines.get(prefix + j))) {
                    lcs[i][j] = lcs[i + 1][j + 1] + 1;
                } else {
                    lcs[i][j] = Math.max(lcs[i + 1][j], lcs[i][j + 1]);
                }
            }
        }

        int i = 0;
        int j = 0;
        while (i < rows && j < cols) {
            if (oldLines.get(prefix + i).equals(newLines.get(prefix + j))) {
                result[prefix + i] = prefix + j;
                i++;
                j++;
            } else if (lcs[i + 1][j] >= lcs[i][j + 1]) {
                i++;
            } else {
                j++;
            }
        }
        return result;
    }
}
