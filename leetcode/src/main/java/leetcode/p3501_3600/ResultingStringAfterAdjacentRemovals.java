package leetcode.p3501_3600;

/**
 * <a href="https://leetcode.com/problems/resulting-string-after-adjacent-removals/">3561. Resulting
 * String After Adjacent Removals</a>
 */
public class ResultingStringAfterAdjacentRemovals {
  /**
   * @implNote Time {@code O(n)} since each character is appended at most once and deleted at most
   *     once, and both happen at the tail of the builder in {@code O(1)} — the builder doubles as
   *     the stack, so the leftmost removable pair is always the incoming character against the
   *     current top — auxiliary space {@code O(n)} for the {@code toCharArray} copy and the
   *     builder, which holds the whole input when no pair is removable, where {@code n =
   *     s.length()}.
   */
  public String resultingString(String s) {
    StringBuilder sb = new StringBuilder();
    for (char c : s.toCharArray()) {
      if (sb.isEmpty()) {
        sb.append(c);
        continue;
      }
      int diff = Math.abs(c - sb.charAt(sb.length() - 1));
      if (diff == 1 || diff == 25) {
        sb.deleteCharAt(sb.length() - 1);
      } else {
        sb.append(c);
      }
    }
    return sb.toString();
  }
}
