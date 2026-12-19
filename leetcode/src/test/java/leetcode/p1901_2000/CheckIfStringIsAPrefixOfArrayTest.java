package leetcode.p1901_2000;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import org.junit.jupiter.api.Test;

class CheckIfStringIsAPrefixOfArrayTest {
  CheckIfStringIsAPrefixOfArray sut = new CheckIfStringIsAPrefixOfArray();

  // ===========================================================================================
  // One word (Steps 1-4): s must be the whole word, no less and no more.
  // ===========================================================================================

  // Step 1: the smallest input the constraints allow, one single-letter word and a one-letter s.
  //         k = 1 is the only choice and it reproduces s
  @Test
  void singleWordEqualToSIsAPrefixString() {
    assertThat(sut.isPrefixString("a", new String[] {"a"})).isTrue();
  }

  // Step 2: the mirror of Step 1. The lengths line up but the letter does not. A solution that
  //         only compares running lengths against s.length() answers true
  @Test
  void singleWordWithADifferentLetterIsNotAPrefixString() {
    assertThat(sut.isPrefixString("a", new String[] {"b"})).isFalse();
  }

  // Step 3: s stops in the middle of the word. Whole words are concatenated, never a fragment of
  //         one, so s must end exactly on a word boundary. A solution that asks whether the joined
  //         words start with s answers true, and so does a pointer walk that returns true as soon
  //         as s runs out
  @Test
  void sEndingInsideTheOnlyWordIsNotAPrefixString() {
    assertThat(sut.isPrefixString("a", new String[] {"aa"})).isFalse();
  }

  // Step 4: the opposite overshoot. The words run out while s still has letters left. A solution
  //         that asks whether s starts with the joined words, or that returns true once every
  //         word matched, answers true
  @Test
  void sLongerThanAllWordsTogetherIsNotAPrefixString() {
    assertThat(sut.isPrefixString("aa", new String[] {"a"})).isFalse();
  }

  // ===========================================================================================
  // Choosing k (Steps 5-8): any k from 1 through words.length, boundaries only.
  // ===========================================================================================

  // Step 5: k = words.length. The upper end of k is inclusive, so using every word counts
  @Test
  void sMadeOfEveryWordIsAPrefixString() {
    assertThat(sut.isPrefixString("ab", new String[] {"a", "b"})).isTrue();
  }

  // Step 6: k = 1 with a word left over. The trailing words are simply unused. A solution that
  //         compares s with the concatenation of all the words answers false
  @Test
  void sMadeOfOnlyTheFirstWordIsAPrefixString() {
    assertThat(sut.isPrefixString("a", new String[] {"a", "b"})).isTrue();
  }

  // Step 7: Step 3 again, one word later. The first word matches in full and s then stops inside
  //         the second: k = 1 gives "a" and k = 2 gives "abc", and "ab" is neither
  @Test
  void sEndingInsideTheSecondWordIsNotAPrefixString() {
    assertThat(sut.isPrefixString("ab", new String[] {"a", "bc"})).isFalse();
  }

  // Step 8: the lengths agree at k = 2 and the first word matches, but the last letter differs.
  //         Catches a comparison that checks only the first word or stops one letter short
  @Test
  void mismatchInTheLastLetterIsNotAPrefixString() {
    assertThat(sut.isPrefixString("abd", new String[] {"ab", "c"})).isFalse();
  }

  // ===========================================================================================
  // "The first k strings" (Steps 9-13): in order, from index 0, each used once.
  // ===========================================================================================

  // Step 9: s equals a word that is not the first one. The concatenation must start at index 0,
  //         so no word may be skipped. A solution that searches for s among the words, or that
  //         accepts any contiguous run of words, answers true
  @Test
  void sEqualToALaterWordIsNotAPrefixString() {
    assertThat(sut.isPrefixString("b", new String[] {"a", "b"})).isFalse();
  }

  // Step 10: the same rule in the middle of the array. "bc" is words 1 and 2 joined, a run that
  //          does not include word 0
  @Test
  void runOfWordsThatSkipsTheFirstIsNotAPrefixString() {
    assertThat(sut.isPrefixString("bc", new String[] {"a", "b", "c"})).isFalse();
  }

  // Step 11: s uses both words but in the opposite order. A solution that compares letter counts
  //          or sorted letters, or that tries the words in any order, answers true
  @Test
  void wordsInReverseOrderAreNotAPrefixString() {
    assertThat(sut.isPrefixString("ba", new String[] {"a", "b"})).isFalse();
  }

  // Step 12: equal words are still separate entries. k = 2 concatenates both copies. A solution
  //          that collects the words into a set, or looks each one up by value, loses the second
  //          "a" and answers false
  @Test
  void duplicateWordsEachContributeToTheConcatenation() {
    assertThat(sut.isPrefixString("aa", new String[] {"a", "a"})).isTrue();
  }

