package leetcode.p0301_0400;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

class BulbSwitcherTest {
  BulbSwitcher sut = new BulbSwitcher();

  // ===========================================================================================
  // The rounds, one at a time (Steps 1-6). Steps 1, 2 and 4 are the official examples.
  // ===========================================================================================

  // Step 1: the floor of the constraints is 0, not 1. With no bulbs there is nothing to turn on, so
  //         a solution that applies the first round unconditionally answers 1
  @Test
  void leetCodeExample2() {
    assertThat(sut.bulbSwitch(0)).isZero();
  }

  // Step 2: one bulb, one round, and that round is both the first and the last. Skipping either one
  //         answers 0, and so does counting the bulbs that are off
  @Test
  void leetCodeExample3() {
    assertThat(sut.bulbSwitch(1)).isEqualTo(1);
  }

  // Step 3: [on, on] -> [on, off]. The last round toggles bulb 2 back off. A solution that stops
  //         after round n - 1, or that just returns n, answers 2
  @Test
  void n2TurnsTheSecondBulbBackOff() {
    assertThat(sut.bulbSwitch(2)).isEqualTo(1);
  }

  // Step 4: [on, on, on] -> [on, off, on] -> [on, off, off]. Applying only the two rounds spelled
  //         out in the first paragraph answers 2, and so does counting the primes up to n
  @Test
  void leetCodeExample1() {
    assertThat(sut.bulbSwitch(3)).isEqualTo(1);
  }

  // Step 5: [on, off, off, off] after round 3, then round 4 turns bulb 4 back ON. A toggle goes
  //         both ways: a solution whose later rounds only turn bulbs off answers 1, and so does one
  //         that stops after round 3 or that reports only the state of the last bulb
  @Test
  void n4TurnsTheLastBulbBackOn() {
    assertThat(sut.bulbSwitch(4)).isEqualTo(2);
  }

  // Step 6: [on, off, off, on, off]. The mirror of Step 5: here the last bulb ends off while two
  //         earlier ones are on. Reporting only the last bulb answers 0, and stopping after round 3
  //         or after round n - 1 answers 3
  @Test
  void n5CountsEveryBulbAndNotOnlyTheLast() {
    assertThat(sut.bulbSwitch(5)).isEqualTo(2);
  }

  // ===========================================================================================
  // Where the answer changes (Steps 7-12). Each pair sits on the two sides of one change.
  // ===========================================================================================

  // Step 7: still 2, the same as for n = 4. A formula that rounds to the nearest integer, or rounds
  //         up, moves too early and answers 3
  @Test
  void n8IsUnchangedSinceN4() {
    assertThat(sut.bulbSwitch(8)).isEqualTo(2);
  }

  // Step 8: one more bulb and the answer moves. The answers so far change at n = 1 and n = 4, which
  //         also fits "add one each time n is multiplied by 4", and that guess answers 2 here. So
  //         does a strict comparison that leaves out the boundary itself
  @Test
  void n9IsWhereTheAnswerBecomesThree() {
    assertThat(sut.bulbSwitch(9)).isEqualTo(3);
  }

  // Step 9: the last n before the next change. Rounding to nearest or up answers 4
  @Test
  void n15IsStillThree() {
    assertThat(sut.bulbSwitch(15)).isEqualTo(3);
  }

  // Step 10: the other side of Step 9. A strict comparison at the boundary answers 3
  @Test
  void n16IsWhereTheAnswerBecomesFour() {
    assertThat(sut.bulbSwitch(16)).isEqualTo(4);
  }

  // Step 11: far enough out that approaches which were off by one are now far off. Two rounds
  //          answer 50, three rounds answer 49, the primes answer 25, and rounding up answers 10
  @Test
  void n99IsStillNine() {
    assertThat(sut.bulbSwitch(99)).isEqualTo(9);
  }

  // Step 12: the other side of Step 11. Counting the bulbs that are off answers 90, and a strict
  //          comparison at the boundary answers 9
  @Test
  void n100IsWhereTheAnswerBecomesTen() {
    assertThat(sut.bulbSwitch(100)).isEqualTo(10);
  }

  // ===========================================================================================
  // The constraint bounds (Steps 13-15).
  //
  // 10^9 bulbs: simulating the rounds needs about 2 * 10^10 toggles and a gigabyte of booleans, and
  // counting toggles bulb by bulb is slower still. Anything around O(sqrt(n)) finishes in
  // milliseconds. A bare O(n) loop may squeeze under the timeout, so passing here does not prove
  // that a linear solution is the intended one.
  // ===========================================================================================

  // Step 13: the largest n allowed. Rounding to nearest or up answers 31623. A binary search that
  //          squares its midpoint in an int overflows and answers in the hundreds of millions
  @Test
  @Timeout(value = 2, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void maximumN() {
    assertThat(sut.bulbSwitch(1_000_000_000)).isEqualTo(31_622);
  }

  // Step 14: the last n within the constraints at which the answer changes. A strict comparison at
  //          the boundary answers 31621
  @Test
  @Timeout(value = 2, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void largestNWhereTheAnswerChanges() {
    assertThat(sut.bulbSwitch(999_950_884)).isEqualTo(31_622);
  }

  // Step 15: one bulb fewer than Step 14. A float cannot hold this n and rounds it up past the
  //          change, so single-precision arithmetic answers 31622 while double precision is exact
  @Test
  @Timeout(value = 2, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void oneBelowTheLargestChangeNeedsMoreThanFloatPrecision() {
    assertThat(sut.bulbSwitch(999_950_883)).isEqualTo(31_621);
  }

  // ===========================================================================================
  // Hygiene (Step 16).
  // ===========================================================================================

  // Step 16: one instance answers several inputs out of order, the largest in the middle. A count
  //          or a bulb array kept in a field and not reset leaks from one call into the next
  @Test
  void oneInstanceAnswersSeveralInputs() {
    assertThat(sut.bulbSwitch(16)).isEqualTo(4);
    assertThat(sut.bulbSwitch(3)).isEqualTo(1);
    assertThat(sut.bulbSwitch(1000)).isEqualTo(31);
    assertThat(sut.bulbSwitch(0)).isZero();
    assertThat(sut.bulbSwitch(99)).isEqualTo(9);
  }
}
