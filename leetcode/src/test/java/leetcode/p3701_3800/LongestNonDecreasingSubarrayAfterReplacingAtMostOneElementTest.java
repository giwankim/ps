package leetcode.p3701_3800;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

class LongestNonDecreasingSubarrayAfterReplacingAtMostOneElementTest {
  private static final int MAX_N = 100_000;
  private static final int MAX_VALUE = 1_000_000_000;

  LongestNonDecreasingSubarrayAfterReplacingAtMostOneElement sut =
      new LongestNonDecreasingSubarrayAfterReplacingAtMostOneElement();

  // ===========================================================================================
  // The floor, and runs that need no replacement (Steps 1-4).
  // ===========================================================================================

  // Step 1: the smallest legal input. Replacing the only element does not make the array longer, so
  //         "longest run + 1" without a cap at n answers 2
  @Test
  void singleElementIsARunOfOne() {
    assertThat(sut.longestSubarray(new int[] {7})).isEqualTo(1);
  }

  // Step 2: "at most one" includes zero. The whole array already qualifies and the uncapped
  //         "longest run + 1" answers 5
  @Test
  void increasingArrayNeedsNoReplacement() {
    assertThat(sut.longestSubarray(new int[] {1, 2, 3, 4})).isEqualTo(4);
  }

  // Step 3: negative values are ordinary values. A scan seeded with a previous value of 0 sees a
  //         drop before the first element and spends its replacement there
  @Test
  void negativeIncreasingArrayNeedsNoReplacement() {
    assertThat(sut.longestSubarray(new int[] {-3, -2, -1})).isEqualTo(3);
  }

  // Step 4: one drop between two elements. Either side can be replaced, so any two adjacent
  //         elements are fixable. A solution that never replaces answers 1
  @Test
  void twoDecreasingElementsAreFixedByOneReplacement() {
    assertThat(sut.longestSubarray(new int[] {5, 1})).isEqualTo(2);
  }

  // ===========================================================================================
  // Extending one run by one slot (Steps 5-8).
  // ===========================================================================================

  // Step 5: the run [1, 2, 3] grows to the right by raising the 0 to 3. Checking only whether two
  //         runs can be joined across an interior element answers 3
  @Test
  void lastElementIsReplacedToExtendTheRunBeforeIt() {
    assertThat(sut.longestSubarray(new int[] {1, 2, 3, 0})).isEqualTo(4);
  }

  // Step 6: the mirror of Step 5. The run [1, 2, 3] grows to the left by lowering the 9. A solution
  //         that always overwrites the lower element of a drop turns the 1 into 9 and answers 3
  @Test
  void firstElementIsReplacedToExtendTheRunAfterIt() {
    assertThat(sut.longestSubarray(new int[] {9, 1, 2, 3})).isEqualTo(4);
  }

  // Step 7: one replacement repairs one drop, not two. The neighbors of the 2 are 3 and 1, so no
  //         middle value fits between them. Joining across it without comparing them answers 3
  @Test
  void threeDecreasingElementsCannotAllBeKept() {
    assertThat(sut.longestSubarray(new int[] {3, 2, 1})).isEqualTo(2);
  }

  // Step 8: the same limit on a longer slope: every run has length 1 and grows to exactly 2
  @Test
  void strictlyDecreasingArrayReachesTwo() {
    assertThat(sut.longestSubarray(new int[] {5, 4, 3, 2, 1})).isEqualTo(2);
  }

  // ===========================================================================================
  // Joining two runs across the replaced element (Steps 9-14).
  // ===========================================================================================

  // Step 9: a spike. Lowering the 9 to 2 or 3 joins [1, 2] and [3, 4]. Overwriting only the lower
  //         element of the drop raises the 3 instead and answers 4, and so does counting the two
  //         runs but not the replaced element between them
  @Test
  void spikeIsLoweredToJoinBothSides() {
    assertThat(sut.longestSubarray(new int[] {1, 2, 9, 3, 4})).isEqualTo(5);
  }

