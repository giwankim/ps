package leetcode.p2201_2300;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

class TotalAppealOfAStringTest {
  private static final String ALPHABET = "abcdefghijklmnopqrstuvwxyz";

  TotalAppealOfAString sut = new TotalAppealOfAString();

  // Step 1: smallest valid input (1 <= s.length). The only substring is the string itself, with one
  //         distinct character. A last-seen table that starts at index 0 instead of "never seen"
  //         answers 0
  @Test
  void singleCharacterHasAppealOne() {
    assertThat(sut.appealSum("a")).isEqualTo(1);
  }

  // Step 2: the first input with a substring longer than 1. "a" and "b" are worth 1 each and "ab"
  //         is worth 2. Returning only the appeal of the whole string answers 2
  @Test
  void twoDistinctCharactersSumOverEverySubstring() {
    assertThat(sut.appealSum("ab")).isEqualTo(4);
  }

  // Step 3: a repeated character. "a", "a", "aa" are worth 1 + 1 + 1. Summing substring lengths
  //         answers 4, and collecting the substrings into a set first answers 2, because equal
  //         substrings at different positions each count
  @Test
  void twoEqualCharactersCountEachOccurrenceOfTheSameSubstring() {
    assertThat(sut.appealSum("aa")).isEqualTo(3);
  }

  // Step 4: with no repeats the appeal is the length, so 3 * 1 + 2 * 2 + 1 * 3 = 10. A substring is
  //         contiguous: also counting the subsequence "ac" answers 12
  @Test
  void threeDistinctCharactersSkipTheNonContiguousPair() {
    assertThat(sut.appealSum("abc")).isEqualTo(10);
  }

  // Step 5: one letter only, so all 6 substrings are worth 1. The third 'a' has to be measured from
  //         the most recent 'a'. Measuring from the first one passes Step 3 but answers 7 here
  @Test
  void threeEqualCharactersMeasureFromTheLatestOccurrence() {
    assertThat(sut.appealSum("aaa")).isEqualTo(6);
  }

  // ===========================================================================================
  // Where the repeats sit (Steps 6-10).
  // ===========================================================================================

  // Step 6: the repeat at the front and its mirror at the back. Both are worth 8. Counting only
  //         characters that occur exactly once in a substring, which is problem 828, answers 6
  @Test
  void adjacentPairIsWorthTheSameAtEitherEnd() {
    assertThat(sut.appealSum("aab")).isEqualTo(8);
    assertThat(sut.appealSum("abb")).isEqualTo(8);
  }

  // Step 7: the repeat is no longer adjacent. Only "aba" itself sees both copies of 'a', and it is
  //         worth 2. Comparing each character with just its left neighbor answers 10
  @Test
  void repeatAcrossAnotherCharacterIsStillARepeat() {
    assertThat(sut.appealSum("aba")).isEqualTo(9);
  }

  // Step 8: an adjacent repeat nested inside a distant one. Counting runs of equal characters
  //         instead of distinct characters answers 16
  @Test
  void nestedRepeatsCountDistinctCharactersNotRuns() {
    assertThat(sut.appealSum("abba")).isEqualTo(15);
  }

  // Step 9: two letters whose repeats interleave, so each needs its own last position. Collecting
  //         equal substrings into a set answers 12, and comparing neighbors only answers 20
  @Test
  void interleavedRepeatsTrackEachLetterSeparately() {
    assertThat(sut.appealSum("abab")).isEqualTo(16);
  }

  // Step 10: the first and last letters of the alphabet, with 'z' repeating. The answer matches
  //          Step 7 because only the pattern matters. A table with 25 slots throws here
  @Test
  void lettersAtBothEndsOfTheAlphabet() {
    assertThat(sut.appealSum("zaz")).isEqualTo(9);
  }

  // Step 11: runs, distant repeats and nested repeats in one word. Measuring from the first
  //          occurrence answers 187, and comparing neighbors only answers 214
  @Test
  void mixedRepeatsInOneWord() {
    assertThat(sut.appealSum("mississippi")).isEqualTo(148);
  }

