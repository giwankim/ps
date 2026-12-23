package leetcode.p2201_2300;

import java.util.Arrays;

/**
 * <a href="https://leetcode.com/problems/total-appeal-of-a-string/">2262. Total Appeal of A
 * String</a>
 */
public class TotalAppealOfAString {
  private int n;
  private long[] dp;
  private int[] last;

  /**
   * @implNote Time {@code O(n)}, auxiliary space {@code O(n)} for the {@code dp} memo, where
   *     {@code n = s.length()}. The driver loop calls {@link #appealSum(String, int)} in increasing
   *     {@code i}, so each call finds its predecessor memoized and the recursion depth stays
   *     {@code O(1)}.
   */
  public long appealSum(String s) {
    n = s.length();
    dp = new long[n];
    Arrays.fill(dp, -1L);
    last = new int[26];
    Arrays.fill(last, -1);
    long ans = 0L;
    for (int i = 0; i < n; i++) {
      ans += appealSum(s, i);
    }
    return ans;
  }

  private long appealSum(String s, int i) {
    if (i == -1) {
      return 0;
    }
    if (dp[i] != -1) {
      return dp[i];
    }
    long res = appealSum(s, i - 1) + i - last[s.charAt(i) - 'a'];
    last[s.charAt(i) - 'a'] = i;
    dp[i] = res;
    return res;
  }
}
