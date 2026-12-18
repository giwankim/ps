package leetcode.p3401_3500;

import java.util.Arrays;

/**
 * <a href="https://leetcode.com/problems/minimum-cost-to-divide-array-into-subarrays/">3500.
 * Minimum Cost to Divide Array Into Subarrays</a>
 */
public class MinimumCostToDivideArrayIntoSubarrays {
  int n;
  long[] psum;
  long[] pcost;
  long[] dp;

  /**
   * @implNote Time {@code O(n^2)}, space {@code O(n)}, where {@code n = nums.length}:
   *     {@link #minimumCost(int[], int[], int, int)} memoizes {@code n} start indices and tries
   *     every end index for each in {@code O(1)} via prefix sums; the recursion goes {@code n}
   *     deep.
   */
  public long minimumCost(int[] nums, int[] cost, int k) {
    n = nums.length;
    psum = new long[n + 1];
    for (int i = 1; i <= n; i++) {
      psum[i] = psum[i - 1] + nums[i - 1];
    }
    pcost = new long[n + 1];
    for (int i = 1; i <= n; i++) {
      pcost[i] = pcost[i - 1] + cost[i - 1];
    }
    dp = new long[n];
    Arrays.fill(dp, -1L);
    return minimumCost(nums, cost, k, 0);
  }

  private long minimumCost(int[] nums, int[] cost, int k, int l) {
    if (l == n) {
      return 0;
    }
    if (dp[l] != -1L) {
      return dp[l];
    }
    long res = Long.MAX_VALUE;
    for (int r = l; r < n; r++) {
      long c = psum[r + 1] * (pcost[r + 1] - pcost[l]) + minimumCost(nums, cost, k, r + 1);
      res = Math.min(res, c);
    }
    res += k * (pcost[n] - pcost[l]);
    dp[l] = res;
    return res;
  }
}