  // ===========================================================================================
  // The alphabet as a ceiling (Steps 12-13).
  // ===========================================================================================

  // Step 12: every letter once, the longest string without a repeat. Appeal still equals length
  //          everywhere, so the total is 26 * 27 * 28 / 6
  @Test
  void wholeAlphabetHasNoRepeats() {
    assertThat(sut.appealSum(ALPHABET)).isEqualTo(3276);
  }

  // Step 13: a 27th character has to repeat a letter, so the full string is worth 26 and not 27.
  //          That one substring is the whole difference from the no-repeat formula, which answers
  //          3654
  @Test
  void appealNeverExceedsTheAlphabetSize() {
    assertThat(sut.appealSum(ALPHABET + "a")).isEqualTo(3653);
  }

  // ===========================================================================================
  // Official examples (Steps 14-15).
  // ===========================================================================================

  // Step 14: by length the substrings add up to 5 + 7 + 7 + 6 + 3. The explanation lists "b" twice,
  //          which rules out counting each distinct substring once (26). It also gives "abbca" an
  //          appeal of 3, which rules out comparing neighbors only (29)
  @Test
  void leetCodeExample1() {
    assertThat(sut.appealSum("abbca")).isEqualTo(28);
  }

  // Step 15: no repeats, so by length 4 + 6 + 6 + 4. Passing this example says nothing about
  //          repeats: the wrong answers in Steps 6-9 all come from code that answers 20 here
  @Test
  void leetCodeExample2() {
    assertThat(sut.appealSum("code")).isEqualTo(20);
  }

  // ===========================================================================================
  // Constraint bounds, s.length = 10^5 (Steps 16-18). Walking every substring takes about 5 * 10^9
  // steps, measured at 4 to 5 seconds, so the limit is 1 second instead of the usual 5. A linear
  // pass, even one that sums 26 counters per index, finishes in milliseconds.
  // ===========================================================================================

  // Step 16: all n(n+1)/2 substrings are worth 1. That is already past the int range, and an int
  //          total wraps around to 705082704
  @Test
  @Timeout(value = 1, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void maxLengthOfOneLetterOverflowsAnIntTotal() {
    assertThat(sut.appealSum("a".repeat(100_000))).isEqualTo(5_000_050_000L);
  }

  // Step 17: a lone 'z' in the middle belongs to 50001 * 50000 substrings, so that one product
  //          overflows int as well. A long total that adds up int products passes Step 16 but
  //          answers 3205132703 here
  @Test
  @Timeout(value = 1, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void maxLengthWithOneRareLetterOverflowsAnIntProduct() {
    String s = "a".repeat(50_000) + "z" + "a".repeat(49_999);
    assertThat(sut.appealSum(s)).isEqualTo(7_500_099_999L);
  }

  // Step 18: the alphabet repeated up to the maximum length, which keeps nearly every substring at
  //          the ceiling of 26 and makes this the largest of the three totals
  @Test
  @Timeout(value = 1, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void maxLengthCyclingThroughTheAlphabet() {
    String s = ALPHABET.repeat(3_847).substring(0, 100_000);
    assertThat(sut.appealSum(s)).isEqualTo(129_968_802_600L);
  }

  // ===========================================================================================
  // Hygiene (Step 19).
  // ===========================================================================================

  // Step 19: one instance answers several inputs, the largest in the middle. Last positions or a
  //          running total kept in a field and not reset leak from one call into the next
  @Test
  void oneInstanceAnswersSeveralInputs() {
    assertThat(sut.appealSum("code")).isEqualTo(20);
    assertThat(sut.appealSum(ALPHABET)).isEqualTo(3276);
    assertThat(sut.appealSum("aa")).isEqualTo(3);
    assertThat(sut.appealSum("abbca")).isEqualTo(28);
  }
}
