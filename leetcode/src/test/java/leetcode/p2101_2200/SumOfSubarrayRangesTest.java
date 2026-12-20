package leetcode.p2101_2200;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

class SumOfSubarrayRangesTest {
  static final int MAX_N = 1_000;
  static final int MAX_VALUE = 1_000_000_000;

  SumOfSubarrayRanges sut = new SumOfSubarrayRanges();

  // Step 1: smallest valid input (1 <= nums.length). The only subarray is the element itself, whose
  //         largest and smallest element coincide, so its range is 0 whatever the value is
  @Test
  void singleElementHasRangeZero() {
    assertThat(sut.subArrayRanges(new int[] {7})).isZero();
  }

  // Step 2: the shortest input with a nonzero answer. The two single-element subarrays add 0 and
  //         the pair adds 2 - 1
  @Test
  void twoRisingElementsSumToTheirDifference() {
    assertThat(sut.subArrayRanges(new int[] {1, 2})).isEqualTo(1);
  }

  // Step 3: the mirror of Step 2. A range is largest minus smallest, never last minus first, so
  //         order cannot make it negative. A solution that subtracts endpoints answers -1
  @Test
  void twoFallingElementsSumToTheSameDifference() {
    assertThat(sut.subArrayRanges(new int[] {2, 1})).isEqualTo(1);
  }

  // Step 4: every subarray of a constant array has range 0, at an arbitrary level and at zero.
  //         A sum of maximums and a sum of minimums that count ties differently from each other
  //         no longer cancel here
  @Test
  void equalElementsSumToZero() {
    assertThat(sut.subArrayRanges(new int[] {5, 5, 5, 5})).isZero();
    assertThat(sut.subArrayRanges(new int[] {0, 0})).isZero();
  }

  // Step 5: values may be negative (-10^9 <= nums[i]). Across zero the range is 4 - (-3) = 7, and a
  //         solution that compares magnitudes answers 1. With both values negative the range is
  //         -2 - (-5) = 3, where the same solution answers -3
  @Test
  void negativeValuesWidenTheRangeAcrossZero() {
    assertThat(sut.subArrayRanges(new int[] {-3, 4})).isEqualTo(7);
    assertThat(sut.subArrayRanges(new int[] {-5, -2})).isEqualTo(3);
  }

  // ===========================================================================================
  // Which subarrays count, and what each contributes (Steps 6-9).
  // ===========================================================================================

  // Step 6: a peak in the middle. The subarrays of length two or more are [1,3] -> 2, [3,2] -> 1
  //         and [1,3,2] -> 2, total 5. The extreme of a subarray need not sit at either end, so
  //         summing |nums[j] - nums[i]| over the endpoints answers 4. Subarrays are contiguous, so
  //         the pair 1 and 2 is not one of them, and counting subsequences answers 6. Summing only
  //         adjacent differences answers 3, and the range of the whole array alone answers 2
  @Test
  void peakInTheMiddleCountsEveryContiguousSubarray() {
    assertThat(sut.subArrayRanges(new int[] {1, 3, 2})).isEqualTo(5);
  }

  // Step 7: the mirror of Step 6 with the smallest element in the middle. [3,1] -> 2, [1,2] -> 1
  //         and [3,1,2] -> 2, total 5 again
  @Test
  void valleyInTheMiddleCountsEveryContiguousSubarray() {
    assertThat(sut.subArrayRanges(new int[] {3, 1, 2})).isEqualTo(5);
  }

  // Step 8: a sorted array, where the extremes of every subarray are its two ends, so the answer is
  //         the sum of nums[j] - nums[i] over all pairs: 4*1 + 3*2 + 2*3 + 1*4 = 20. Reversing the
  //         array reverses every subarray without changing its range
  @Test
  void sortedArraySumsEveryPairwiseDifferenceInEitherDirection() {
    assertThat(sut.subArrayRanges(new int[] {1, 2, 3, 4, 5})).isEqualTo(20);
    assertThat(sut.subArrayRanges(new int[] {5, 4, 3, 2, 1})).isEqualTo(20);
  }

