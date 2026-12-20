package leetcode.p2101_2200;

/**
 * <a href="https://leetcode.com/problems/sum-of-subarray-ranges/">2104. Sum of Subarray Ranges</a>
 */
public class SumOfSubarrayRanges {
  /** @implNote Time {@code O(n^2)}, auxiliary space {@code O(1)}, where {@code n = nums.length}. */
  public long subArrayRanges(int[] nums) {
    int n = nums.length;
    long ans = 0;
    for (int i = 0; i < n; i++) {
      long max = nums[i];
      long min = nums[i];
      for (int j = i + 1; j < n; j++) {
        max = Math.max(max, nums[j]);
        min = Math.min(min, nums[j]);
        ans += max - min;
      }
    }
    return ans;
  }
}
