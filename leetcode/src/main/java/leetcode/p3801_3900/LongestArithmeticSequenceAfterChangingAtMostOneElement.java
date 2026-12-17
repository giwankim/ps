package leetcode.p3801_3900;

/**
 * <a
 * href="https://leetcode.com/problems/longest-arithmetic-sequence-after-changing-at-most-one-element/">3872.
 * Longest Arithmetic Sequence After Changing At Most One Element</a>
 */
public class LongestArithmeticSequenceAfterChangingAtMostOneElement {
  /**
   * @implNote Time {@code O(n)} since two linear passes precompute the run lengths ending and
   *     starting at every index, so each replacement position joins its two sides in {@code O(1)}
   *     instead of rescanning them — auxiliary space {@code O(n)} for the {@code end} and
   *     {@code start} arrays, where {@code n = nums.length}.
   */
  public int longestArithmetic(int[] nums) {
    int n = nums.length;
    int[] end = new int[n];
    end[0] = 1;
    end[1] = 2;
    for (int i = 2; i < n; i++) {
      if ((nums[i] - nums[i - 1]) == (nums[i - 1] - nums[i - 2])) {
        end[i] = end[i - 1] + 1;
      } else {
        end[i] = 2;
      }
    }

    int[] start = new int[n];
    start[n - 1] = 1;
    start[n - 2] = 2;
    for (int i = n - 3; i >= 0; i--) {
      if ((nums[i + 2] - nums[i + 1]) == (nums[i + 1] - nums[i])) {
        start[i] = start[i + 1] + 1;
      } else {
        start[i] = 2;
      }
    }

    int ans = 0;
    for (int i = 0; i < n; i++) {
      ans = Math.max(ans, start[i]);
    }
    ans = Math.min(n, ans + 1);

    for (int i = 1; i + 1 < n; i++) {
      int gap = nums[i + 1] - nums[i - 1];
      if (gap % 2 != 0) {
        continue;
      }
      int d = gap / 2;
      int l = 1;
      int r = 1;
      if (i >= 2 && (nums[i - 1] - nums[i - 2]) == d) {
        l = end[i - 1];
      }
      if (i + 2 < n && (nums[i + 2] - nums[i + 1]) == d) {
        r = start[i + 1];
      }
      ans = Math.max(ans, l + r + 1);
    }

    return ans;
  }
}
