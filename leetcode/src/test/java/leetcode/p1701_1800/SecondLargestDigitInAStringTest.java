package leetcode.p1701_1800;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

class SecondLargestDigitInAStringTest {
  SecondLargestDigitInAString sut = new SecondLargestDigitInAString();

  // ===========================================================================================
  // Too few digits (Steps 1-2).
  // ===========================================================================================

  // Step 1: the smallest legal input, and it holds no digit at all. A solution that starts its
  //         runner-up at 0 instead of -1 answers 0, and one that indexes a sorted list of digits
  //         without checking its size throws
  @Test
  void singleLetterHasNoDigits() {
    assertThat(sut.secondHighest("a")).isEqualTo(-1);
  }

  // Step 2: one digit is a largest without a second largest. Falling back to the largest answers 7
  @Test
  void singleDigitHasNoSecondLargest() {
    assertThat(sut.secondHighest("7")).isEqualTo(-1);
  }

  // ===========================================================================================
  // Two digits, in both orders (Steps 3-5).
  // ===========================================================================================

  // Step 3: the largest comes first, so the 1 never beats it. A scan that fills the runner-up only
  //         when a new largest arrives skips the 1 and answers -1
  @Test
  void largestDigitFirst() {
    assertThat(sut.secondHighest("21")).isEqualTo(1);
  }

  // Step 4: the mirror of Step 3. The 2 dethrones the 1, which must become the runner-up. A scan
  //         that overwrites the largest without keeping the old one answers -1
  @Test
  void largestDigitLast() {
    assertThat(sut.secondHighest("12")).isEqualTo(1);
  }

  // Step 5: second largest is by value, not by rank among neighbors. Taking the largest digit minus
  //         one answers 8
  @Test
  void gapBetweenTheTwoDigits() {
    assertThat(sut.secondHighest("91")).isEqualTo(1);
  }

  // ===========================================================================================
  // Repeated digits count once (Steps 6-7).
  // ===========================================================================================

  // Step 6: two copies of one digit are still one distinct digit. Sorting without removing
  //         duplicates, or comparing with >= against the largest, answers 1
  @Test
  void sameDigitTwiceHasNoSecondLargest() {
    assertThat(sut.secondHighest("11")).isEqualTo(-1);
  }

  // Step 7: the largest comes back after the runner-up is already known. A scan that accepts
  //         anything above the runner-up, without excluding the largest itself, answers 9
  @Test
  void largestRepeatsAfterTheSecondLargest() {
    assertThat(sut.secondHighest("929")).isEqualTo(2);
  }

  // ===========================================================================================
  // Zero is a digit, not a placeholder (Steps 8-9).
  // ===========================================================================================

  // Step 8: 0 is a legitimate answer. A solution that reads a runner-up of 0 as "none found"
  //         answers -1
  @Test
  void zeroIsTheSecondLargest() {
    assertThat(sut.secondHighest("10")).isZero();
  }

  // Step 9: the mirror of Step 8. Here 0 is the largest and nothing is below it, so a runner-up
  //         that defaults to 0 is caught answering 0
  @Test
  void onlyZerosHaveNoSecondLargest() {
    assertThat(sut.secondHighest("000")).isEqualTo(-1);
  }

  // ===========================================================================================
  // Three or more distinct digits (Steps 10-12).
  // ===========================================================================================

  // Step 10: the largest is settled at once and the runner-up keeps climbing, 1 -> 3 -> 5.
  //          Returning the second distinct digit in order of appearance answers 1, and the second
  //          smallest digit is 3
  @Test
  void secondLargestKeepsImprovingBelowTheLargest() {
    assertThat(sut.secondHighest("9135")).isEqualTo(5);
  }

  // Step 11: the 7 demotes the 5, and the trailing 4 must not replace it. Forgetting the demotion
  //          answers 4
  @Test
  void demotedLargestOutranksALaterSmallerDigit() {
    assertThat(sut.secondHighest("3574")).isEqualTo(5);
  }

  // Step 12: every digit, ascending, so each character dethrones the previous one. The second
  //          smallest is 1 and the second largest is 8
  @Test
  void allTenDigitsAscending() {
    assertThat(sut.secondHighest("0123456789")).isEqualTo(8);
  }

