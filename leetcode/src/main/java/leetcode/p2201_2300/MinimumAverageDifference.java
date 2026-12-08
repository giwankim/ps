package leetcode.p2201_2300;

/**
 * <a href="https://leetcode.com/problems/minimum-average-difference/">2256. Minimum Average
 * Difference</a>
 */
public class MinimumAverageDifference {
  /**
   * @implNote Time {@code O(n)}, space {@code O(n)} for the prefix-sum array, where {@code n =
   *     nums.length}. One pass builds the prefix sums and a second evaluates every split point in
   *     {@code O(1)}.
   */
  public int minimumAverageDifference(int[] nums) {
    int n = nums.length;
    long[] psum = new long[n + 1];
    for (int i = 1; i <= n; i++) {
      psum[i] = psum[i - 1] + nums[i - 1];
    }

    int ans = -1;
    long minDiff = Long.MAX_VALUE;
    for (int i = 0; i < n; i++) {
      long left = psum[i + 1] / (i + 1);
      long right = i == n - 1 ? 0 : (psum[n] - psum[i + 1]) / (n - i - 1);
      long diff = Math.abs(left - right);
      if (diff < minDiff) {
        minDiff = diff;
        ans = i;
      }
    }
    return ans;
  }
}