  // Step 13: k cannot exceed words.length, so each word is used at most once. The longest prefix
  //          string here is "ccc". A solution that wraps around to the first word when the array
  //          runs out builds c, cc, c, cc, c, cc, which is nine letters, and answers true
  @Test
  void wordsAreNotReusedAfterTheArrayRunsOut() {
    assertThat(sut.isPrefixString("ccccccccc", new String[] {"c", "cc"})).isFalse();
  }

  // ===========================================================================================
  // The official examples (Steps 14-15).
  // ===========================================================================================

  // Step 14: LeetCode Example 1. k = 3 of 4 words, each of a different length, with "apples"
  //          left unused. Rules out comparing s against all four words joined
  @Test
  void leetCodeExample1() {
    assertThat(
            sut.isPrefixString("iloveleetcode", new String[] {"i", "love", "leetcode", "apples"}))
        .isTrue();
  }

  // Step 15: LeetCode Example 2. The same words rotated so "apples" comes first. The words that
  //          spell s are all present and adjacent, but they do not start at index 0
  @Test
  void leetCodeExample2() {
    assertThat(
            sut.isPrefixString("iloveleetcode", new String[] {"apples", "i", "love", "leetcode"}))
        .isFalse();
  }

  // ===========================================================================================
  // Constraint bounds (Steps 16-20): 100 words, 20 letters per word, 1000 letters in s. The
  // whole input is at most 3000 letters, so every approach finishes instantly and these steps
  // carry no timeout. They pin the boundary arithmetic at full size instead.
  // ===========================================================================================

  // Step 16: every bound at once. 100 words of 20 letters hold 2000 letters, twice the longest
  //          legal s, so s is exactly the first 50 words and the other 50 go unused
  @Test
  void maximumSIsTheFirstHalfOfTheMaximumWords() {
    String[] words = rampWords(100, 20);
    String s = String.join("", Arrays.copyOf(words, 50));
    assertThat(s).hasSize(1000);
    assertThat(sut.isPrefixString(s, words)).isTrue();
  }

  // Step 17: Step 16 with the last letter of s removed. The 999 letters end one short of the
  //          boundary after word 50, the long-range version of Step 3
  @Test
  void maximumWordsWithSOneLetterShortOfABoundary() {
    String[] words = rampWords(100, 20);
    String s = String.join("", Arrays.copyOf(words, 50)).substring(0, 999);
    assertThat(sut.isPrefixString(s, words)).isFalse();
  }

  // Step 18: k = words.length at the largest size where that is possible. 100 words of 10
  //          letters make exactly 1000, so the answer is decided at the last word. A loop that
  //          stops one word early answers false
  @Test
  void maximumSUsesAllOneHundredWords() {
    String[] words = rampWords(100, 10);
    String s = String.join("", words);
    assertThat(s).hasSize(1000);
    assertThat(sut.isPrefixString(s, words)).isTrue();
  }

  // Step 19: Step 18 with only the 1000th letter changed, from e to z. Everything before it
  //          matches and the lengths agree, so the mismatch is found only by reading to the end
  @Test
  void maximumSDiffersOnlyInItsLastLetter() {
    String[] words = rampWords(100, 10);
    String s = String.join("", words).substring(0, 999) + "z";
    assertThat(sut.isPrefixString(s, words)).isFalse();
  }

  // Step 20: the longest s against the shortest words. 100 one-letter words reach only 100
  //          letters, so s outruns the array by 900. The long-range version of Steps 4 and 13
  @Test
  void maximumSOutrunsOneHundredSingleLetterWords() {
    String[] words = new String[100];
    Arrays.fill(words, "a");
    assertThat(sut.isPrefixString("a".repeat(1000), words)).isFalse();
  }

  // ===========================================================================================
  // Hygiene (Step 21).
  // ===========================================================================================

  // Step 21: one instance answers several inputs of different sizes, the largest in the middle
  //          and a false between two trues. Catches a position or a buffer kept on the instance
  //          and not reset per call
  @Test
  void oneInstanceAnswersSeveralInputs() {
    String[] large = rampWords(100, 10);
    assertThat(sut.isPrefixString("ab", new String[] {"a", "b"})).isTrue();
    assertThat(sut.isPrefixString("a", new String[] {"aa"})).isFalse();
    assertThat(sut.isPrefixString(String.join("", large), large)).isTrue();
    assertThat(sut.isPrefixString("b", new String[] {"a", "b"})).isFalse();
    assertThat(sut.isPrefixString("a", new String[] {"a"})).isTrue();
  }

  /** Word {@code i} is {@code length} consecutive letters starting at letter {@code i % 26}. */
  private static String[] rampWords(int count, int length) {
    String[] words = new String[count];
    for (int i = 0; i < count; i++) {
      StringBuilder sb = new StringBuilder(length);
      for (int j = 0; j < length; j++) {
        sb.append((char) ('a' + (i + j) % 26));
      }
      words[i] = sb.toString();
    }
    return words;
  }
}
