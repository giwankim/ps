package leetcode.p2201_2300;

import java.util.HashMap;
import java.util.Map;

/**
 * <a href="https://leetcode.com/problems/replace-elements-in-an-array/">2295. Replace Elements in
 * an Array</a>
 */
public class ReplaceElementsInAnArray {
  /**
   * @implNote Expected time {@code O(n + m)}, auxiliary space {@code O(n)} for the value-to-index
   *     map, where {@code n = nums.length} and {@code m = operations.length}. Each operation is an
   *     {@code O(1)} expected lookup, removal, and insertion, and removing the replaced value keeps
   *     the map at exactly {@code n} entries. {@code nums} is updated in place and returned.
   */
  public int[] arrayChange(int[] nums, int[][] operations) {
    Map<Integer, Integer> mp = new HashMap<>();
    for (int i = 0; i < nums.length; i++) {
      mp.put(nums[i], i);
    }
    for (int[] op : operations) {
      int idx = mp.get(op[0]);
      nums[idx] = op[1];
      mp.remove(op[0]);
      mp.put(op[1], idx);
    }
    return nums;
  }
}
