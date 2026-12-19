package leetcode.p1901_2000;

/**
 * <a href="https://leetcode.com/problems/check-if-string-is-a-prefix-of-array/">1961. Check If
 * String Is a Prefix of Array</a>
 */
public class CheckIfStringIsAPrefixOfArray {
  /**
   * @implNote Time {@code O(min(n, m) * m + w)} since every word is non-empty and the loop exits
   *     once the builder reaches {@code m} characters or stops being a prefix of {@code s}, so at
   *     most {@code min(n, m)} iterations each copy up to {@code m} characters with
   *     {@link StringBuilder#toString} and only the last one can overshoot by up to {@code w},
   *     auxiliary space {@code O(m + w)} for the builder and its latest copy, where {@code n =
   *     words.length}, {@code m = s.length()}, and {@code w} is the maximum word length.
   */
  public boolean isPrefixString(String s, String[] words) {
    StringBuilder sb = new StringBuilder();
    for (String word : words) {
      sb.append(word);
      if (s.contentEquals(sb)) {
        return true;
      }
      if (!s.startsWith(sb.toString())) {
        return false;
      }
    }
    return false;
  }
}