  // Step 10: the mirror of Step 9, a dip. Raising the 0 joins the same two runs. Overwriting only
  //          the higher element of the drop lowers the 2 instead and answers 4
  @Test
  void dipIsRaisedToJoinBothSides() {
    assertThat(sut.longestSubarray(new int[] {1, 2, 0, 3, 4})).isEqualTo(5);
  }

  // Step 11: equal neighbors leave room for a replacement, because non-decreasing allows ties. The
  //          1 becomes 4. Requiring the left neighbor to be strictly smaller answers 4, as does
  //          demanding a gap of 2, which is the rule for a strictly increasing result
  @Test
  void equalNeighborsCanBeJoined() {
    assertThat(sut.longestSubarray(new int[] {4, 4, 1, 4, 4})).isEqualTo(5);
  }

  // Step 12: a single drop, 6 to 1, does not mean the whole array is fixable. Lowering the 6 leaves
  //          5 above 1, and raising the 1 leaves 6 above 2. The best is [1, 2, 3, 4] plus one slot
  //          on its left. A sliding window that allows one drop answers 6
  @Test
  void singleDropWithTooLargeAGapOnlyExtendsTheRightRun() {
    assertThat(sut.longestSubarray(new int[] {5, 6, 1, 2, 3, 4})).isEqualTo(5);
  }

  // Step 13: the mirror of Step 12. The longer run [1, 2, 8, 9] is on the left and takes one slot
  //          on its right. The window that allows one drop answers 7
  @Test
  void singleDropWithTooLargeAGapOnlyExtendsTheLeftRun() {
    assertThat(sut.longestSubarray(new int[] {1, 2, 8, 9, 3, 4, 5})).isEqualTo(5);
  }

  // Step 14: the same join with negative values. The -9 becomes -4 or -3
  @Test
  void dipBetweenNegativeRunsIsRaised() {
    assertThat(sut.longestSubarray(new int[] {-5, -4, -9, -3, -2})).isEqualTo(5);
  }

  // ===========================================================================================
  // Choosing among several candidates (Steps 15-17).
  // ===========================================================================================

  // Step 15: the longest run is not always part of the answer. [1, 2, 3, 4] comes first but only
  //          grows to 5, while [0, 1, 2] and [3, 4, 5] join across the 9 for 7. Growing only the
  //          longest run answers 5
  @Test
  void twoShorterRunsBeatTheLongestRun() {
    assertThat(sut.longestSubarray(new int[] {1, 2, 3, 4, 0, 1, 2, 9, 3, 4, 5})).isEqualTo(7);
  }

  // Step 16: every spike could be lowered, but the budget is one for the whole subarray. Lowering
  //          the second 9 gives [2, 3, 3, 9], and the next drop ends it. Lowering every spike
  //          would answer 7
  @Test
  void onlyOneOfSeveralSpikesCanBeLowered() {
    assertThat(sut.longestSubarray(new int[] {1, 9, 2, 9, 3, 9, 4})).isEqualTo(4);
  }

  // Step 17: overlapping choices. Replacing the 0 joins [3, 4] and [5, 6, 7] for 6, and replacing
  //          the 9 joins [1, 2] and [3, 4] for 5. The middle run belongs to both candidates.
  //          Overwriting only the higher element of a drop cannot raise the 0 and answers 5
  @Test
  void laterJoinSharingARunWithAnEarlierJoinWins() {
    assertThat(sut.longestSubarray(new int[] {1, 2, 9, 3, 4, 0, 5, 6, 7})).isEqualTo(6);
  }

  // ===========================================================================================
  // The official examples (Steps 18-19).
  // ===========================================================================================

  // Step 18: the second 1 becomes 3, giving [1, 2, 3, 3]. The final 2 stays out because it is below
  //          the 3 before the replaced element. Joining without that comparison answers 5
  @Test
  void leetCodeExample1() {
    assertThat(sut.longestSubarray(new int[] {1, 2, 3, 1, 2})).isEqualTo(4);
  }

  // Step 19: ties do not break a run. Reading "non-decreasing" as strictly increasing answers 3
  @Test
  void leetCodeExample2() {
    assertThat(sut.longestSubarray(new int[] {2, 2, 2, 2, 2})).isEqualTo(5);
  }

