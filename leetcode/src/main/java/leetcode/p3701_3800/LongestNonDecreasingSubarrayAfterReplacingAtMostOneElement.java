package leetcode.p3701_3800;

/**
 * <a
 * href="https://leetcode.com/problems/longest-non-decreasing-subarray-after-replacing-at-most-one-element/">3738.
 * Longest Non-Decreasing Subarray After Replacing at Most One Element</a>
 */
public class LongestNonDecreasingSubarrayAfterReplacingAtMostOneElement {
  /**
   * @implNote Time {@code O(n)}, auxiliary space {@code O(n)} for the {@code pre} and {@code suf}
   *     run-length arrays, where {@code n = nums.length}. Replacing {@code nums[i]} joins the runs
   *     on both sides only when {@code nums[i - 1] <= nums[i + 1]}; otherwise the best option is to
   *     extend a single run by one element.
   */
  public int longestSubarray(int[] nums) {
    int n = nums.length;
    int[] pre = new int[n];
    pre[0] = 1;
    for (int i = 1; i < n; i++) {
      if (nums[i - 1] <= nums[i]) {
        pre[i] = pre[i - 1] + 1;
      } else {
        pre[i] = 1;
      }
    }
    int[] suf = new int[n];
    suf[n - 1] = 1;
    for (int i = n - 2; i >= 0; i--) {
      if (nums[i] <= nums[i + 1]) {
        suf[i] = suf[i + 1] + 1;
      } else {
        suf[i] = 1;
      }
    }
    int ans = 0;
    for (int i = 0; i < n; i++) {
      ans = Math.max(ans, pre[i]);
    }
    ans = Math.min(ans + 1, n);
    for (int i = 1; i < n - 1; i++) {
      if (nums[i - 1] <= nums[i + 1]) {
        ans = Math.max(ans, pre[i - 1] + suf[i + 1] + 1);
      }
    }
    return ans;
  }
}
