package leetcode.p2301_2400;

/**
 * <a href="https://leetcode.com/problems/match-substring-after-replacement/">2301. Match Substring
 * After Replacement</a>
 */
public class MatchSubstringAfterReplacement {
  private boolean[][] can;

  /**
   * @implNote Time {@code O(n * m + k)}, auxiliary space {@code O(1)} for the fixed 128 x 128
   *     replacement table, where {@code n = s.length()}, {@code m = sub.length()}, and {@code k =
   *     mappings.length}. Each of the {@code n - m + 1} alignments compares at most {@code m}
   *     characters, and every comparison is a single table lookup.
   */
  public boolean matchReplacement(String s, String sub, char[][] mappings) {
    can = new boolean[128][128];
    for (char[] mp : mappings) {
      can[mp[0]][mp[1]] = true;
    }
    int n = s.length();
    int m = sub.length();
    for (int i = 0; i < n - m + 1; i++) {
      boolean match = true;
      for (int j = 0; j < m; j++) {
        if (!ok(sub.charAt(j), s.charAt(i + j))) {
          match = false;
          break;
        }
      }
      if (match) {
        return true;
      }
    }
    return false;
  }

  private boolean ok(char from, char to) {
    return from == to || can[from][to];
  }
}
