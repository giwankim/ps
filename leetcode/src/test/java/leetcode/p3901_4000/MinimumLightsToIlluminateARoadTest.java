package leetcode.p3901_4000;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

class MinimumLightsToIlluminateARoadTest {
  MinimumLightsToIlluminateARoad sut = new MinimumLightsToIlluminateARoad();

  // ===========================================================================================
  // No working bulbs: how far one new bulb goes (Steps 1-4).
  // ===========================================================================================

  // Step 1: the smallest road. A new bulb at position 0 has no neighbors to light, so a solution
  //         that always installs at the position after the dark one runs off the road. Rounding 1 /
  //         3 down answers 0
  @Test
  void singleDarkPositionNeedsOneBulb() {
    assertThat(sut.minLights(new int[] {0})).isEqualTo(1);
  }

  // Step 2: the mirror of Step 1. A working bulb lights its own position, so nothing is needed. A
  //         solution that looks only at the length of the road answers 1
  @Test
  void singleWorkingBulbNeedsNothing() {
    assertThat(sut.minLights(new int[] {1})).isZero();
  }

  // Step 3: one bulb in the middle lights all three. Installing on the first dark position itself
  //         wastes its left side, covers only two positions, and answers 2
  @Test
  void threeDarkPositionsShareOneBulb() {
    assertThat(sut.minLights(new int[] {0, 0, 0})).isEqualTo(1);
  }

  // Step 4: 7 = 3 + 3 + 1, and the leftover position still costs a bulb. Rounding down answers 2,
  //         two positions per bulb answers 4, and one bulb per dark stretch answers 1
  @Test
  void sevenDarkPositionsRoundUpToThreeBulbs() {
    assertThat(sut.minLights(new int[] {0, 0, 0, 0, 0, 0, 0})).isEqualTo(3);
  }

  // ===========================================================================================
  // What a working bulb lights (Steps 5-11).
  // ===========================================================================================

  // Step 5: a zero means "no bulb here", not "dark here". Both zeros are lit by the bulb between
  //         them. Treating every zero as dark answers 2
  @Test
  void workingBulbLightsBothNeighbors() {
    assertThat(sut.minLights(new int[] {0, 1, 0})).isZero();
  }

  // Step 6: the value is the reach. Giving working bulbs the reach of 1 that new bulbs have leaves
  //         both ends dark and answers 2
  @Test
  void strengthTwoReachesTwoPositionsEachWay() {
    assertThat(sut.minLights(new int[] {0, 0, 2, 0, 0})).isZero();
  }

  // Step 7: light travels to the right. A solution that only spreads it to the left answers 1
  @Test
  void bulbAtTheLeftEndLightsRightward() {
    assertThat(sut.minLights(new int[] {2, 0, 0})).isZero();
  }

  // Step 8: the mirror of Step 7. A single left-to-right scan that only carries light forward has
  //         already passed positions 0 and 1 when it meets the bulb, and answers 1
  @Test
  void bulbAtTheRightEndLightsLeftward() {
    assertThat(sut.minLights(new int[] {0, 0, 2})).isZero();
  }

  // Step 9: the right end of the range is inclusive. Positions 0 to 2 are lit, leaving exactly
  //         three dark ones. Stopping one short leaves four and answers 2
  @Test
  void rightEndOfTheReachIsInclusive() {
    assertThat(sut.minLights(new int[] {2, 0, 0, 0, 0, 0})).isEqualTo(1);
  }

  // Step 10: the mirror of Step 9. Positions 3 to 5 are lit, and an exclusive left end answers 2
  @Test
  void leftEndOfTheReachIsInclusive() {
    assertThat(sut.minLights(new int[] {0, 0, 0, 0, 0, 2})).isEqualTo(1);
  }

  // Step 11: the reach is clamped to the road. This bulb covers everything to its left exactly and
  //          runs two positions past the right end, which must neither fail nor wrap around
  @Test
  void reachPastTheEndOfTheRoadIsClamped() {
    assertThat(sut.minLights(new int[] {0, 0, 0, 3, 0})).isZero();
  }

  // ===========================================================================================
  // Several working bulbs (Steps 12-15).
  // ===========================================================================================

  // Step 12: ranges that touch without overlapping. Positions 0 to 2 and 3 to 5 leave no gap, while
  //          exclusive ends answer 3
  @Test
  void touchingRangesLeaveNoGap() {
    assertThat(sut.minLights(new int[] {0, 1, 0, 0, 1, 0})).isZero();
  }

