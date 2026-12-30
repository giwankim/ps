package leetcode.p2001_2100;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

class KthDistinctStringInAnArrayTest {
  KthDistinctStringInAnArray sut = new KthDistinctStringInAnArray();

  // ===========================================================================================
  // Which string is number k (Steps 1-3). Nothing repeats yet.
  // ===========================================================================================

  // Step 1: the floor, one string and k = 1. A solution that treats k as 0-based looks for a second
  //         distinct string and answers ""
  @Test
  void singleStringIsTheFirstDistinct() {
    assertThat(sut.kthDistinct(new String[] {"a"}, 1)).isEqualTo("a");
  }

  // Step 2: k is 1-based in the middle of the array too. A 0-based k answers "c"
  @Test
  void k2PicksTheSecondString() {
    assertThat(sut.kthDistinct(new String[] {"a", "b", "c"}, 2)).isEqualTo("b");
  }

  // Step 3: the Note sentence. Strings are ranked by position in the array, not alphabetically. A
  //         solution that sorts, or that walks a TreeMap of counts, answers "a". So does walking a
  //         HashMap, whose buckets happen to hold single letters in alphabetical order
  @Test
  void ranksByPositionInTheArrayNotAlphabetically() {
    assertThat(sut.kthDistinct(new String[] {"c", "a", "b"}, 1)).isEqualTo("c");
  }

  // ===========================================================================================
  // Distinct means present exactly once (Steps 4-8).
  // ===========================================================================================

  // Step 4: a repeated string is out entirely, first copy included. Reading "distinct" as "with the
  //         duplicates removed" (a LinkedHashSet of the array) keeps one "a" and answers "a"
  @Test
  void repeatedStringIsNotDistinctAtAll() {
    assertThat(sut.kthDistinct(new String[] {"a", "a", "b"}, 1)).isEqualTo("b");
  }

  // Step 5: the two copies need not be neighbors. Comparing each string only with the ones next to
  //         it answers "a"
  @Test
  void copiesThatAreFarApartStillCount() {
    assertThat(sut.kthDistinct(new String[] {"a", "b", "a"}, 1)).isEqualTo("b");
  }

  // Step 6: both copies of "a" are out, so the distinct strings are "b" and "c". Checking only the
  //         strings before each one keeps the first "a" and answers "b". Checking only the strings
  //         after each one keeps the last "a" and answers "a"
  @Test
  void looksForCopiesInBothDirections() {
    assertThat(sut.kthDistinct(new String[] {"a", "b", "a", "c"}, 2)).isEqualTo("c");
  }

  // Step 7: three copies are as repeated as two. A set that adds a string when it is absent and
  //         removes it when it is present brings "a" back on the third copy and answers "a"
  @Test
  void threeCopiesAreNotDistinct() {
    assertThat(sut.kthDistinct(new String[] {"a", "a", "a", "b"}, 1)).isEqualTo("b");
  }

  // Step 8: k counts distinct strings only. Here "c" is the 1st and "d" is the 2nd. Letting the
  //         repeated strings use up k as well answers "b", and going straight to the 2nd element
  //         finds a repeated "a" and answers ""
  @Test
  void repeatedStringsDoNotUseUpK() {
    assertThat(sut.kthDistinct(new String[] {"a", "a", "b", "c", "b", "d"}, 2)).isEqualTo("d");
  }

  // ===========================================================================================
  // Too few distinct strings (Steps 9-11).
  // ===========================================================================================

  // Step 9: no string is distinct, so even k = 1 answers the empty string, not null and not an
  //         exception. Removing duplicates instead answers "a"
  @Test
  void noDistinctStringReturnsEmpty() {
    assertThat(sut.kthDistinct(new String[] {"a", "a"}, 1)).isEmpty();
  }

  // Step 10: "a" is the only distinct string and k asks for one more than that. Settling for the
  //          last distinct string found, or wrapping around to the first, answers "a"
  @Test
  void kOnePastTheDistinctCountReturnsEmpty() {
    assertThat(sut.kthDistinct(new String[] {"a", "b", "b"}, 2)).isEmpty();
  }

  // Step 11: the mirror of Step 10. k equals the number of distinct strings, and the answer is the
  //          last element. An off-by-one in the "fewer than k" check, or a scan that stops one
  //          element early, answers ""
  @Test
  void kEqualToTheDistinctCountReturnsTheLastOne() {
    assertThat(sut.kthDistinct(new String[] {"b", "a", "a", "c"}, 2)).isEqualTo("c");
  }

  // ===========================================================================================
  // When two strings are the same string (Steps 12-16).
  // ===========================================================================================

  // Step 12: "a" occurs inside "ab" but is not a copy of it. Joining the array and searching the
  //          text for a second occurrence rules out "a" and answers "ab"
  @Test
  void substringOfAnotherStringIsStillDistinct() {
    assertThat(sut.kthDistinct(new String[] {"a", "ab", "b"}, 1)).isEqualTo("a");
  }

  // Step 13: letter order matters. Keying the counts by sorted letters makes the two strings copies
  //          of each other and answers ""
  @Test
  void anagramsAreDifferentStrings() {
    assertThat(sut.kthDistinct(new String[] {"ab", "ba"}, 1)).isEqualTo("ab");
  }

  // Step 14: strings are longer than one letter. Counting in an array of 26 slots indexed by the
  //          first letter merges "cat" with "car" and answers "dog"
  @Test
  void stringsSharingAFirstLetterAreDifferent() {
    assertThat(sut.kthDistinct(new String[] {"cat", "car", "dog"}, 1)).isEqualTo("cat");
  }

