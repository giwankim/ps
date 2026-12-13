package leetcode.p1801_1900;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

class ReplaceAllDigitsWithCharactersTest {
  ReplaceAllDigitsWithCharacters sut = new ReplaceAllDigitsWithCharacters();

  // ===========================================================================================
  // The shift operation on a single letter and digit (Steps 1-7).
  // ===========================================================================================

  // Step 1: the floor is 1 <= s.length, so a lone letter with no digit at all is legal. There is
  //         no odd index, nothing is replaced. A loop that walks letter and digit pairs and
  //         reads the character after every letter runs off the end here
  @Test
  void singleLetterHasNoDigitToReplace() {
    assertThat(sut.replaceDigits("a")).isEqualTo("a");
  }

  // Step 2: the smallest input with a digit. The digit at index 1 becomes the letter 1 after 'a'.
  //         The digit counts by its numeric value, 1, and not by its character code, 49, which
  //         would land far outside the alphabet
  @Test
  void digit1BecomesTheNextLetter() {
    assertThat(sut.replaceDigits("a1")).isEqualTo("ab");
  }

  // Step 3: the statement's shift of 'a' by 5 is 'f'. The distance is the digit itself, so a
  //         solution that always advances by one answers "ab"
  @Test
  void digit5AdvancesFiveLetters() {
    assertThat(sut.replaceDigits("a5")).isEqualTo("af");
  }

  // Step 4: the statement's shift of 'x' by 0 is 'x'. A zero is still a digit and still gets
  //         replaced, by a copy of its letter. A solution that skips zero shifts leaves "x0"
  @Test
  void digit0IsReplacedByACopyOfItsLetter() {
    assertThat(sut.replaceDigits("x0")).isEqualTo("xx");
  }

  // Step 5: 9 is the largest digit, the far end of the shift range
  @Test
  void digit9AdvancesNineLetters() {
    assertThat(sut.replaceDigits("a9")).isEqualTo("aj");
  }

  // Step 6: the guarantee is that a shift never exceeds 'z', so landing exactly on 'z' is
  //         allowed. 'q' is the last letter that can still take a 9
  @Test
  void shiftMayLandExactlyOnZ() {
    assertThat(sut.replaceDigits("q9")).isEqualTo("qz");
  }

  // Step 7: 'z' itself is a legal letter, but only with a 0 behind it
  @Test
  void zFollowedByDigit0StaysZ() {
    assertThat(sut.replaceDigits("z0")).isEqualTo("zz");
  }

  // ===========================================================================================
  // Which letter a digit shifts, and what stays untouched (Steps 8-12).
  // ===========================================================================================

  // Step 8: the digit shifts the letter before it, s[i-1], never the one after it. A solution
  //         that shifts the following letter answers "aec"
  @Test
  void digitShiftsThePrecedingLetterNotTheFollowingOne() {
    assertThat(sut.replaceDigits("a2c")).isEqualTo("acc");
  }

  // Step 9: an odd length ends on a letter with no digit behind it, and that letter is kept as is.
  //         Only the odd indices change: s[1] -> 'b', s[3] -> 'd'
  @Test
  void trailingLetterOfAnOddLengthIsKept() {
    assertThat(sut.replaceDigits("a1b2c")).isEqualTo("abbdc");
  }

  // Step 10: every shift starts over from its own letter. A solution that accumulates the digits
  //          into a running offset answers "abacad"
  @Test
  void shiftsDoNotAccumulateAcrossPairs() {
    assertThat(sut.replaceDigits("a1a1a1")).isEqualTo("ababab");
  }

  // Step 11: the letters at even indices are read but never written, and zeros all the way
  //          through still replace every digit
  @Test
  void allZeroDigitsDoubleEveryLetter() {
    assertThat(sut.replaceDigits("z0z0z0")).isEqualTo("zzzzzz");
  }

  // Step 12: different digits side by side, each applied to its own letter only.
  //          s[1] -> 'a' + 0 = 'a', s[3] -> 'b' + 9 = 'k', s[5] -> 'c' + 5 = 'h'.
  //          The running offset solution of Step 10 answers "aabkcq"
  @Test
  void mixedDigitsEachShiftTheirOwnLetter() {
    assertThat(sut.replaceDigits("a0b9c5")).isEqualTo("aabkch");
  }

