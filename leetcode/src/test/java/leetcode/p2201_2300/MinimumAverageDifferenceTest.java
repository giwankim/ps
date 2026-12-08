package leetcode.p2201_2300;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

class MinimumAverageDifferenceTest {
  MinimumAverageDifference sut = new MinimumAverageDifference();

  // ===========================================================================================
  // The floor and the empty right side (Steps 1-3).
  // ===========================================================================================

  // Step 1: smallest valid input (1 <= nums.length). The only index is also the last one, so its
  //         right side has 0 elements and averages to 0 by definition. A solution that divides by
  //         n - i - 1 unguarded throws, one that loops i < n - 1 never picks an index, and one
  //         that returns the difference instead of the index answers 5
  @Test
  void singleElementReturnsItsOnlyIndex() {
    assertThat(sut.minimumAverageDifference(new int[] {5})).isZero();
  }

  // Step 2: two equal elements. Differences are [|1 - 1|, |1 - 0|] = [0, 1], so the balanced
  //         split at index 0 beats the whole array. A solution that always prefers the last
  //         index, or that returns the largest difference, answers 1
  @Test
  void balancedSplitBeatsTheWholeArray() {
    assertThat(sut.minimumAverageDifference(new int[] {1, 1})).isZero();
  }

  // Step 3: the mirror of Step 2. Differences are [|0 - 1|, |0 - 0|] = [1, 0], so the last index
  //         wins: it is a real candidate, compared against an empty-side average of 0. A solution
  //         that skips the last index, or that counts nums[i] on both sides, answers 0
  @Test
  void lastIndexWinsWhenTheWholeArrayAveragesToZero() {
    assertThat(sut.minimumAverageDifference(new int[] {0, 1})).isEqualTo(1);
  }

  // ===========================================================================================
  // Both averages round down, each on its own (Steps 4-6).
  // ===========================================================================================

  // Step 4: the left average rounds down. At index 1 the left average is 1 / 2 = 0, giving
  //         differences [1, 0]. A solution that rounds to nearest or rounds up sees 1 there,
  //         ties the two indices and answers 0
  @Test
  void leftAverageRoundsDown() {
    assertThat(sut.minimumAverageDifference(new int[] {1, 0})).isEqualTo(1);
  }

  // Step 5: the right average rounds down. At index 0 the right average is 1 / 2 = 0, giving
  //         differences [0, 1, 0]. A solution on real-valued averages sees [0.5, 1, 0.33] and
  //         answers 2
  @Test
  void rightAverageRoundsDown() {
    assertThat(sut.minimumAverageDifference(new int[] {0, 0, 1})).isZero();
  }

  // Step 6: each average is rounded before subtracting, which is not the same as rounding the
  //         difference. Differences are [|0 - 1|, |0 - 1|, |0 - 0|] = [1, 1, 0]. Real-valued
  //         averages give [1, 0.5, 0.67] and truncating those afterwards gives [1, 0, 0], and
  //         both answer 1
  @Test
  void averagesAreRoundedBeforeSubtracting() {
    assertThat(sut.minimumAverageDifference(new int[] {0, 1, 1})).isEqualTo(2);
  }

  // ===========================================================================================
  // Absolute value, ties and a nonzero minimum (Steps 7-12).
  // ===========================================================================================

  // Step 7: the difference is absolute. Differences are [|3 - 5|, |3 - 7|, |4 - 0|] = [2, 4, 4].
  //         A solution that minimizes the signed left minus right sees [-2, -4, 4] and answers 1
  @Test
  void differenceIsAbsoluteWhenTheRightSideIsLarger() {
    assertThat(sut.minimumAverageDifference(new int[] {3, 4, 7})).isZero();
  }

  // Step 8: the mirror of Step 7. Differences are [|7 - 3|, |5 - 3|, |4 - 0|] = [4, 2, 4].
  //         A solution that minimizes the signed right minus left sees [-4, -2, -4] and answers 0
  @Test
  void differenceIsAbsoluteWhenTheLeftSideIsLarger() {
    assertThat(sut.minimumAverageDifference(new int[] {7, 4, 3})).isEqualTo(1);
  }

  // Step 9: the smallest tie. Differences are [0, 0] and the smallest index is returned.
  //         A solution that updates its best on <= instead of < answers 1
  @Test
  void tieBetweenTwoIndicesReturnsTheSmaller() {
    assertThat(sut.minimumAverageDifference(new int[] {0, 0})).isZero();
  }

  // Step 10: a three-way tie that stops short of the end. Differences are [0, 0, 0, 2], so the
  //          last index is not part of the tie. A solution that keeps the last minimum answers 2
  @Test
  void tieAcrossAPrefixReturnsItsFirstIndex() {
    assertThat(sut.minimumAverageDifference(new int[] {2, 2, 2, 2})).isZero();
  }

  // Step 11: a tie between two indices that are neither first nor adjacent. Differences are
  //          [2, 2, 1, 5, 1], so the minimum 1 appears at index 2 and again at index 4.
  //          A solution that keeps the last minimum answers 4
  @Test
  void tieBetweenNonAdjacentIndicesReturnsTheEarlier() {
    assertThat(sut.minimumAverageDifference(new int[] {0, 0, 3, 0, 5})).isEqualTo(2);
  }