  // Step 9: the tie-break every contribution-counting solution has to get right. The two 3s are
  //         both the maximum of [3,1,3], and that subarray must be counted once: [3,1] -> 2,
  //         [1,3] -> 2, [3,1,3] -> 2, total 6. Letting both 3s claim it (boundaries that pass over
  //         equal values on both sides) answers 9. Letting neither claim it (boundaries that stop
  //         at equal values on both sides) answers 3. One side must be strict and the other not
  @Test
  void equalMaximumsSeparatedBySmallerValueAreCountedOnce() {
    assertThat(sut.subArrayRanges(new int[] {3, 1, 3})).isEqualTo(6);
  }

  // Step 10: the same tie with adjacent duplicates and three equal maximums around one minimum.
  //          The five subarrays that contain the 1 and another element have range 1, the rest 0.
  //          Double-claiming answers 13, and claiming by nobody answers -1
  @Test
  void adjacentAndSeparatedDuplicatesAreCountedOnce() {
    assertThat(sut.subArrayRanges(new int[] {2, 2, 1, 2})).isEqualTo(5);
  }

  // ===========================================================================================
  // The official examples (Steps 11-13).
  // ===========================================================================================

  // Step 11: LeetCode Example 1. Its explanation lists all 6 subarrays, which rules out counting
  //          subsequences as well: that reading adds the pair 1 and 3 and answers 6
  @Test
  void leetCodeExample1() {
    assertThat(sut.subArrayRanges(new int[] {1, 2, 3})).isEqualTo(4);
  }

  // Step 12: LeetCode Example 2. The explanation shows [3,3] with range 0 and lists the two [3]
  //          subarrays separately, so equal values are distinct elements but add no range.
  //          Double-claiming the tied maximum answers 7, and claiming by nobody answers 1
  @Test
  void leetCodeExample2() {
    assertThat(sut.subArrayRanges(new int[] {1, 3, 3})).isEqualTo(4);
  }

  // Step 13: LeetCode Example 3. Negative values, a repeated maximum of 4 at both ends and
  //          interior extremes all at once. Comparing magnitudes answers 11, endpoint differences
  //          answer 40, double-claiming ties answers 67, and claiming by nobody answers 51
  @Test
  void leetCodeExample3() {
    assertThat(sut.subArrayRanges(new int[] {4, -2, -3, 4, 1})).isEqualTo(59);
  }

  // ===========================================================================================
  // Constraint bounds (Steps 14-19). nums.length <= 1000 means the 500,500 subarrays can simply be
  // enumerated: O(n^2) is a full-credit answer, and no timeout can tell it apart from the O(n)
  // monotonic stack of the follow-up. The timeouts only stop a runaway solution from hanging the
  // build. What these steps pin down is arithmetic width. One range is at most 2 * 10^9, which
  // still fits an int, but the sum reaches 999 * 10^12, which is why the method returns long.
  // ===========================================================================================

  // Step 14: both ends of the value range (-10^9 <= nums[i] <= 10^9) in one subarray. The range
  //          2,000,000,000 is the largest any subarray can have and sits just under the int
  //          ceiling of 2,147,483,647
  @Test
  void extremeValuesGiveTheWidestSingleRange() {
    assertThat(sut.subArrayRanges(new int[] {-MAX_VALUE, MAX_VALUE})).isEqualTo(2_000_000_000L);
  }

  // Step 15: the shortest input whose answer does not fit an int. Three subarrays of range
  //          2 * 10^9 sum to 6 * 10^9, and an int accumulator wraps to 1,705,032,704
  @Test
  void threeExtremeValuesAlreadyOverflowAnIntSum() {
    assertThat(sut.subArrayRanges(new int[] {-MAX_VALUE, MAX_VALUE, -MAX_VALUE}))
        .isEqualTo(6_000_000_000L);
  }

