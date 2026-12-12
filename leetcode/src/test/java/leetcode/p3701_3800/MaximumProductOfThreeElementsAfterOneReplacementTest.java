package leetcode.p3701_3800;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

class MaximumProductOfThreeElementsAfterOneReplacementTest {
  MaximumProductOfThreeElementsAfterOneReplacement sut =
      new MaximumProductOfThreeElementsAfterOneReplacement();

  // ===========================================================================================
  // One replacement and three distinct indices (Steps 1-5).
  // ===========================================================================================

  // Step 1: at the minimum length every index participates. Even after replacing a zero,
  //         two zeros remain. Seeding the retained factors with 1 invents a positive product.
  @Test
  void allZerosStayAtZero() {
    assertThat(sut.maxProduct(new int[] {0, 0, 0})).isZero();
  }

  // Step 2: replacing 2 with the inclusive upper bound beats the original product of 24.
  //         Limiting the replacement to values already in the array misses that improvement.
  @Test
  void replacementCanExceedEveryInputValue() {
    assertThat(sut.maxProduct(new int[] {2, 3, 4})).isEqualTo(1_200_000L);
  }

  // Step 3: the lone 9 can contribute only once. Reusing its index gives 8,100,000.
  @Test
  void largestElementCannotOccupyTwoSlots() {
    assertThat(sut.maxProduct(new int[] {9, 1, 2})).isEqualTo(1_800_000L);
  }

  // Step 4: both copies of 6 can stay because their indices differ. Deduplicating values
  //         leaves 6 and 1 as the only pair and yields just 600,000.
  @Test
  void equalValuesAtDifferentIndicesCanBothContribute() {
    assertThat(sut.maxProduct(new int[] {6, 1, 6})).isEqualTo(3_600_000L);
  }

  // Step 5: 7 and -7 also occupy separate indices. Collapsing equal magnitudes forces the
  //         product to include 1 and caps it at 700,000.
  @Test
  void oppositeSignsWithEqualMagnitudeCanBothContribute() {
    assertThat(sut.maxProduct(new int[] {7, -7, 1})).isEqualTo(4_900_000L);
  }

  // ===========================================================================================
  // Choosing which elements to keep (Steps 6-9).
  // ===========================================================================================

  // Step 6: keeping -9 and 8 with a negative replacement beats both same-sign pairs.
  //         Restricting the replacement to positive values tops out at 8 * 7 * 100,000.
  @Test
  void mixedPairCanBeatBothSameSignPairs() {
    assertThat(sut.maxProduct(new int[] {-9, 8, 7, -2})).isEqualTo(7_200_000L);
  }

  // Step 7: keeping the two greatest signed values gives 7 * 6. The negatives give 9 * 8
  //         before the same positive replacement is applied.
  @Test
  void negativePairCanWinEvenWithTwoPositivesAvailable() {
    assertThat(sut.maxProduct(new int[] {-9, -8, 7, 6})).isEqualTo(7_200_000L);
  }

  // Step 8: reversing the signs in Step 7 makes the positive pair win. Always keeping
  //         the two most negative values now yields only 4,200,000.
  @Test
  void positivePairCanWinEvenWithTwoNegativesAvailable() {
    assertThat(sut.maxProduct(new int[] {9, 8, -7, -6})).isEqualTo(7_200_000L);
  }

  // Step 9: every contiguous triple still contains a zero after one change. Picking both
  //         ends and a replaced zero skips the other zeros entirely.
  @Test
  void chosenIndicesCanSpanTheArray() {
    assertThat(sut.maxProduct(new int[] {-8, 0, 0, 0, 3})).isEqualTo(2_400_000L);
  }

  // ===========================================================================================
  // Official examples (Steps 10-12).
  // ===========================================================================================

  // Step 10: replacing 0 with -100,000 turns the negative pair product positive.
  //          A solver that tries only +100,000 can do no better than zero.
  @Test
  void leetCodeExample1() {
    assertThat(sut.maxProduct(new int[] {-5, 7, 0})).isEqualTo(3_500_000L);
  }

  // Step 11: either -2 or -1 can be replaced. Keeping the two negatives closest to zero
  //          yields 200,000, while keeping -4 and -3 yields 1,200,000.
  @Test
  void leetCodeExample2() {
    assertThat(sut.maxProduct(new int[] {-4, -2, -1, -3})).isEqualTo(1_200_000L);
  }

  // Step 12: even with 10 available, changing both zeros would take two replacements.
  //          One zero must still contribute to the product.
  @Test
  void leetCodeExample3() {
    assertThat(sut.maxProduct(new int[] {0, 10, 0})).isZero();
  }

  // ===========================================================================================
  // Constraint bounds (Steps 13-16). Products reach 10^15. At n = 100,000 a quadratic search
  // examines nearly 5 billion pairs. A linear scan or O(n log n) sort fits the time budget.
  // ===========================================================================================

  // Step 13: every pair fits in int, but 30,000 * 100,000 wraps to -1,294,967,296
  //          if the conversion to long happens only on return.
  @Test
  @Timeout(value = 1, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void finalProductCanOverflowEvenWhenEveryPairFitsInInt() {
    assertThat(sut.maxProduct(new int[] {150, 1, 200})).isEqualTo(3_000_000_000L);
  }

  // Step 14: the two endpoints already multiply to -10^10. The first multiplication
  //          overflows if only the third factor is a long.
  @Test
  @Timeout(value = 1, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void productOfInputExtremesAlreadyNeedsLong() {
    assertThat(sut.maxProduct(new int[] {100_000, -100_000, 0})).isEqualTo(1_000_000_000_000_000L);
  }

  // Step 15: the allowed range includes the current value. Forcing a different value
  //          caps the replacement at 99,999 even though 100,000 is legal.
  @Test
  @Timeout(value = 1, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void replacementMayKeepTheCurrentValue() {
    assertThat(sut.maxProduct(new int[] {100_000, 100_000, 100_000}))
        .isEqualTo(1_000_000_000_000_000L);
  }

  // Step 16: the last entry overtakes the first by magnitude. Dropping the previous
  //          leader at that point loses the 77,777 needed alongside 99,999.
  @Test
  @Timeout(value = 1, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void largestMagnitudeArrivesLastAtMaximumLength() {
    int[] nums = new int[100_000];
    Arrays.setAll(nums, i -> i % 7 - 3);
    nums[0] = 77_777;
    nums[nums.length - 1] = -99_999;

    assertThat(sut.maxProduct(nums)).isEqualTo(777_762_222_300_000L);
  }

  // ===========================================================================================
  // Hygiene (Step 17).
  // ===========================================================================================

  // Step 17: the call after the largest input must return zero. Retaining either 30 or
  //          -20 on the instance would pair it with the lone 4 and give a positive result.
  @Test
  void oneInstanceAnswersManyInputs() {
    assertThat(sut.maxProduct(new int[] {2, -3, 1})).isEqualTo(600_000L);
    assertThat(sut.maxProduct(new int[] {0, -20, 4, 30, -1, 0})).isEqualTo(60_000_000L);
    assertThat(sut.maxProduct(new int[] {0, 0, 4, 0})).isZero();
    assertThat(sut.maxProduct(new int[] {-1, 1, 1})).isEqualTo(100_000L);
  }
}