  // Step 13: both positions are lit twice, which is still lit. Toggling a flag per bulb instead of
  //          counting them turns the road dark again and answers 1
  @Test
  void positionLitTwiceIsStillLit() {
    assertThat(sut.minLights(new int[] {1, 1})).isZero();
  }

  // Step 14: the strong bulb at position 0 lights the whole road. A scan that lets the weaker bulb
  //          overwrite the reach, instead of keeping the farthest one, believes positions 3 and 4
  //          are dark and answers 1
  @Test
  void weakerBulbDoesNotShortenAnEarlierReach() {
    assertThat(sut.minLights(new int[] {4, 1, 0, 0, 0})).isZero();
  }

  // Step 15: the mirror of Step 14. Asking only the nearest bulb on the right, which reaches back
  //          to position 2, misses the stronger one behind it and answers 1
  @Test
  void strongerBulbBehindAWeakerOneStillReachesBack() {
    assertThat(sut.minLights(new int[] {0, 0, 0, 1, 4})).isZero();
  }

  // ===========================================================================================
  // Counting the dark stretches (Steps 16-22). A working bulb lights at least three positions in
  // the middle of a road, so one new bulb can never serve two different dark stretches.
  // ===========================================================================================

  // Step 16: a dark stretch of one between two bulbs. Rounding 1 / 3 down answers 0
  @Test
  void singleDarkPositionBetweenTwoBulbs() {
    assertThat(sut.minLights(new int[] {1, 0, 0, 0, 1})).isEqualTo(1);
  }

  // Step 17: positions 2 to 4 are dark, an exact fit for one bulb. Counting the zeros instead of
  //          the dark positions sees a stretch of five and answers 2
  @Test
  void threeDarkPositionsBetweenTwoBulbs() {
    assertThat(sut.minLights(new int[] {1, 0, 0, 0, 0, 0, 1})).isEqualTo(1);
  }

  // Step 18: one position wider than Step 17, so a second bulb is needed. One bulb per stretch, or
  //          rounding 4 / 3 down, answers 1
  @Test
  void fourDarkPositionsBetweenTwoBulbs() {
    assertThat(sut.minLights(new int[] {1, 0, 0, 0, 0, 0, 0, 1})).isEqualTo(2);
  }

  // Step 19: positions 0 and 4 are dark, too far apart to share. Pooling them into a total of two
  //          and dividing by 3 answers 1. So does never counting the stretch that ends with the
  //          road
  @Test
  void separateDarkEndsDoNotShareABulb() {
    assertThat(sut.minLights(new int[] {0, 0, 1, 0, 0})).isEqualTo(2);
  }

  // Step 20: stretches of 4 and 1 cost 2 + 1. Pooling five dark positions, one bulb per stretch,
  //          and taking the longest stretch alone all answer 2
  @Test
  void longStretchThenShortStretch() {
    assertThat(sut.minLights(new int[] {0, 0, 0, 0, 0, 1, 0, 0})).isEqualTo(3);
  }

  // Step 21: the mirror of Step 20, stretches of 1 and 4. Losing the stretch that ends with the
  //          road, because no lit position follows to close it, answers 1
  @Test
  void shortStretchThenLongStretch() {
    assertThat(sut.minLights(new int[] {0, 0, 1, 0, 0, 0, 0, 0})).isEqualTo(3);
  }

  // Step 22: everything together. Positions 3 to 5 and 7 to 11 are lit, so the dark stretches are
  //          3, 1 and 4 wide and cost 1 + 1 + 2. Pooling answers 3, and exclusive ends answer 5
  @Test
  void threeStretchesOfDifferentWidths() {
    assertThat(sut.minLights(new int[] {0, 0, 0, 0, 1, 0, 0, 0, 0, 2, 0, 0, 0, 0, 0, 0}))
        .isEqualTo(4);
  }

  // ===========================================================================================
  // The official examples (Steps 23-24).
  // ===========================================================================================

  // Step 23: the second bulb hangs over the end of the road and lights only two positions. Dividing
  //          4 by 3 and rounding down answers 1
  @Test
  void leetCodeExample1() {
    assertThat(sut.minLights(new int[] {0, 0, 0, 0})).isEqualTo(2);
  }

  // Step 24: only position 0 is dark. The new bulb may light positions that are already visible,
  //          and treating every zero as dark answers 2
  @Test
  void leetCodeExample2() {
    assertThat(sut.minLights(new int[] {0, 0, 0, 2, 0})).isEqualTo(1);
  }

