package leetcode.p3801_3900;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

class LongestArithmeticSequenceAfterChangingAtMostOneElementTest {
  LongestArithmeticSequenceAfterChangingAtMostOneElement sut =
      new LongestArithmeticSequenceAfterChangingAtMostOneElement();

  // ===========================================================================================
  // No replacement needed, and the floor (Steps 1-4).
  // ===========================================================================================

  // Step 1: smallest valid length (4 <= nums.length), already arithmetic. "At most one" allows zero
  //         replacements. A solution that always adds 1 to the longest run for the replaced element
  //         answers 5, longer than the array itself
  @Test
  void alreadyArithmeticArrayIsCappedAtItsOwnLength() {
    assertThat(sut.longestArithmetic(new int[] {1, 2, 3, 4})).isEqualTo(4);
  }

  // Step 2: the common difference may be negative. A solution that only grows runs upward misses
  //         that the whole array already qualifies
  @Test
  void commonDifferenceMayBeNegative() {
    assertThat(sut.longestArithmetic(new int[] {9, 7, 5, 3})).isEqualTo(4);
  }

  // Step 3: the common difference may also be 0, so a solution that uses 0 as its "no difference
  //         yet" marker is caught here
  @Test
  void commonDifferenceMayBeZero() {
    assertThat(sut.longestArithmetic(new int[] {5, 5, 5, 5})).isEqualTo(4);
  }

  // Step 4: no three neighbors are arithmetic, yet the answer is 3 and never less. Any two
  //         neighbors fix a difference, and the element beside them can be replaced to continue it.
  //         A solution that ignores the replacement answers 2
  @Test
  void anyTwoNeighborsPlusTheReplacementGiveThree() {
    assertThat(sut.longestArithmetic(new int[] {1, 2, 4, 8})).isEqualTo(3);
  }

  // ===========================================================================================
  // Extending one run at its edge (Steps 5-9). The replaced element has only one useful side.
  // ===========================================================================================

  // Step 5: the misfit is the last element, 50 -> 4. A loop over replacement positions that stops
  //         before the end because it reads nums[i + 1] answers 3
  @Test
  void lastElementIsReplacedToExtendTheRunBeforeIt() {
    assertThat(sut.longestArithmetic(new int[] {1, 2, 3, 50})).isEqualTo(4);
  }

  // Step 6: the mirror of Step 5. The misfit is the first element, 50 -> 1, so a loop that starts
  //         at index 1 because it reads nums[i - 1] answers 3
  @Test
  void firstElementIsReplacedToExtendTheRunAfterIt() {
    assertThat(sut.longestArithmetic(new int[] {50, 2, 3, 4})).isEqualTo(4);
  }

  // Step 7: "any integer" includes negative ones, 9 -> -1. The 1 <= nums[i] constraint describes
  //         the input and not the replacement, so a solution that range-checks the new value
  //         answers 3
  @Test
  void replacementMayBeNegative() {
    assertThat(sut.longestArithmetic(new int[] {9, 1, 3, 5})).isEqualTo(4);
  }

  // Step 8: the other end of the same reading. 1 -> 100001 lies above the largest legal input value
  @Test
  void replacementMayExceedTheLargestInputValue() {
    assertThat(sut.longestArithmetic(new int[] {99998, 99999, 100000, 1})).isEqualTo(4);
  }

  // Step 9: the best replacement can break a longer-looking run. [1,2,3] shares its 3 with
  //         [3,5,7,9], and replacing the 2 with 1 gives [1,3,5,7,9]. A solution that splits the
  //         array into disjoint runs sees only [1,2,3] and [5,7,9] and answers 4
  @Test
  void runsMayShareTheirBoundaryElement() {
    assertThat(sut.longestArithmetic(new int[] {1, 2, 3, 5, 7, 9})).isEqualTo(5);
  }

  // ===========================================================================================
  // Bridging two runs through the replaced element (Steps 10-22).
  //
  // Replacing nums[i] joins both sides only when nums[i + 1] - nums[i - 1] is twice the common
  // difference. Each side then contributes its whole run when that run already has the difference,
  // and only its nearest element when it does not.
  // ===========================================================================================

  // Step 10: 9 -> 3 joins [1,2] and [4,5]. A solution that only extends a run at its edge answers 3
  @Test
  void replacementJoinsTheRunsOnBothSides() {
    assertThat(sut.longestArithmetic(new int[] {1, 2, 9, 4, 5})).isEqualTo(5);
  }

  // Step 11: the same join going down, 1 -> 6, where the gap across the replaced element is
  //          negative
  @Test
  void replacementJoinsTwoDecreasingRuns() {
    assertThat(sut.longestArithmetic(new int[] {10, 8, 1, 4, 2})).isEqualTo(5);
  }

