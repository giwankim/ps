package leetcode.p2001_2100;

import java.util.HashMap;
import java.util.Map;

/**
 * <a href="https://leetcode.com/problems/kth-distinct-string-in-an-array/">2053. Kth Distinct
 * String in an Array</a>
 */
public class KthDistinctStringInAnArray {
  /**
   * @implNote Expected time {@code O(n)}, space {@code O(n)} for the count map, where {@code n =
   *     arr.length}. Each string has at most 5 letters, so hashing and comparing one is
   *     {@code O(1)}.
   */
  public String kthDistinct(String[] arr, int k) {
    Map<String, Integer> cnt = new HashMap<>();
    for (String s : arr) {
      cnt.merge(s, 1, Integer::sum);
    }
    for (String s : arr) {
      if (cnt.get(s) == 1) {
        k--;
      }
      if (k == 0) {
        return s;
      }
    }
    return "";
  }
}