  // ===========================================================================================
  // Constraint bounds (Steps 20-26). With 10^5 elements in one run, rescanning from every start
  // takes about 5 * 10^9 comparisons, which a fast machine can finish in about a second. Step 21
  // therefore repeats the call 10 times: O(n^2) runs out of time and O(n) needs milliseconds.
  // ===========================================================================================

  // Step 20: both ends of the value range around one dip
  @Test
  void extremeValuesCanBeJoined() {
    assertThat(sut.longestSubarray(new int[] {MAX_VALUE, -MAX_VALUE, MAX_VALUE}))
        .isEqualTo(3);
  }

  // Step 21: the longest possible run, climbing from -10^9 with no replacement needed
  @Test
  @Timeout(value = 2, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void maxLengthIncreasingArrayIsKeptWhole() {
    int[] nums = new int[MAX_N];
    for (int call = 0; call < 10; call++) {
      Arrays.setAll(nums, i -> -MAX_VALUE + i * 20_000);
      assertThat(sut.longestSubarray(nums)).isEqualTo(MAX_N);
    }
  }

  // Step 22: the longest possible run made only of ties, at the maximum value
  @Test
  @Timeout(value = 2, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void maxLengthConstantArrayIsKeptWhole() {
    int[] nums = new int[MAX_N];
    Arrays.fill(nums, MAX_VALUE);
    assertThat(sut.longestSubarray(nums)).isEqualTo(MAX_N);
  }

  // Step 23: one dip in the middle of a ramp. Both halves and the replaced element count.
  //          Leaving the replaced element out answers 99999
  @Test
  @Timeout(value = 2, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void maxLengthRampWithOneDipIsKeptWhole() {
    int[] nums = new int[MAX_N];
    Arrays.setAll(nums, i -> i);
    nums[MAX_N / 2] = -MAX_VALUE;
    assertThat(sut.longestSubarray(nums)).isEqualTo(MAX_N);
  }

  // Step 24: two equal ramps of 50000, each climbing from 0. The second starts far below the end of
  //          the first, so they never join. A window that allows one drop answers 100000
  @Test
  @Timeout(value = 2, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void maxLengthTwoRampsOnlyExtendByOne() {
    int[] nums = new int[MAX_N];
    Arrays.setAll(nums, i -> i % 50_000);
    assertThat(sut.longestSubarray(nums)).isEqualTo(50_001);
  }

  // Step 25: a drop at every position, from 10^9 downward
  @Test
  @Timeout(value = 2, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void maxLengthDecreasingArrayReachesTwo() {
    int[] nums = new int[MAX_N];
    Arrays.setAll(nums, i -> MAX_VALUE - i * 20_000);
    assertThat(sut.longestSubarray(nums)).isEqualTo(2);
  }

  // Step 26: alternating extremes. Raising one low value gives [low, high, high, high]. The next
  //          low value ends it
  @Test
  @Timeout(value = 2, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void maxLengthAlternatingExtremesReachesFour() {
    int[] nums = new int[MAX_N];
    Arrays.setAll(nums, i -> i % 2 == 0 ? MAX_VALUE : -MAX_VALUE);
    assertThat(sut.longestSubarray(nums)).isEqualTo(4);
  }

  // ===========================================================================================
  // Hygiene (Step 27).
  // ===========================================================================================

  // Step 27: one instance answers inputs of different sizes, largest in the middle. A best
  //          length or a run table kept in a field leaks the 9-element answer into later calls
  @Test
  void oneInstanceAnswersManyInputs() {
    assertThat(sut.longestSubarray(new int[] {1, 2, 3, 1, 2})).isEqualTo(4);
    assertThat(sut.longestSubarray(new int[] {1, 2, 9, 3, 4, 0, 5, 6, 7})).isEqualTo(6);
    assertThat(sut.longestSubarray(new int[] {3, 2, 1})).isEqualTo(2);
    assertThat(sut.longestSubarray(new int[] {7})).isEqualTo(1);
  }
}
