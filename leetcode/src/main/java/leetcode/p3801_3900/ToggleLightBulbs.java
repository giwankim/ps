package leetcode.p3801_3900;

import java.util.ArrayList;
import java.util.List;

/** <a href="https://leetcode.com/problems/toggle-light-bulbs/">3842. Toggle Light Bulbs</a> */
public class ToggleLightBulbs {
  /**
   * @implNote Time {@code O(n + M)} for one pass that flips a light per toggle and one scan over
   *     the bulb numbers, which yields them in ascending order without a sort. Space {@code O(M)}
   *     for the {@code light} array and the result list, where {@code n = bulbs.size()} and
   *     {@code M = 100} is the largest bulb number.
   */
  public List<Integer> toggleLightBulbs(List<Integer> bulbs) {
    boolean[] light = new boolean[101];
    for (int bulb : bulbs) {
      light[bulb] = !light[bulb];
    }
    List<Integer> res = new ArrayList<>();
    for (int i = 1; i <= 100; i++) {
      if (light[i]) {
        res.add(i);
      }
    }
    return res;
  }
}
