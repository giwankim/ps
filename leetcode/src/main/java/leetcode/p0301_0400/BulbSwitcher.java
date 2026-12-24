package leetcode.p0301_0400;

/** <a href="https://leetcode.com/problems/bulb-switcher/">319. Bulb Switcher</a> */
public class BulbSwitcher {
  /**
   * Bulb {@code i} is toggled once per divisor of {@code i}. Divisors pair up as {@code d} and
   * {@code i / d}, so the count is odd, leaving the bulb on, only when {@code i} is a perfect
   * square. The answer is therefore the number of perfect squares in {@code [1, n]}, which is
   * {@code floor(sqrt(n))}.
   *
   * @implNote Time {@code O(1)}, auxiliary space {@code O(1)}. The cast is safe because a
   *     {@code double} holds every {@code int} exactly and is precise enough that {@link Math#sqrt}
   *     never rounds a non-square up to the next integer.
   */
  public int bulbSwitch(int n) {
    return (int) Math.sqrt(n);
  }
}