  // ===========================================================================================
  // Letters are noise (Steps 13-15).
  // ===========================================================================================

  // Step 13: letters have no digit value. Character.getNumericValue maps a, b, z to 10, 11, 35, so
  //          using it without a digit check answers 11, and subtracting the character 0 answers 50
  @Test
  void lettersOnly() {
    assertThat(sut.secondHighest("abz")).isEqualTo(-1);
  }

  // Step 14: letters in front of, between and behind the digits. Without the digit check the two
  //          largest values both belong to letters, and getNumericValue answers 34 for the y
  @Test
  void lettersSurroundTheDigits() {
    assertThat(sut.secondHighest("x5y3z")).isEqualTo(3);
  }

  // Step 15: adjacent digits are separate digits, not one number. Splitting on letters gives the
  //          numbers 19 and 25 and answers 19, while the digits are 1, 9, 2, 5
  @Test
  void adjacentDigitsDoNotFormANumber() {
    assertThat(sut.secondHighest("19a25")).isEqualTo(5);
  }

  // ===========================================================================================
  // The official examples (Steps 16-17).
  // ===========================================================================================

  // Step 16: distinct digits [1, 2, 3] -> 2. Rules out reading the run 12321 as a single number,
  //          which leaves no second one and answers -1
  @Test
  void leetCodeExample1() {
    assertThat(sut.secondHighest("dfa12321afd")).isEqualTo(2);
  }

  // Step 17: distinct digits [1] -> none. Rules out counting the repeated 1 as its own runner-up
  @Test
  void leetCodeExample2() {
    assertThat(sut.secondHighest("abc1111")).isEqualTo(-1);
  }

  // ===========================================================================================
  // 500 characters (Steps 18-21). The bound is too small for a timeout to separate realistic
  // solutions, since even O(n^2) is only 250,000 steps. The timeouts just stop a runaway loop.
  // ===========================================================================================

  // Step 18: the longest input without a single digit
  @Test
  @Timeout(value = 2, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void n500LettersOnly() {
    assertThat(sut.secondHighest(letters(500))).isEqualTo(-1);
  }

  // Step 19: 499 copies of 9 and a final 8. Stopping before the last character answers -1, keeping
  //          duplicates answers 9, and parsing the run as an int or a long throws
  @Test
  @Timeout(value = 2, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void n500SecondLargestIsTheLastCharacter() {
    assertThat(sut.secondHighest("9".repeat(499) + "8")).isEqualTo(8);
  }

  // Step 20: the only two digits sit at the very ends, 0 first and 1 last. Skipping either end, or
  //          treating the 0 as missing, answers -1
  @Test
  @Timeout(value = 2, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void n500DigitsOnlyAtBothEnds() {
    assertThat(sut.secondHighest("0" + letters(498) + "1")).isZero();
  }

  // Step 21: all ten digits, 50 times over. Every 9 after the first meets a runner-up of 8 and must
  //          leave it alone. Keeping duplicates answers 9
  @Test
  @Timeout(value = 2, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void n500AllDigitsCycling() {
    assertThat(sut.secondHighest("0123456789".repeat(50))).isEqualTo(8);
  }

  // ===========================================================================================
  // Hygiene (Step 22).
  // ===========================================================================================

  // Step 22: one instance, several inputs, the longest in the middle. Digits remembered in a field
  //          leak from one call into the next, and the final single digit would find a runner-up
  @Test
  void oneInstanceAnswersSeveralInputs() {
    assertThat(sut.secondHighest("21")).isEqualTo(1);
    assertThat(sut.secondHighest("9".repeat(499) + "8")).isEqualTo(8);
    assertThat(sut.secondHighest("x5y3z")).isEqualTo(3);
    assertThat(sut.secondHighest("7")).isEqualTo(-1);
  }

  /** The lowercase alphabet, repeated and cut to {@code n} characters. */
  private static String letters(int n) {
    return "abcdefghijklmnopqrstuvwxyz".repeat(n / 26 + 1).substring(0, n);
  }
}
