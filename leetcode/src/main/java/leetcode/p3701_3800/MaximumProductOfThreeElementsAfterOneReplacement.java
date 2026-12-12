package leetcode.p3701_3800;

/**
 * <a
 * href="https://leetcode.com/problems/maximum-product-of-three-elements-after-one-replacement/">3732.
 * Maximum Product of Three Elements After One Replacement</a>
 */
public class MaximumProductOfThreeElementsAfterOneReplacement {
  /**
   * @implNote Time {@code O(n)} and auxiliary space {@code O(1)}, where {@code n = nums.length}.
   *     One pass tracks the two largest absolute values at distinct indices, including ties. For
   *     any pair {@code a, b}, replacing a third element with either {@code 100_000} or
   *     {@code -100_000} can achieve the maximum product {@code 100_000 * |a| * |b|} for that pair.
   */
  public long maxProduct(int[] nums) {
    long max1 = 0L;
    long max2 = 0L;
    for (int num : nums) {
      num = Math.abs(num);
      if (num >= max1) {
        max2 = max1;
        max1 = num;
      } else if (max2 < num && num < max1) {
        max2 = num;
      }
    }
    return max1 * max2 * 100_000L;
  }
}
