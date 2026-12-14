package leetcode.p2001_2100;

import java.util.Arrays;

/**
 * <a href="https://leetcode.com/problems/count-fertile-pyramids-in-a-land/">2088. Count Fertile
 * Pyramids in a Land</a>
 */
public class CountFertilePyramidsInALand {
  private int n;
  private int m;
  private int[][] dp;

  /**
   * @implNote Time {@code O(n * m)} since each orientation memoizes every apex height once,
   *     auxiliary space {@code O(n * m)} for the memo table and the vertically flipped copy of the
   *     grid, plus an {@code O(min(n, m))} call stack because each recursive step descends one row
   *     of a pyramid, where {@code n = grid.length} and {@code m = grid[0].length}.
   */
  public int countPyramids(int[][] grid) {
    n = grid.length;
    m = grid[0].length;
    dp = new int[n][m];
    for (int[] r : dp) {
      Arrays.fill(r, -1);
    }
    int ans = 0;
    for (int i = 0; i < n; i++) {
      for (int j = 0; j < m; j++) {
        if (grid[i][j] == 0) {
          continue;
        }
        int h = height(grid, i, j);
        if (h >= 2) {
          ans += h - 1;
        }
      }
    }

    int[][] inv = new int[n][m];
    for (int i = 0; i < n; i++) {
      for (int j = 0; j < m; j++) {
        inv[i][j] = grid[n - i - 1][j];
      }
    }
    for (int[] r : dp) {
      Arrays.fill(r, -1);
    }
    for (int i = 0; i < n; i++) {
      for (int j = 0; j < m; j++) {
        if (inv[i][j] == 0) {
          continue;
        }
        int h = height(inv, i, j);
        if (h >= 2) {
          ans += h - 1;
        }
      }
    }

    return ans;
  }

  private int height(int[][] grid, int r, int c) {
    if (r < 0 || r >= n - 1 || c < 1 || c >= m - 1) {
      return 0;
    }
    if (dp[r][c] != -1) {
      return dp[r][c];
    }
    if (grid[r][c] == 0
        || grid[r + 1][c - 1] == 0
        || grid[r + 1][c] == 0
        || grid[r + 1][c + 1] == 0) {
      return 0;
    }
    int res = 2;
    int tmp = 1 + Math.min(height(grid, r + 1, c - 1), height(grid, r + 1, c + 1));
    res = Math.max(res, tmp);
    dp[r][c] = res;
    return res;
  }
}
