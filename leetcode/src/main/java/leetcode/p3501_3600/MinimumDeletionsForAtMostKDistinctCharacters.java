package leetcode.p3501_3600;

import java.util.Arrays;

/**
 * <a
 * href="https://leetcode.com/problems/minimum-deletions-for-at-most-k-distinct-characters/">3545.
 * Minimum Deletions for At Most K Distinct Characters</a>
 */
public class MinimumDeletionsForAtMostKDistinctCharacters {
  /**
   * @implNote Time {@code O(n)} for the counting pass, since sorting and summing the fixed
   *     26-element {@code cnt} array is constant work. Auxiliary space {@code O(n)} for the
   *     {@code toCharArray} copy, where {@code n = s.length()}.
   */
  public int minDeletion(String s, int k) {
    int[] cnt = new int[26];
    for (char c : s.toCharArray()) {
      cnt[c - 'a']++;
    }
    Arrays.sort(cnt);
    int ans = 0;
    for (int i = 0; i < 26 - k; i++) {
      ans += cnt[i];
    }
    return ans;
  }
}