  // Step 16: the largest answer the constraints allow. 1000 elements alternating between the two
  //          extremes give every one of the 499,500 subarrays of length two or more the range
  //          2 * 10^9. An int accumulator answers -803,115,008. This is also the heaviest tie
  //          case: 500 equal maximums and 500 equal minimums, where double-claiming answers
  //          167,166,000,000,000,000
  @Test
  @Timeout(value = 5, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void maxLengthAlternatingExtremesGiveTheLargestAnswer() {
    int[] nums = new int[MAX_N];
    Arrays.setAll(nums, i -> i % 2 == 0 ? MAX_VALUE : -MAX_VALUE);

    assertThat(sut.subArrayRanges(nums)).isEqualTo(999_000_000_000_000L);
  }

  // Step 17: 1000 strictly increasing values spanning almost the whole value range, then the same
  //          values decreasing. Each element is the maximum of up to 1000 subarrays, so a
  //          contribution computed as an int product of value and counts overflows even when the
  //          total is a long. An int accumulator answers -752,958,648
  @Test
  @Timeout(value = 5, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void maxLengthRampsNeedLongContributions() {
    int[] rising = new int[MAX_N];
    Arrays.setAll(rising, i -> -MAX_VALUE + i * 2_002_002);
    int[] falling = new int[MAX_N];
    Arrays.setAll(falling, i -> MAX_VALUE - i * 2_002_002);

    assertThat(sut.subArrayRanges(rising)).isEqualTo(333_666_666_333_000L);
    assertThat(sut.subArrayRanges(falling)).isEqualTo(333_666_666_333_000L);
  }

  // Step 18: 1000 equal elements at each end of the value range. The sum of maximums and the sum
  //          of minimums are each 500,500 * 10^9 in magnitude and must cancel exactly
  @Test
  @Timeout(value = 5, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void maxLengthEqualExtremesStillSumToZero() {
    int[] highest = new int[MAX_N];
    Arrays.fill(highest, MAX_VALUE);
    int[] lowest = new int[MAX_N];
    Arrays.fill(lowest, -MAX_VALUE);

    assertThat(sut.subArrayRanges(highest)).isZero();
    assertThat(sut.subArrayRanges(lowest)).isZero();
  }

  // Step 19: 1000 small values cycling through -5..5 with period 11, so every value repeats about
  //          91 times with other values in between. The answer fits an int, which leaves tie
  //          handling as the only thing that can go wrong: double-claiming answers 151,989,759 and
  //          claiming by nobody answers 134,119
  @Test
  @Timeout(value = 5, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void maxLengthSawtoothWithManyDuplicatesCountsEachSubarrayOnce() {
    assertThat(sut.subArrayRanges(sawtooth())).isEqualTo(4_980_309);
  }

  // ===========================================================================================
  // Hygiene (Step 20).
  // ===========================================================================================

  // Step 20: one instance answers inputs of different sizes, out of order and with the largest in
  //          the middle. A stack or a boundary array kept on the instance and not reset per call
  //          leaks the 1000-element run into the 3-element one
  @Test
  @Timeout(value = 5, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void oneInstanceAnswersSeveralInputs() {
    assertThat(sut.subArrayRanges(new int[] {7})).isZero();
    assertThat(sut.subArrayRanges(new int[] {4, -2, -3, 4, 1})).isEqualTo(59);
    assertThat(sut.subArrayRanges(sawtooth())).isEqualTo(4_980_309);
    assertThat(sut.subArrayRanges(new int[] {1, 3, 3})).isEqualTo(4);
    assertThat(sut.subArrayRanges(new int[] {2, 1})).isEqualTo(1);
  }

  private static int[] sawtooth() {
    int[] nums = new int[MAX_N];
    Arrays.setAll(nums, i -> i * 37 % 11 - 5);
    return nums;
  }
}
