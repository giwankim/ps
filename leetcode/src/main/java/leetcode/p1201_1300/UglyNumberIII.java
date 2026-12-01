package leetcode.p1201_1300;

/** <a href="https://leetcode.com/problems/ugly-number-iii/">1201. Ugly Number III</a> */
public class UglyNumberIII {
  /**
   * @implNote Time {@code O(log R log M)} from a binary search over the answer range with four
   *     Euclidean gcds per inclusion-exclusion count, space {@code O(1)}, where {@code R = 2 *
   *     10^9} is the guaranteed upper bound on the answer and {@code M = max(a, b, c)}.
   */
  public int nthUglyNumber(int n, int a, int b, int c) {
    int lo = 1;
    int hi = 2_000_000_000;
    int ans = -1;
    while (lo <= hi) {
      int mid = lo + (hi - lo) / 2;
      if (count(mid, a, b, c) >= n) {
        ans = mid;
        hi = mid - 1;
      } else {
        lo = mid + 1;
      }
    }
    return ans;
  }

  private long count(int k, int a, int b, int c) {
    // #(ugly numbers) <= k
    return (long) k / a
        + k / b
        + k / c
        - k / lcm(a, b)
        - k / lcm(b, c)
        - k / lcm(a, c)
        + k / lcm(lcm(a, b), c);
  }

  private long gcd(long a, long b) {
    while (b != 0) {
      long temp = b;
      b = a % b;
      a = temp;
    }
    return a;
  }

  private long lcm(long a, long b) {
    return a / gcd(a, b) * b;
  }
}
