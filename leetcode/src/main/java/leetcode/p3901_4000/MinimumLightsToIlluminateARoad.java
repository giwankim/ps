package leetcode.p3901_4000;

/**
 * <a href="https://leetcode.com/problems/minimum-lights-to-illuminate-a-road/">3964. Minimum Lights
 * to Illuminate a Road</a>
 */
public class MinimumLightsToIlluminateARoad {
  /**
   * @implNote Time {@code O(n)} since each bulb records only the two ends of its range in the
   *     difference array, however far it reaches, the prefix-sum pass visits every position once,
   *     and the greedy scan visits each at most once, jumping from a dark position past the three
   *     that one new bulb lights. Auxiliary space {@code O(n)} for {@code psum}, where {@code n =
   *     lights.length}.
   */
  public int minLights(int[] lights) {
    int n = lights.length;
    int[] psum = new int[n + 1];
    for (int i = 0; i < n; i++) {
      if (lights[i] == 0) {
        continue;
      }
      psum[Math.max(0, i - lights[i])]++;
      psum[Math.min(n - 1, i + lights[i]) + 1]--;
    }
    for (int i = 1; i <= n; i++) {
      psum[i] += psum[i - 1];
    }
    int ans = 0;
    int i = 0;
    while (i < n) {
      if (psum[i] > 0) {
        i++;
      } else {
        ans++;
        i += 3;
      }
    }
    return ans;
  }
}