  // Step 12: the minimum need not be 0. Differences are [|1 - 55|, |5 - 100|, |37 - 0|], which
  //          is [54, 95, 37]. A solution that searches for a perfectly balanced split and falls
  //          back to index 0 answers 0
  @Test
  void minimumDifferenceMayBeNonzero() {
    assertThat(sut.minimumAverageDifference(new int[] {1, 10, 100})).isEqualTo(2);
  }

  // ===========================================================================================
  // The official examples (Steps 13-14).
  // ===========================================================================================

  // Step 13: LeetCode Example 1. Differences are [3, 2, 2, 0, 1, 4]. The 0 at index 3 comes from
  //          19 / 4 = 4 against 8 / 2 = 4, so it only exists under integer division: rounding to
  //          nearest answers 1, and returning the difference instead of the index answers 0
  @Test
  void leetCodeExample1() {
    assertThat(sut.minimumAverageDifference(new int[] {2, 5, 3, 9, 5, 3})).isEqualTo(3);
  }

  // Step 14: LeetCode Example 2. A single 0, where both averages are 0, the second one only by
  //          the rule that 0 elements average to 0
  @Test
  void leetCodeExample2() {
    assertThat(sut.minimumAverageDifference(new int[] {0})).isZero();
  }

  // ===========================================================================================
  // Constraint bounds (Steps 15-19): nums.length = 10^5 and 0 <= nums[i] <= 10^5.
  //
  // The total reaches 10^5 * 10^5 = 10^10, more than four times Integer.MAX_VALUE, so the running
  // sums must be long. Recomputing both sums per index is O(n^2), about 10^10 additions, and was
  // measured at roughly 6 seconds, while one prefix-sum pass is O(n) and finishes in
  // milliseconds. The 2 second timeouts separate the two.
  // ===========================================================================================

  // Step 15: every element at the maximum. Every split but the last has both averages at 10^5,
  //          so differences are 0 until the final 10^5 and the answer is index 0. With int sums
  //          the prefix wraps negative partway through and such a solution answers 49999
  @Test
  @Timeout(value = 2, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void maxLengthAllMaxValuesNeedsLongSums() {
    assertThat(sut.minimumAverageDifference(filled(100_000, 100_000))).isZero();
  }

  // Step 16: every element at the minimum. All 10^5 differences are 0, the longest possible
  //          tie. A solution that keeps the last minimum answers 99999
  @Test
  @Timeout(value = 2, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void maxLengthAllZerosReturnsIndexZero() {
    assertThat(sut.minimumAverageDifference(filled(100_000, 0))).isZero();
  }

  // Step 17: 60000 copies of 10^5 followed by 40000 copies of 99999. The left average stays at
  //          10^5 through index 59999 and then drops to 99999 for good, so the first 0 difference
  //          is at index 60000, deep in the array. Real-valued averages answer 0 and int sums
  //          answer 49999
  @Test
  @Timeout(value = 2, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void maxLengthAnswerDeepInsideTheArray() {
    int[] nums = filled(100_000, 100_000);
    Arrays.fill(nums, 60_000, 100_000, 99_999);
    assertThat(sut.minimumAverageDifference(nums)).isEqualTo(60_000);
  }

  // Step 18: 50000 copies of 10^5 followed by 50000 zeros. The minimum 50000 is reached only at
  //          the last two indices, 5 * 10^9 / 99999 = 50000 and 5 * 10^9 / 10^5 = 50000, and the
  //          earlier one wins. A solution that keeps the last minimum, or that works on
  //          real-valued averages, answers 99999, and int sums answer 46206
  @Test
  @Timeout(value = 2, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void maxLengthTieAtTheLastTwoIndicesReturnsTheEarlier() {
    int[] nums = filled(100_000, 0);
    Arrays.fill(nums, 0, 50_000, 100_000);
    assertThat(sut.minimumAverageDifference(nums)).isEqualTo(99_998);
  }

  // Step 19: a deterministic scramble over the whole value range, nums[i] = 7919 * i mod 100001.
  //          Nothing about it is regular, so no shortcut based on monotone averages survives.
  //          Int sums answer 50000 and rounding to nearest answers 744
  @Test
  @Timeout(value = 2, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void maxLengthScrambledValues() {
    int[] nums = new int[100_000];
    Arrays.setAll(nums, i -> i * 7919 % 100_001);
    assertThat(sut.minimumAverageDifference(nums)).isEqualTo(845);
  }

  // ===========================================================================================
  // Hygiene (Step 20).
  // ===========================================================================================

  // Step 20: one instance answers several inputs of different sizes, largest in the middle.
  //          A prefix array or running total kept on the instance and not reset per call leaks
  //          the 10^5-element input into the two small ones that follow
  @Test
  @Timeout(value = 2, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void oneInstanceAnswersManyInputs() {
    int[] large = filled(100_000, 100_000);
    Arrays.fill(large, 60_000, 100_000, 99_999);

    assertThat(sut.minimumAverageDifference(new int[] {1, 1})).isZero();
    assertThat(sut.minimumAverageDifference(large)).isEqualTo(60_000);
    assertThat(sut.minimumAverageDifference(new int[] {0, 1})).isEqualTo(1);
    assertThat(sut.minimumAverageDifference(new int[] {2, 5, 3, 9, 5, 3})).isEqualTo(3);
  }

  private static int[] filled(int n, int value) {
    int[] nums = new int[n];
    Arrays.fill(nums, value);
    return nums;
  }
}
