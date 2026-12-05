package leetcode.p3501_3600;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

class ResultingStringAfterAdjacentRemovalsTest {
  ResultingStringAfterAdjacentRemovals sut = new ResultingStringAfterAdjacentRemovals();

  // ===========================================================================================
  // What counts as a removable pair (Steps 1-8).
  // ===========================================================================================

  // Step 1: the floor. 1 <= s.length, so a single letter is the smallest legal input. It has no
  //         neighbor to pair with and comes back unchanged. A solution that reads s.charAt(1)
  //         before checking the length throws here
  @Test
  void singleLetterHasNoPairAndIsReturnedUnchanged() {
    assertThat(sut.resultingString("a")).isEqualTo("a");
  }

  // Step 2: the basic rule. 'a' and 'b' are consecutive in the alphabet, so the pair is removed
  //         and nothing is left. The answer is the empty string, never null
  @Test
  void ascendingPairIsRemoved() {
    assertThat(sut.resultingString("ab")).isEmpty();
  }

  // Step 3: the mirror of Step 2. The statement says "in either order", so "ba" goes too. A check
  //         of next - previous == 1 only sees ascending pairs and answers "ba"
  @Test
  void descendingPairIsRemoved() {
    assertThat(sut.resultingString("ba")).isEmpty();
  }

  // Step 4: two letters that are 2 apart are not consecutive. Nothing is removed, and the
  //         survivors keep their original order. A solution that pops its stack into the answer
  //         without reversing it answers "ca"
  @Test
  void lettersTwoApartStayInOriginalOrder() {
    assertThat(sut.resultingString("ac")).isEqualTo("ac");
  }

  // Step 5: equal letters are not consecutive. A check of abs(difference) <= 1 removes the pair
  //         and answers ""
  @Test
  void equalLettersAreNotConsecutive() {
    assertThat(sut.resultingString("aa")).isEqualTo("aa");
  }

  // Step 6: the Note. The alphabet is circular, so 'z' and 'a' are consecutive. A check of
  //         abs(difference) == 1 misses the wrap and answers "za"
  @Test
  void wrapPairZThenAIsRemoved() {
    assertThat(sut.resultingString("za")).isEmpty();
  }

  // Step 7: the mirror of Step 6. The wrap holds in either order too. A check of
  //         (next - previous) % 26 == 1 handles "za" but answers "az" here, because the
  //         difference is 25
  @Test
  void wrapPairAThenZIsRemoved() {
    assertThat(sut.resultingString("az")).isEmpty();
  }

  // Step 8: the wrap is exactly one step wide. 'y' and 'a' are 2 apart around the circle, so the
  //         string is untouched. A wrap check of abs(difference) >= 24 answers ""
  @Test
  void wrapIsExactlyOneStepSoYAndAStay() {
    assertThat(sut.resultingString("ya")).isEqualTo("ya");
  }

  // ===========================================================================================
  // Which pair goes first, and what a removal exposes (Steps 9-15).
  // ===========================================================================================

  // Step 9: a pair next to a duplicate. The leftmost consecutive pair is the second 'a' with 'b',
  //         so the first 'a' survives. The equal-letters bug from Step 5 removes "aa" instead and
  //         answers "b"
  @Test
  void duplicateBeforeAPairLeavesTheFirstCopy() {
    assertThat(sut.resultingString("aab")).isEqualTo("a");
  }

  // Step 10: the leftmost pair goes first, and the choice changes the answer. "cb" is removed and
  //          'a' is left. A right-to-left scan removes "ba" first and answers "c"
  @Test
  void leftmostPairIsRemovedFirstInADescendingRun() {
    assertThat(sut.resultingString("cba")).isEqualTo("a");
  }

  // Step 11: a removal makes two letters adjacent that were not before. "cd" goes, the gap closes
  //          to "ab", and that goes as well. A single sweep that never looks back at what a
  //          removal exposed answers "ab"
  @Test
  void removalExposesANewPair() {
    assertThat(sut.resultingString("acdb")).isEmpty();
  }

  // Step 12: the exposed pair can be the circular one. "bc" goes and leaves "za", which only the
  //          wrap rule removes. A stack without the wrap, or a single sweep with it, answers "za"
  @Test
  void removalExposesTheWrapPair() {
    assertThat(sut.resultingString("zbca")).isEmpty();
  }

  // Step 13: a removal that exposes nothing. "cb" goes and leaves "ad", which is not a pair. This
  //          guards the other side of Step 11, where a solution removes the exposed neighbors
  //          without checking them and answers ""
  @Test
  void removalThatExposesNonConsecutiveNeighborsStopsThere() {
    assertThat(sut.resultingString("acbd")).isEqualTo("ad");
  }

  // Step 14: leftmost-first with the wrap in play. "za" goes first and leaves "mb". Taking the
  //          rightmost pair "ab" first, or ignoring the wrap, answers "mz"
  @Test
  void wrapPairOnTheLeftBeatsAPlainPairOnTheRight() {
    assertThat(sut.resultingString("mzab")).isEqualTo("mb");
  }