  // ===========================================================================================
  // The official examples (Steps 13-14).
  // ===========================================================================================

  // Step 13: LeetCode Example 1. Even length, every digit is 1, and each result happens to equal
  //          the next letter of the input, so the output reads as a plain alphabet run
  @Test
  void leetCodeExample1() {
    assertThat(sut.replaceDigits("a1c1e1")).isEqualTo("abcdef");
  }

  // Step 14: LeetCode Example 2. Odd length with growing digits, where a result no longer matches
  //          the next input letter: s[3] -> 'b' + 2 = 'd' while s[4] is 'c'. The trailing 'e'
  //          has no digit and survives
  @Test
  void leetCodeExample2() {
    assertThat(sut.replaceDigits("a1b2c3d4e")).isEqualTo("abbdcfdhe");
  }

  // ===========================================================================================
  // Constraint bounds (Steps 15-18). With s.length <= 100 there is no complexity class to
  // separate, any linear or quadratic pass finishes instantly. These steps pin the value
  // extremes instead, and the timeout only guards against a loop that never advances.
  // ===========================================================================================

  // Step 15: the maximum length, 100, as 50 pairs that all take the largest digit
  @Test
  @Timeout(value = 5, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void maxLengthOfDigit9Pairs() {
    assertThat(sut.replaceDigits("a9".repeat(50))).isEqualTo("aj".repeat(50)).hasSize(100);
  }

  // Step 16: the maximum length again with every pair using a different digit, so a slip in any
  //          one position of the block shows up ten times over
  @Test
  @Timeout(value = 5, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void maxLengthOfVaryingPairs() {
    assertThat(sut.replaceDigits("a1b2c3d4e5".repeat(10)))
        .isEqualTo("abbdcfdhej".repeat(10))
        .hasSize(100);
  }

  // Step 17: the largest odd length, 99. The same block with the final digit cut off, so the
  //          last 'e' is a trailing letter as in Step 9
  @Test
  @Timeout(value = 5, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void maxOddLengthKeepsItsTrailingLetter() {
    assertThat(sut.replaceDigits("a1b2c3d4e5".repeat(9) + "a1b2c3d4e"))
        .isEqualTo("abbdcfdhej".repeat(9) + "abbdcfdhe")
        .hasSize(99);
  }

  // Step 18: all 26 letters, each with the largest digit the guarantee allows it. 'a' through 'q'
  //          take 9, then the digit shrinks by one per letter until 'z' takes 0, so the last ten
  //          shifts all land on 'z'. A solution that wraps around the alphabet or clamps the
  //          result early breaks somewhere along this run
  @Test
  @Timeout(value = 5, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void everyLetterAtItsLargestLegalShift() {
    assertThat(sut.replaceDigits("a9b9c9d9e9f9g9h9i9j9k9l9m9n9o9p9q9r8s7t6u5v4w3x2y1z0"))
        .isEqualTo("ajbkcldmenfogphqirjsktlumvnwoxpyqzrzsztzuzvzwzxzyzzz");
  }

  // ===========================================================================================
  // Hygiene (Step 19).
  // ===========================================================================================

  // Step 19: one instance answers several inputs of different lengths, longest in the middle. A
  //          buffer or offset kept on the instance and not reset per call leaks the long answer
  //          into the short ones that follow
  @Test
  void oneInstanceAnswersManyInputs() {
    assertThat(sut.replaceDigits("a1")).isEqualTo("ab");
    assertThat(sut.replaceDigits("a1b2c3d4e5".repeat(10))).isEqualTo("abbdcfdhej".repeat(10));
    assertThat(sut.replaceDigits("x")).isEqualTo("x");
    assertThat(sut.replaceDigits("a1b2c3d4e")).isEqualTo("abbdcfdhe");
    assertThat(sut.replaceDigits("y1")).isEqualTo("yz");
  }
}
