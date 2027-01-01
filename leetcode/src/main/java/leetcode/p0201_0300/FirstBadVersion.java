package leetcode.p0201_0300;

/** Supplied by the judge. Tests override {@link #isBadVersion}. */
class VersionControl {
  boolean isBadVersion(int version) {
    throw new UnsupportedOperationException("Provided by harness");
  }
}

/** <a href="https://leetcode.com/problems/first-bad-version/">278. First Bad Version</a> */
public class FirstBadVersion extends VersionControl {
  /**
   * Binary search over versions 1 to {@code n}. {@code ans} holds the smallest version known to be
   * bad, so a bad {@code mid} can be dropped from the window after it is recorded.
   *
   * @implNote Time {@code O(log n)}, with at most {@code floor(log2 n) + 1} calls to
   *     {@link #isBadVersion}; space {@code O(1)}.
   */
  public int firstBadVersion(int n) {
    int ans = n;
    int lo = 1;
    int hi = n;
    while (lo <= hi) {
      int mid = lo + (hi - lo) / 2;
      if (isBadVersion(mid)) {
        ans = mid;
        hi = mid - 1;
      } else {
        lo = mid + 1;
      }
    }
    return ans;
  }
}
