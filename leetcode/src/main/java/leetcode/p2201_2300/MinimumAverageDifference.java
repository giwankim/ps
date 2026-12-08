package leetcode.p2201_2300;

/**
 * <a href="https://leetcode.com/problems/minimum-average-difference/">2256. Minimum Average
 * Difference</a>
 */
public class MinimumAverageDifference {
  /**
   * @implNote Time {@code O(n)}, auxiliary space {@code O(1)}, where {@code n = nums.length}. One
   *     pass computes the total and a second evaluates every split point in {@code O(1)} from a
   *     running prefix sum.
   */
  public int minimumAverageDifference(int[] nums) {
    int n = nums.length;

    long total = 0L;
    for (int num : nums) {
      total += num;
    }

    int ans = -1;
    long minDiff = Long.MAX_VALUE;
    long psum = 0L;
    for (int i = 0; i < n; i++) {
      psum += nums[i];
      long left = psum / (i + 1);
      long right = i == n - 1 ? 0 : (total - psum) / (n - i - 1);
      long diff = Math.abs(left - right);
      if (diff < minDiff) {
        minDiff = diff;
        ans = i;
      }
    }
    return ans;
  }
}