  // Step 15: a chain of four removals, innermost outward: "gf", then "ed", then "cb" leave "ah".
  //          Every removal exposes the next pair, and both ends survive in order. A single sweep
  //          answers "acedbh" and an unreversed stack dump answers "ha"
  @Test
  void nestedPairsCollapseFromTheInsideOut() {
    assertThat(sut.resultingString("acegfdbh")).isEqualTo("ah");
  }

  // ===========================================================================================
  // The official examples (Steps 16-18).
  // ===========================================================================================

  // Step 16: Example 1. "ab" is removed and 'c' is left. Removing "bc" first, as a right-to-left
  //          scan does, answers "a"
  @Test
  void leetCodeExample1() {
    assertThat(sut.resultingString("abc")).isEqualTo("c");
  }

  // Step 17: Example 2. "dc" is removed, then the exposed "ab". A single sweep answers "ab", and
  //          a right-to-left scan removes "cb" first and answers "ad"
  @Test
  void leetCodeExample2() {
    assertThat(sut.resultingString("adcb")).isEmpty();
  }

  // Step 18: Example 3. "za" is removed through the wrap and "db" is left, 2 apart. Without the
  //          wrap the answer is "zadb", and an unreversed stack dump answers "bd"
  @Test
  void leetCodeExample3() {
    assertThat(sut.resultingString("zadb")).isEqualTo("db");
  }

  // ===========================================================================================
  // Constraint bounds (Steps 19-23). s.length reaches 10^5. A single stack pass is O(n) and
  // finishes in milliseconds. A simulation that rescans from index 0 after every removal is
  // O(n^2): on the nested inputs of Steps 21 and 22 it makes 5 * 10^4 removals that each sit
  // 5 * 10^4 letters deep, and measured about 1.5 seconds, so those timeouts are 1 second.
  // ===========================================================================================

  // Step 19: 10^5 equal letters. Nothing is ever removed and the whole string comes back. This is
  //          the largest possible answer
  @Test
  @Timeout(value = 1, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void maxLengthOfEqualLettersIsReturnedWhole() {
    String s = "a".repeat(100_000);
    assertThat(sut.resultingString(s)).isEqualTo(s).hasSize(100_000);
  }

  // Step 20: 10^5 letters stepping by 2 through the alphabet, "acegikmoqsuwy" repeated. The wrap
  //          from 'y' back to 'a' is 2 apart as well, so again nothing is removed. A wrap check
  //          that is one step too wide, as in Step 8, starts deleting here
  @Test
  @Timeout(value = 1, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void maxLengthSteppingByTwoIsReturnedWhole() {
    StringBuilder sb = new StringBuilder(100_000);
    for (int i = 0; i < 100_000; i++) {
      sb.append((char) ('a' + 2 * i % 26));
    }
    String s = sb.toString();
    assertThat(sut.resultingString(s)).isEqualTo(s).hasSize(100_000);
  }

  // Step 21: 5 * 10^4 copies of 'a' followed by 5 * 10^4 copies of 'b'. The only pair is always
  //          in the middle, and each removal exposes the next one, 5 * 10^4 levels deep, until
  //          nothing is left. This is the quadratic case for a rescan from index 0
  @Test
  @Timeout(value = 1, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void maxLengthNestedPairsCollapseToEmpty() {
    String s = "a".repeat(50_000) + "b".repeat(50_000);
    assertThat(sut.resultingString(s)).isEmpty();
  }

  // Step 22: Step 21 with the last 'b' replaced by 'c'. 49999 pairs collapse, then the outermost
  //          'a' meets 'c' and the chain stops, so both ends survive in order
  @Test
  @Timeout(value = 1, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void maxLengthNestedPairsStopAtANonConsecutiveEnd() {
    String s = "a".repeat(50_000) + "b".repeat(49_999) + "c";
    assertThat(sut.resultingString(s)).isEqualTo("ac");
  }

  // Step 23: "za" repeated 5 * 10^4 times. Every removal is a wrap pair at the front of the
  //          string, and nothing is left. Without the wrap rule the whole string comes back
  @Test
  @Timeout(value = 1, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void maxLengthOfWrapPairsCollapsesToEmpty() {
    assertThat(sut.resultingString("za".repeat(50_000))).isEmpty();
  }

  // ===========================================================================================
  // Hygiene (Step 24).
  // ===========================================================================================

  // Step 24: one instance answers several inputs of different sizes, out of order, the largest in
  //          the middle. A stack or builder kept on the instance and not reset per call leaks
  //          the survivors of one call into the next
  @Test
  void oneInstanceAnswersManyInputsIndependently() {
    assertThat(sut.resultingString("zadb")).isEqualTo("db");
    assertThat(sut.resultingString("a")).isEqualTo("a");
    assertThat(sut.resultingString("a".repeat(500) + "b".repeat(499))).isEqualTo("a");
    assertThat(sut.resultingString("leetcode")).isEqualTo("leetco");
    assertThat(sut.resultingString("abc")).isEqualTo("c");
    assertThat(sut.resultingString("zadb")).isEqualTo("db");
  }
}
