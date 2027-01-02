package leetcode.p1701_1800;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * <a href="https://leetcode.com/problems/second-largest-digit-in-a-string/">1796. Second Largest
 * Digit in a String</a>
 */
public class SecondLargestDigitInAString {
  /**
   * @implNote Time {@code O(n)} for the single pass over the characters, since sorting the at most
   *     10 distinct digits is {@code O(1)}. Auxiliary space {@code O(n)} for the array copied by
   *     {@link String#toCharArray()}, while the set and the list hold at most 10 digits each, where
   *     {@code n = s.length()}.
   */
  public int secondHighest(String s) {
    Set<Integer> set = new HashSet<>();
    for (char c : s.toCharArray()) {
      if (Character.isDigit(c)) {
        set.add(c - '0');
      }
    }
    List<Integer> digits = new ArrayList<>(set);
    digits.sort((a, b) -> Integer.compare(b, a));
    if (digits.size() < 2) {
      return -1;
    }
    return digits.get(1);
  }
}