  // Step 15: a trap for packing each string into a base-26 number. If the letter a is digit 0, then
  //          "b" and "ab" are both 1, and the answer comes out as "c"
  @Test
  void leadingLetterAIsSignificant() {
    assertThat(sut.kthDistinct(new String[] {"b", "ab", "c"}, 1)).isEqualTo("b");
  }

  // Step 16: the second "a" is a separate object with equal content, as every string the judge
  //          parses is. Literals are interned, so comparing with == survives all the steps above.
  //          Here it sees two different strings and answers "a"
  @Test
  void comparesByContentNotByReference() {
    assertThat(sut.kthDistinct(new String[] {"a", String.valueOf('a'), "b"}, 1)).isEqualTo("b");
  }

  // ===========================================================================================
  // The official examples (Steps 17-19).
  // ===========================================================================================

  // Step 17: "d" and "a" are distinct, in that order. Alphabetical order answers "d", and removing
  //          duplicates answers "b"
  @Test
  void leetCodeExample1() {
    assertThat(sut.kthDistinct(new String[] {"d", "b", "c", "b", "c", "a"}, 2)).isEqualTo("a");
  }

  // Step 18: equal letters at different lengths are different strings. A base-26 packing with the
  //          letter a as digit 0 turns all three into 0 and answers "", and sorting answers "a"
  @Test
  void leetCodeExample2() {
    assertThat(sut.kthDistinct(new String[] {"aaa", "aa", "a"}, 1)).isEqualTo("aaa");
  }

  // Step 19: k may be as large as the array while only "b" is distinct. Falling back to the last
  //          distinct string answers "b", and returning the 3rd element answers "a"
  @Test
  void leetCodeExample3() {
    assertThat(sut.kthDistinct(new String[] {"a", "b", "a"}, 3)).isEmpty();
  }

  // ===========================================================================================
  // The constraint bounds, 1000 strings of 5 letters (Steps 20-23). The timeouts separate no
  // realistic complexity classes: comparing every pair is only ~10^6 string comparisons, so
  // O(n^2) passes as comfortably as O(n). They only stop a solution that never terminates.
  // ===========================================================================================

  // Step 20: 1000 different strings with k = 1000, so the answer is the very last element. A
  //          0-based k or a scan that stops one element early answers ""
  @Test
  @Timeout(value = 2, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void n1000AllDistinctWithTheLargestK() {
    String[] arr = new String[1000];
    Arrays.setAll(arr, i -> word(i));

    assertThat(sut.kthDistinct(arr, 1000)).isEqualTo("aabml");
  }

  // Step 21: "first", then 499 words, then the same 499 words again, then "last". Only the two ends
  //          are distinct, and the copies sit 499 places apart. Removing duplicates, or comparing
  //          neighbors, answers "aaaab"
  @Test
  @Timeout(value = 2, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void n1000OnlyTheTwoEndsAreDistinct() {
    String[] arr = new String[1000];
    Arrays.setAll(arr, i -> word(1 + (i + 498) % 499));
    arr[0] = "first";
    arr[999] = "last";

    assertThat(sut.kthDistinct(arr, 2)).isEqualTo("last");
  }

  // Step 22: 999 copies of "zzzzz" and then a single "a". The count is odd, so the add-or-remove
  //          set of Step 7 answers "zzzzz"
  @Test
  @Timeout(value = 2, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void n1000OneDistinctBehind999Copies() {
    assertThat(sut.kthDistinct(copiesThenA(), 1)).isEqualTo("a");
  }

  // Step 23: the same array with k = 1000, as far past the distinct count as the constraints allow.
  //          Returning element number k, or the last distinct string, answers "a"
  @Test
  @Timeout(value = 2, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void n1000LargestKWithOneDistinctReturnsEmpty() {
    assertThat(sut.kthDistinct(copiesThenA(), 1000)).isEmpty();
  }

  // ===========================================================================================
  // Hygiene (Step 24).
  // ===========================================================================================

  // Step 24: one instance answers several inputs of different sizes, largest in the middle. Counts
  //          or a running k kept in a field leak from one call into the next, where "a" and "b"
  //          have already been seen
  @Test
  void oneInstanceAnswersSeveralInputs() {
    assertThat(sut.kthDistinct(new String[] {"a", "a", "b"}, 1)).isEqualTo("b");
    assertThat(sut.kthDistinct(new String[] {"x"}, 1)).isEqualTo("x");
    assertThat(sut.kthDistinct(new String[] {"d", "b", "c", "b", "c", "a"}, 2)).isEqualTo("a");
    assertThat(sut.kthDistinct(new String[] {"a", "a"}, 1)).isEmpty();
    assertThat(sut.kthDistinct(new String[] {"a", "b"}, 2)).isEqualTo("b");
  }

  /** The five-letter base-26 spelling of {@code i}: 0 is "aaaaa", 1 is "aaaab", 26 is "aaaba". */
  private static String word(int i) {
    char[] letters = new char[5];
    for (int p = 4; p >= 0; p--) {
      letters[p] = (char) ('a' + i % 26);
      i /= 26;
    }
    return new String(letters);
  }

  /** 999 copies of "zzzzz" followed by one "a". */
  private static String[] copiesThenA() {
    String[] arr = new String[1000];
    Arrays.fill(arr, "zzzzz");
    arr[999] = "a";
    return arr;
  }
}
