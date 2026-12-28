package leetcode.p3901_4000;

/**
 * <a href="https://leetcode.com/problems/minimum-lights-to-illuminate-a-road/">3964. Minimum Lights
 * to Illuminate a Road</a>
 */
public class MinimumLightsToIlluminateARoad {
  /**
   * @implNote Time {@code O(n)} since each bulb records only the two ends of its range in the
   *     difference array, however far it reaches, and the prefix-sum pass and the greedy scan each
   *     visit every position once. Auxiliary space {@code O(n)} for {@code psum}, where {@code n =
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
    for (int i = 0; i < n; i++) {
      if (psum[i] > 0) {
        continue;
      }
      if (i + 1 < n) {
        psum[i + 1]++;
      }
      if (i + 2 < n) {
        psum[i + 2]++;
      }
      ans++;
    }
    return ans;
  }
}
