package leetcode.p1701_1800;

/**
 * <a href="https://leetcode.com/problems/second-largest-digit-in-a-string/">1796. Second Largest
 * Digit in a String</a>
 */
public class SecondLargestDigitInAString {
  /**
   * @implNote Time {@code O(n)} for the single pass that tracks the two largest distinct digits,
   *     auxiliary space {@code O(n)} for the array copied by {@link String#toCharArray()}, where
   *     {@code n = s.length()}.
   */
  public int secondHighest(String s) {
    int first = -1;
    int second = -1;
    for (char c : s.toCharArray()) {
      if (!Character.isDigit(c)) {
        continue;
      }
      int digit = c - '0';
      if (digit > first) {
        second = first;
        first = digit;
      } else if (digit < first && digit > second) {
        second = digit;
      }
    }
    return second;
  }
}