  // Step 12: the same join with difference 0, 1 -> 7. A gap of 0 is a valid gap
  @Test
  void replacementJoinsTwoConstantRuns() {
    assertThat(sut.longestArithmetic(new int[] {7, 7, 1, 7, 7})).isEqualTo(5);
  }

  // Step 13: the gap from 1 to 2 is odd, so no integer fits in the middle and the runs stay apart.
  //          Integer division turns 1 / 2 into 0, which matches both constant runs, so a solution
  //          without a parity check answers 5
  @Test
  void oddGapCannotBeBridged() {
    assertThat(sut.longestArithmetic(new int[] {1, 1, 9, 2, 2})).isEqualTo(3);
  }

  // Step 14: the mirror of Step 13 with a gap of -1. In Java -1 % 2 is -1, so a parity check
  //          written as "remainder equals 1" passes Step 13 and still answers 5 here
  @Test
  void negativeOddGapCannotBeBridged() {
    assertThat(sut.longestArithmetic(new int[] {2, 2, 9, 1, 1})).isEqualTo(3);
  }

  // Step 15: only the left run has the bridging difference. 9 -> 4 gives [1,2,3,4,5], where the 5
  //          counts although the run it starts, [5,9], has difference 4. A solution that demands
  //          matching runs on both sides answers 4
  @Test
  void bridgeReachesOneElementPastAMatchingLeftRun() {
    assertThat(sut.longestArithmetic(new int[] {1, 2, 3, 9, 5, 9, 2})).isEqualTo(5);
  }

  // Step 16: the mirror of Step 15, where only the right run matches. 9 -> 4 gives [5,4,3,2,1]
  @Test
  void bridgeReachesOneElementBeforeAMatchingRightRun() {
    assertThat(sut.longestArithmetic(new int[] {2, 9, 5, 9, 3, 2, 1})).isEqualTo(5);
  }

  // Step 17: the far side can be a single element at the edge of the array, with no difference of
  //          its own. 9 -> 3 gives [1,3,5,7,9]. A solution that needs two elements there answers 4
  @Test
  void bridgeReachesASingleElementAtTheEdge() {
    assertThat(sut.longestArithmetic(new int[] {1, 9, 5, 7, 9})).isEqualTo(5);
  }

  // Step 18: both runs have difference 1, but the gap from 3 to 7 calls for 2. Equal differences
  //          are not enough to join. A solution that skips the gap check answers 7
  @Test
  void runsWithEqualDifferencesButAWrongGapStayApart() {
    assertThat(sut.longestArithmetic(new int[] {1, 2, 3, 9, 7, 8, 9})).isEqualTo(4);
  }

  // Step 19: the misfit is replaced and not deleted, so it still takes up a position. Dropping the
  //          50 would leave 1 through 6 and answer 6
  @Test
  void misfitIsReplacedRatherThanDeleted() {
    assertThat(sut.longestArithmetic(new int[] {1, 2, 3, 50, 4, 5, 6})).isEqualTo(4);
  }

  // Step 20: Step 10 with runs of three, 10 -> 4. Each side must contribute its true length, so a
  //          solution whose run table never grows past 2 on one side passes Step 10 and answers 6
  @Test
  void replacementJoinsRunsLongerThanTwo() {
    assertThat(sut.longestArithmetic(new int[] {1, 2, 3, 10, 5, 6, 7})).isEqualTo(7);
  }

  // Step 21: 10 -> 4 gives [1,2,3,4,5], and the mismatched pair [5,9] ends the array. A solution
  //          that drops the whole bridge when the right run mismatches answers 4
  @Test
  void bridgeReachesOneElementIntoAMismatchedPairAtTheEnd() {
    assertThat(sut.longestArithmetic(new int[] {1, 2, 3, 10, 5, 9})).isEqualTo(5);
  }

  // Step 22: the mirror of Step 21, where the mismatched pair [9,3] starts the array. 10 -> 4 gives
  //          [3,4,5,6,7]
  @Test
  void bridgeReachesOneElementIntoAMismatchedPairAtTheStart() {
    assertThat(sut.longestArithmetic(new int[] {9, 3, 10, 5, 6, 7})).isEqualTo(5);
  }

  // ===========================================================================================
  // Scope of the selection and of the single replacement (Steps 23-24).
  // ===========================================================================================

  // Step 23: the title says "sequence" but the statement asks for a subarray. The subsequence
  //          1, 2, 3, 4 at the even indices has length 4 before any replacement
  @Test
  void selectionMustBeContiguous() {
    assertThat(sut.longestArithmetic(new int[] {1, 9, 2, 8, 3, 7, 4})).isEqualTo(3);
  }

