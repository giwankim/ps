package leetcode.p3501_3600;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class MinimumDeletionsForAtMostKDistinctCharactersTest {
  MinimumDeletionsForAtMostKDistinctCharacters sut =
      new MinimumDeletionsForAtMostKDistinctCharacters();

  // ===========================================================================================
  // The floor and the basic rule (Steps 1-6).
  // ===========================================================================================

  // Step 1: the smallest input the constraints allow. One letter already fits k = 1
  @Test
  void singleCharacterNeedsNoDeletion() {
    assertThat(sut.minDeletion("a", 1)).isZero();
  }

  // Step 2: k limits distinct letters, not length. Trimming the string down to k characters
  //         answers 3
  @Test
  void repeatedLetterCountsAsOneDistinctCharacter() {
    assertThat(sut.minDeletion("aaaa", 1)).isZero();
  }

  // Step 3: the first real deletion. Two letters, room for one, and either may go. Deleting the
  //         whole string also gets under the limit, but costs 2
  @Test
  void oneLetterOverTheLimitIsDeleted() {
    assertThat(sut.minDeletion("ab", 1)).isEqualTo(1);
  }

  // Step 4: the frequencies now differ, so the choice matters: drop the single b, keep both a's.
  //         Dropping the most frequent letter, or keeping the alphabetically last, answers 2
  @Test
  void rarerLetterIsDeletedWhenItComesLast() {
    assertThat(sut.minDeletion("aab", 1)).isEqualTo(1);
  }

  // Step 5: the mirror of Step 4. The rare letter comes first, so keeping the first k letters seen,
  //         or the first k in the alphabet, answers 2
  @Test
  void rarerLetterIsDeletedWhenItComesFirst() {
    assertThat(sut.minDeletion("abb", 1)).isEqualTo(1);
  }

  // Step 6: k may exceed the number of distinct letters. Here distinct - k = -13, which must mean
  //         "nothing to delete" and not a negative count or an out-of-bounds index
  @Test
  void limitAboveTheDistinctCountNeedsNoDeletion() {
    assertThat(sut.minDeletion("abc", 16)).isZero();
  }

  // ===========================================================================================
  // Several letters to drop, scattered letters, and ties (Steps 7-12).
  // ===========================================================================================

  // Step 7: a = 1, b = 2, c = 3, so both a and b must go, 1 + 2 = 3. Deleting only the rarest
  //         letter answers 1, and returning the number of surplus letters answers 2
  @Test
  void everyOccurrenceOfEverySurplusLetterIsCounted() {
    assertThat(sut.minDeletion("abbccc", 1)).isEqualTo(3);
  }

  // Step 8: the deletions need not be contiguous. Dropping b and c joins the a's into "aaa".
  //         Keeping the longest substring with at most k distinct letters answers 4
  @Test
  void survivingLettersMayBeScattered() {
    assertThat(sut.minDeletion("abaca", 1)).isEqualTo(2);
  }

  // Step 9: a = 2, b = 3, c = 4, d = 1. The two rarest letters sit at opposite ends, so the
  //         survivors b and c are neither a prefix nor a suffix of the alphabet. Either of those
  //         answers 5
  @Test
  void k2KeepsTheTwoMostFrequentLetters() {
    assertThat(sut.minDeletion("aabbbccccd", 2)).isEqualTo(3);
  }

  // Step 10: a = b = c = 2. Three letters share one frequency and are still three letters.
  //          Collecting the frequencies in a set, or keying a map by them, answers 0
  @Test
  void equalFrequenciesAreSeparateLetters() {
    assertThat(sut.minDeletion("aabbcc", 2)).isEqualTo(2);
  }

  // Step 11: the tie falls on the cutoff. a = b = 2, c = 3, d = 1, so d goes with only one of a and
  //          b, 1 + 2 = 3. Deleting every letter at or below a frequency threshold answers 5
  @Test
  void tieAtTheCutoffDeletesOnlyOneOfTheTiedLetters() {
    assertThat(sut.minDeletion("aabbcccd", 2)).isEqualTo(3);
  }

  // Step 12: both ends of the alphabet. A frequency loop that skips either a or z sees a single
  //          letter and answers 0
  @Test
  void firstAndLastLettersOfTheAlphabetAreCounted() {
    assertThat(sut.minDeletion("azz", 1)).isEqualTo(1);
  }

  // ===========================================================================================
  // The official examples (Steps 13-15).
  // ===========================================================================================

  // Step 13: a, b and c appear once each, so any one of them goes. Treating the shared frequency as
  //          one entry answers 0, and deleting everything tied with the rarest answers 3
  @Test
  void leetCodeExample1() {
    assertThat(sut.minDeletion("abc", 2)).isEqualTo(1);
  }

  // Step 14: "at most k" includes k itself. Reading it as "fewer than k" answers 2
  @Test
  void leetCodeExample2() {
    assertThat(sut.minDeletion("aabb", 2)).isZero();
  }

  // Step 15: y = 3, z = 2. The explanation says to remove "any one character", but the minimum
  //          requires the rarer one. Removing y instead answers 3
  @Test
  void leetCodeExample3() {
    assertThat(sut.minDeletion("yyyzz", 1)).isEqualTo(2);
  }

  // ===========================================================================================
  // The constraint bounds (Steps 16-19). At 16 characters even trying all 2^16 subsequences is
  // fast enough, so these steps pin the values and carry no timeouts.
  // ===========================================================================================

  // Step 16: the longest string made of one letter
  @Test
  void n16SingleLetterNeedsNoDeletion() {
    assertThat(sut.minDeletion("a".repeat(16), 1)).isZero();
  }

  // Step 17: the most distinct letters possible, with k at its own maximum. The surplus is
  //          exactly 0
  @Test
  void n16AllDistinctWithK16NeedsNoDeletion() {
    assertThat(sut.minDeletion("abcdefghijklmnop", 16)).isZero();
  }

  // Step 18: the largest answer the constraints permit. One letter always survives, so it is 15 and
  //          never 16
  @Test
  void n16AllDistinctWithK1KeepsOneCharacter() {
    assertThat(sut.minDeletion("abcdefghijklmnop", 1)).isEqualTo(15);
  }

  // Step 19: everything at once: shuffled, skewed, and full length. e = 5, d = 4, c = 3, b = 2,
  //          a = f = 1, so b, a and f go, 2 + 1 + 1 = 4. The longest-substring reading answers 11
  @Test
  void n16ShuffledLettersWithK3DropsTheThreeRarest() {
    assertThat(sut.minDeletion("edcedbedceadcbef", 3)).isEqualTo(4);
  }

  // ===========================================================================================
  // Hygiene (Step 20).
  // ===========================================================================================

  // Step 20: one instance answers several inputs, largest in the middle. Frequencies kept in a
  //          field and not reset leak from one call into the next
  @Test
  void oneInstanceAnswersSeveralInputs() {
    assertThat(sut.minDeletion("yyyzz", 1)).isEqualTo(2);
    assertThat(sut.minDeletion("abcdefghijklmnop", 1)).isEqualTo(15);
    assertThat(sut.minDeletion("a", 1)).isZero();
    assertThat(sut.minDeletion("abc", 2)).isEqualTo(1);
  }
}
