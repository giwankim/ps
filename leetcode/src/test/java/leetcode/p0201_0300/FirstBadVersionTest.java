package leetcode.p0201_0300;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class FirstBadVersionTest {
  ReleaseHistory sut = new ReleaseHistory();

  // ===========================================================================================
  // The smallest ranges (Steps 1-6). Every call also runs under the budget described at the
  // bottom of this class, so a loop that stops shrinking its window fails instead of hanging.
  // ===========================================================================================

  // Step 1: the floor. Some version is always bad, so a lone version has to be the bad one.
  //         Returning the last good version instead of the first bad one answers 0
  @Test
  void n1OnlyVersionIsBad() {
    assertThat(sut.firstBadVersion(1, 1)).isEqualTo(1);
  }

  // Step 2: everything is bad. Scanning down while the previous version is bad asks about version
  //         0, which does not exist. Rounding the midpoint up while keeping it with hi = mid probes
  //         version 2 forever
  @Test
  void n2FirstVersionIsBad() {
    assertThat(sut.firstBadVersion(2, 1)).isEqualTo(1);
  }

  // Step 3: the mirror of Step 2. Rounding the midpoint down while keeping it with lo = mid probes
  //         version 1 forever, and a search that starts from hi = n - 1 answers 1
  @Test
  void n2LastVersionIsBad() {
    assertThat(sut.firstBadVersion(2, 2)).isEqualTo(2);
  }

  // Step 4: a bad probe is not yet the answer. The first midpoint, version 2, is bad, but so is
  //         version 1. Returning the first bad version that turns up answers 2
  @Test
  void n3FirstVersionIsBad() {
    assertThat(sut.firstBadVersion(3, 1)).isEqualTo(1);
  }

  // Step 5: a bad probe may still be the answer. The first midpoint is exactly the first bad
  //         version, so a lo < hi loop that discards it with hi = mid - 1 answers 1
  @Test
  void n3MiddleVersionIsBad() {
    assertThat(sut.firstBadVersion(3, 2)).isEqualTo(2);
  }

  // Step 6: a good probe is never the answer. Version 2 is good, so only version 3 is left.
  //         Returning the last good version answers 2, and so does starting from hi = n - 1
  @Test
  void n3LastVersionIsBad() {
    assertThat(sut.firstBadVersion(3, 3)).isEqualTo(3);
  }

  // ===========================================================================================
  // Longer searches, where the window has to shrink from both sides (Steps 7-11).
  // ===========================================================================================

  // Step 7: every probe is bad, so the window only ever shrinks from the right. Stopping at the
  //         first bad probe answers 5, and scanning down from version 10 overruns the budget
  @Test
  void n10FirstVersionIsBad() {
    assertThat(sut.firstBadVersion(10, 1)).isEqualTo(1);
  }

  // Step 8: the mirror of Step 7. The window only ever shrinks from the left. Starting from
  //         hi = n - 1 answers 9, and scanning up from version 1 overruns the budget
  @Test
  void n10LastVersionIsBad() {
    assertThat(sut.firstBadVersion(10, 10)).isEqualTo(10);
  }

  // Step 9: the first midpoint, version 5, is the answer, and the search still has to rule out
  //         versions 1 to 4. Discarding a bad midpoint in a lo < hi loop answers 4
  @Test
  void n10FirstMidpointIsTheAnswer() {
    assertThat(sut.firstBadVersion(10, 5)).isEqualTo(5);
  }

  // Step 10: an even split. Version 4 is the last good one and the answer opens the right half, so
  //          both directions are used. Stopping at the first bad probe answers 6
  @Test
  void n8AnswerOpensTheRightHalf() {
    assertThat(sut.firstBadVersion(8, 5)).isEqualTo(5);
  }

  // Step 11: every possible answer for every small n. An off-by-one that happens to survive the
  //          hand-picked cases depends on the parity of some window, and these cover them all
  @Test
  void everyFirstBadVersionUpToN64() {
    for (int n = 1; n <= 64; n++) {
      for (int bad = 1; bad <= n; bad++) {
        assertThat(sut.firstBadVersion(n, bad)).as("n = %d, bad = %d", n, bad).isEqualTo(bad);
      }
    }
  }

  // ===========================================================================================
  // The official examples (Steps 12-13).
  // ===========================================================================================

  // Step 12: version 3 is good and version 4 is bad. Returning the last good version answers 3.
  //          Discarding a bad midpoint still gets this one right, so passing it proves little
  @Test
  void leetCodeExample1() {
    assertThat(sut.firstBadVersion(5, 4)).isEqualTo(4);
  }

  // Step 13: the same input as Step 1, which rules out treating n = 1 as having no bad version
  @Test
  void leetCodeExample2() {
    assertThat(sut.firstBadVersion(1, 1)).isEqualTo(1);
  }

  // ===========================================================================================
  // The constraint bounds (Steps 14-20). With n near 2^31 - 1 the sum lo + hi overflows an int,
  // and the midpoint turns negative. The call budget is 31 here: halving fits, while a linear
  // scan, a doubling search followed by a binary one, and a ternary search do not. The budget
  // trips on the 32nd call, so these steps need no timeout.
  // ===========================================================================================

  // Step 14: the largest n. Computing (lo + hi) / 2 overflows on the very first probe and asks
  //          about version -1073741824
  @Test
  void nMaxFirstVersionIsBad() {
    assertThat(sut.firstBadVersion(Integer.MAX_VALUE, 1)).isEqualTo(1);
  }

  // Step 15: the largest answer. Starting from hi = n - 1 answers 2147483646, and a ternary search
  //          overruns the budget
  @Test
  void nMaxLastVersionIsBad() {
    assertThat(sut.firstBadVersion(Integer.MAX_VALUE, Integer.MAX_VALUE))
        .isEqualTo(Integer.MAX_VALUE);
  }

  // Step 16: one below the largest answer. Discarding a bad midpoint in a lo < hi loop answers
  //          2147483645
  @Test
  void nMaxSecondToLastVersionIsBad() {
    assertThat(sut.firstBadVersion(Integer.MAX_VALUE, Integer.MAX_VALUE - 1))
        .isEqualTo(Integer.MAX_VALUE - 1);
  }

  // Step 17: the first midpoint is the answer, and it takes the whole budget to prove it.
  //          Discarding it answers 1073741823
  @Test
  void nMaxFirstMidpointIsTheAnswer() {
    assertThat(sut.firstBadVersion(Integer.MAX_VALUE, 1_073_741_824)).isEqualTo(1_073_741_824);
  }

  // Step 18: just right of the first midpoint. Stopping at the first bad probe answers 1610612736
  @Test
  void nMaxAnswerFollowsTheFirstMidpoint() {
    assertThat(sut.firstBadVersion(Integer.MAX_VALUE, 1_073_741_825)).isEqualTo(1_073_741_825);
  }

  // Step 19: the overflow does not need the largest n. Here lo + hi fits on the first probe and
  //          overflows only once lo has moved right, so special-casing 2^31 - 1 is not enough
  @Test
  void overflowAppearsOnlyAfterTheWindowMovesRight() {
    assertThat(sut.firstBadVersion(Integer.MAX_VALUE - 1, Integer.MAX_VALUE - 1))
        .isEqualTo(Integer.MAX_VALUE - 1);
  }

  // Step 20: a large n and an answer with no special structure, so the window shrinks from both
  //          sides many times. Stopping at the first bad probe answers 1860909217
  @Test
  void largeNWithAnUnstructuredAnswer() {
    assertThat(sut.firstBadVersion(2_126_753_390, 1_702_766_719)).isEqualTo(1_702_766_719);
  }

  // ===========================================================================================
  // Hygiene (Step 21).
  // ===========================================================================================

  // Step 21: one instance answers several histories, largest in the middle. Bounds or probe results
  //          cached in a field leak from one call into the next
  @Test
  void sameInstanceAnswersSeveralHistories() {
    assertThat(sut.firstBadVersion(5, 4)).isEqualTo(4);
    assertThat(sut.firstBadVersion(Integer.MAX_VALUE, 1_073_741_825)).isEqualTo(1_073_741_825);
    assertThat(sut.firstBadVersion(5, 2)).isEqualTo(2);
    assertThat(sut.firstBadVersion(1, 1)).isEqualTo(1);
  }

  /**
   * Plays the judge's {@code isBadVersion} API, accepting only versions 1 to n.
   *
   * <p>The statement asks for as few calls as possible. The budget is floor(log2 n) + 1, the worst
   * case of a binary search that probes until its window is empty. One that stops at a single
   * candidate never needs more.
   */
  private static class ReleaseHistory extends FirstBadVersion {
    private int n;
    private int firstBad;
    private int calls;

    int firstBadVersion(int n, int firstBad) {
      this.n = n;
      this.firstBad = firstBad;
      calls = 0;
      return firstBadVersion(n);
    }

    @Override
    boolean isBadVersion(int version) {
      assertThat(version).as("version passed to isBadVersion").isBetween(1, n);
      int budget = Integer.SIZE - Integer.numberOfLeadingZeros(n);
      assertThat(++calls).as("calls to isBadVersion for n = %d", n).isLessThanOrEqualTo(budget);
      return version >= firstBad;
    }
  }
}