  // ===========================================================================================
  // The constraint bounds (Steps 25-31). With 10^5 positions, O(n) finishes in milliseconds. Two
  // O(n^2) solutions need several seconds, each on a different input: marking every position in
  // every bulb's range one by one (Step 26) and checking every bulb for every position (Step 29).
  // Marking whole ranges with Arrays.fill is also O(n^2) but vectorized, so it needs only about
  // 0.1 seconds per road and is caught by many roads in a row (Step 31). The sum of a position and
  // a strength is at most 2 * 10^5, so int never overflows.
  // ===========================================================================================

  // Step 25: the largest possible answer. Rounding down answers 33333
  @Test
  @Timeout(value = 2, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void longestRoadWithNoWorkingBulbs() {
    assertThat(sut.minLights(new int[100_000])).isEqualTo(33_334);
  }

  // Step 26: every bulb covers the whole road, so marking each range costs 10^10 writes
  @Test
  @Timeout(value = 2, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void everyBulbAtMaximumStrength() {
    int[] lights = new int[100_000];
    Arrays.fill(lights, 100_000);

    assertThat(sut.minLights(lights)).isZero();
  }

  // Step 27: one bulb at the far right lights everything behind it. A forward-only scan answers
  //          33333
  @Test
  @Timeout(value = 2, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void lastBulbAtMaximumStrengthLightsTheWholeRoad() {
    int[] lights = new int[100_000];
    lights[99_999] = 100_000;

    assertThat(sut.minLights(lights)).isZero();
  }

  // Step 28: a weak bulb in the middle of every block of seven. The dark stretches are 2 wide at
  //          the start and 4 wide after that, 14286 in all. Pooling answers 19048, and one bulb per
  //          stretch answers 14286
  @Test
  @Timeout(value = 2, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void thousandsOfSeparateStretches() {
    int[] lights = new int[100_000];
    Arrays.setAll(lights, i -> i % 7 == 3 ? 1 : 0);

    assertThat(sut.minLights(lights)).isEqualTo(28_571);
  }

  // Step 29: strengths 50000, 49999, down to 1 on the left half, all reaching exactly position
  //          50000. The other 49999 positions are dark, and each one makes a bulb-by-bulb check try
  //          them all
  @Test
  @Timeout(value = 2, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void leftHalfOfBulbsAllReachingTheMiddle() {
    int[] lights = new int[100_000];
    Arrays.setAll(lights, i -> Math.max(0, 50_000 - i));

    assertThat(sut.minLights(lights)).isEqualTo(16_667);
  }

  // Step 30: the mirror of Step 29. Strengths 1 to 50000 on the right half all reach back exactly
  //          to position 49999, leaving 49999 dark positions on the left
  @Test
  @Timeout(value = 2, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void rightHalfOfBulbsAllReachingTheMiddle() {
    int[] lights = new int[100_000];
    Arrays.setAll(lights, i -> Math.max(0, i - 49_999));

    assertThat(sut.minLights(lights)).isEqualTo(16_667);
  }

  // Step 31: 100 large roads against one time limit, because the judge runs hundreds of cases.
  //          Three positions in ten have no bulb and the other strengths are spread over the whole
  //          range, like the judge's input that exceeded the limit. Filling every bulb's range
  //          takes over 4 seconds in total, while a linear pass per road takes well under one
  @Test
  @Timeout(value = 2, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void hundredLargeRoadsWithMixedStrengths() {
    int[] lights = new int[100_000];
    Arrays.setAll(lights, i -> i % 10 < 3 ? 0 : (int) (i * 7_919L % 100_000) + 1);

    for (int road = 0; road < 100; road++) {
      assertThat(sut.minLights(lights.clone())).isZero();
    }
  }

  // ===========================================================================================
  // Hygiene (Step 32).
  // ===========================================================================================

  // Step 32: one instance, several roads, the longest in the middle. Coverage or a count kept in a
  //          field leaks from one call into the next
  @Test
  void oneInstanceAnswersSeveralInputs() {
    assertThat(sut.minLights(new int[] {0, 0, 0, 2, 0})).isEqualTo(1);
    assertThat(sut.minLights(new int[] {0, 0, 0, 0, 1, 0, 0, 0, 0, 2, 0, 0, 0, 0, 0, 0}))
        .isEqualTo(4);
    assertThat(sut.minLights(new int[] {1})).isZero();
    assertThat(sut.minLights(new int[] {0, 0, 0, 0})).isEqualTo(2);
  }
}
