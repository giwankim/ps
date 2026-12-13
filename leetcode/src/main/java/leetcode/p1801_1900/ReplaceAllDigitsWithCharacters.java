package leetcode.p1801_1900;

/**
 * <a href="https://leetcode.com/problems/replace-all-digits-with-characters/">1844. Replace All
 * Digits with Characters</a>
 */
public class ReplaceAllDigitsWithCharacters {
  /**
   * @implNote Time {@code O(n)}, space {@code O(n)} for the mutable {@code a} copy, where {@code n
   *     = s.length()}. One pass over the odd indices shifts each preceding letter by its digit in
   *     {@code O(1)}.
   */
  public String replaceDigits(String s) {
    char[] a = s.toCharArray();
    int n = s.length();
    for (int i = 1; i < n; i += 2) {
      a[i] = (char) (a[i - 1] + (a[i] - '0'));
    }
    return String.valueOf(a);
  }
}