  // Step 24: two misfits and one replacement. The winner is [4,5,6,7,8,9], whose first two elements
  //          also belong to the earlier window [1,2,3,4,5]. Replacing both answers 9, and a scan
  //          that restarts right after the second misfit never sees the 4 and 5
  @Test
  void onlyOneOfTwoMisfitsCanBeReplaced() {
    assertThat(sut.longestArithmetic(new int[] {1, 2, 9, 4, 5, 9, 7, 8, 9})).isEqualTo(6);
  }

  // ===========================================================================================
  // The official examples (Steps 25-26).
  // ===========================================================================================

  // Step 25: 10 -> 3 completes [9,7,5,3,1]. Extending [9,7,5] without looking past the replaced
  //          element answers 4
  @Test
  void leetCodeExample1() {
    assertThat(sut.longestArithmetic(new int[] {9, 7, 5, 10, 1})).isEqualTo(5);
  }

  // Step 26: [1,2] and [6,7] share a difference, but they are adjacent with nothing between them to
  //          replace. The explanation's 1 -> -2 confirms that a negative replacement is legal
  @Test
  void leetCodeExample2() {
    assertThat(sut.longestArithmetic(new int[] {1, 2, 6, 7})).isEqualTo(3);
  }

  // ===========================================================================================
  // Constraint bounds and instance reuse (Steps 27-32).
  //
  // 10^5 elements. Rescanning both directions from every replacement position costs about 10^10
  // steps on the long runs below and takes seconds, while run lengths precomputed from each side
  // answer in milliseconds. The limit is 1 second because a tight quadratic loop can finish
  // within 5.
  // ===========================================================================================

  // Step 27: every element equal to the largest value, so every rescan covers the whole array
  @Test
  @Timeout(value = 1, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void maximumLengthConstantArrayIsOneRun() {
    int[] nums = new int[100_000];
    Arrays.fill(nums, 100_000);

    assertThat(sut.longestArithmetic(nums)).isEqualTo(100_000);
  }

  // Step 28: 1 through 10^5 with the middle overwritten. Two runs of about 50000 join into the
  //          whole array. A recursive run computation would also go deep enough here to risk the
  //          stack
  @Test
  @Timeout(value = 1, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void maximumLengthRampWithOneMisfitIsFullyRepaired() {
    int[] nums = ramp(100_000);
    nums[50_000] = 1;

    assertThat(sut.longestArithmetic(nums)).isEqualTo(100_000);
  }

  // Step 29: misfits at indices 30000 and 70000. Repairing the first gives indices 0 to 69999,
  //          which beats the 69999 elements from repairing the second by exactly one
  @Test
  @Timeout(value = 1, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void maximumLengthRampWithTwoMisfitsRepairsTheBetterOne() {
    int[] nums = ramp(100_000);
    nums[30_000] = 1;
    nums[70_000] = 1;

    assertThat(sut.longestArithmetic(nums)).isEqualTo(70_000);
  }

  // Step 30: the two extreme values alternating, so differences swing between 99999 and -99999. The
  //          repair gives three equal values and the fourth is always the other extreme
  @Test
  @Timeout(value = 1, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void maximumLengthAlternatingExtremesNeverPassThree() {
    int[] nums = new int[100_000];
    Arrays.setAll(nums, i -> i % 2 == 0 ? 1 : 100_000);

    assertThat(sut.longestArithmetic(nums)).isEqualTo(3);
  }

  // Step 31: a sawtooth of 100 teeth, each climbing from 1 to 1000. The drop between teeth cannot
  //          be bridged, so the best is one tooth plus one replaced neighbor
  @Test
  @Timeout(value = 1, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void maximumLengthSawtoothExtendsOneToothByOne() {
    int[] nums = new int[100_000];
    Arrays.setAll(nums, i -> 1 + i % 1_000);

    assertThat(sut.longestArithmetic(nums)).isEqualTo(1_001);
  }

  // Step 32: one instance answers arrays of different lengths, largest in the middle. A best length
  //          or a run table kept on the instance leaks 100000 into the later, shorter answers
  @Test
  @Timeout(value = 1, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void oneInstanceAnswersArraysOfAnyLengthInAnyOrder() {
    assertThat(sut.longestArithmetic(new int[] {9, 7, 5, 10, 1})).isEqualTo(5);
    assertThat(sut.longestArithmetic(ramp(100_000))).isEqualTo(100_000);
    assertThat(sut.longestArithmetic(new int[] {1, 2, 6, 7})).isEqualTo(3);
    assertThat(sut.longestArithmetic(new int[] {1, 2, 3, 50, 4, 5, 6})).isEqualTo(4);
  }

  private static int[] ramp(int n) {
    int[] nums = new int[n];
    Arrays.setAll(nums, i -> i + 1);
    return nums;
  }
}
