package leetcode.p3801_3900;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** <a href="https://leetcode.com/problems/toggle-light-bulbs/">3842. Toggle Light Bulbs</a> */
public class ToggleLightBulbs {
  /**
   * @implNote Time {@code O(n log n)} for the sort, which dominates the linear scan that adds or
   *     removes each bulb at the tail of {@code res} in {@code O(1)}. Space {@code O(n)} for the
   *     array copy {@code a} and the result list, where {@code n = bulbs.size()}.
   */
  public List<Integer> toggleLightBulbs(List<Integer> bulbs) {
    int n = bulbs.size();
    int[] a = new int[n];
    for (int i = 0; i < n; i++) {
      a[i] = bulbs.get(i);
    }
    Arrays.sort(a);
    List<Integer> res = new ArrayList<>();
    for (int bulb : a) {
      if (res.isEmpty() || bulb != res.getLast()) {
        res.add(bulb);
      } else {
        res.removeLast();
      }
    }
    return res;
  }
}
