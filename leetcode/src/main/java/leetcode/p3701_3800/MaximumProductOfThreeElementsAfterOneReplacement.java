package leetcode.p3701_3800;

import java.util.Arrays;

/**
 * <a
 * href="https://leetcode.com/problems/maximum-product-of-three-elements-after-one-replacement/">3732.
 * Maximum Product of Three Elements After One Replacement</a>
 */
public class MaximumProductOfThreeElementsAfterOneReplacement {
  /**
   * @implNote Time {@code O(n log n)} to sort the absolute values after a linear pass over
   *     {@code nums}, where {@code n = nums.length}. Auxiliary space is {@code O(log n)} for the
   *     quicksort stack and {@code O(n)} in the worst case when {@code Arrays.sort} allocates a
   *     merge buffer.
   */
  public long maxProduct(int[] nums) {
    int n = nums.length;
    for (int i = 0; i < n; i++) {
      nums[i] = Math.abs(nums[i]);
    }
    Arrays.sort(nums);
    return (long) nums[n - 1] * nums[n - 2] * 100_000L;
  }
}
