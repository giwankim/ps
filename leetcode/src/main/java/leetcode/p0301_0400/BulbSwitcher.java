package leetcode.p0301_0400;

/** <a href="https://leetcode.com/problems/bulb-switcher/">319. Bulb Switcher</a> */
public class BulbSwitcher {
  /**
   * Bulb {@code i} is toggled once per divisor of {@code i}. Divisors pair up as {@code d} and
   * {@code i / d}, so the count is odd, leaving the bulb on, only when {@code i} is a perfect
   * square. The answer is therefore the number of perfect squares in {@code [1, n]}.
   *
   * @implNote Time {@code O(sqrt(n))} since the loop tries each root until its square exceeds
   *     {@code n}, auxiliary space {@code O(1)}.
   */
  public int bulbSwitch(int n) {
    int ans = 1;
    while (ans * ans <= n) {
      ans++;
    }
    return ans - 1;
  }
}
