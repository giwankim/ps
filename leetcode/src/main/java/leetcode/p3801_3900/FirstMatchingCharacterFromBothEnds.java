package leetcode.p3801_3900;

/**
 * <a href="https://leetcode.com/problems/first-matching-character-from-both-ends/">3884. First
 * Matching Character From Both Ends</a>
 */
public class FirstMatchingCharacterFromBothEnds {
  /** @implNote Time {@code O(n)}, space {@code O(1)}, where {@code n = s.length()}. */
  public int firstMatchingIndex(String s) {
    int n = s.length();
    int l = 0;
    int r = n - 1;
    while (l <= r) {
      if (s.charAt(l) == s.charAt(r)) {
        return l;
      }
      l++;
      r--;
    }
    return -1;
  }
}
