package leetcode.p3801_3900;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

class FirstMatchingCharacterFromBothEndsTest {
  FirstMatchingCharacterFromBothEnds sut = new FirstMatchingCharacterFromBothEnds();

  // ===========================================================================================
  // The floor and the two parities (Steps 1-4).
  // ===========================================================================================

  // Step 1: the floor, since 1 <= n. With n = 1 index 0 mirrors onto itself (n - i - 1 = 0), so it
  //         always matches. A loop bounded by i < n / 2 never runs here and answers -1
  @Test
  void singleCharacterMatchesItself() {
    assertThat(sut.firstMatchingIndex("a")).isZero();
  }

  // Step 2: the smallest even length. There is no middle, and the only pair is the two ends
  @Test
  void twoEqualCharactersMatchAtIndex0() {
    assertThat(sut.firstMatchingIndex("aa")).isZero();
  }

  // Step 3: the mirror of Step 2, and the smallest input with no answer. Only an even length can
  //         return -1, because an odd length always has its self-matching middle
  @Test
  void twoDifferentCharactersHaveNoMatch() {
    assertThat(sut.firstMatchingIndex("ab")).isEqualTo(-1);
  }

  // Step 4: odd length where nothing but the middle matches: a/e and b/d differ, then index 2 meets
  //         itself. A loop bounded by i < n / 2 skips the middle and answers -1
  @Test
  void oddLengthFallsBackToTheMiddleIndex() {
    assertThat(sut.firstMatchingIndex("abcde")).isEqualTo(2);
  }

  // ===========================================================================================
  // Which index is the answer (Steps 5-9).
  // ===========================================================================================

  // Step 5: matching ends beat the middle. In "aba" both index 0 and the middle index 1 satisfy
  //         the condition, and the smallest wins. A scan from the center outward answers 1
  @Test
  void matchingEndsWinOverTheMiddle() {
    assertThat(sut.firstMatchingIndex("aba")).isZero();
  }

  // Step 6: the first match is an inner pair: x/y differ, then a/a match at indices 1 and 3. The
  //         answer is the left index 1, not its partner 3 and not the middle 2
  @Test
  void innerPairReportsItsLeftIndex() {
    assertThat(sut.firstMatchingIndex("xabay")).isEqualTo(1);
  }

  // Step 7: even length whose only match is the innermost pair, indices 2 and 3. A loop that stops
  //         one pair short, i < n / 2 - 1, never compares them and answers -1
  @Test
  void evenLengthMatchesAtTheInnermostPair() {
    assertThat(sut.firstMatchingIndex("abccde")).isEqualTo(2);
  }

  // Step 8: the comparison is against the mirrored position, not the neighbor. "aabb" pairs a/b
  //         twice, so nothing matches. Comparing s[i] with s[i + 1] answers 0
  @Test
  void adjacentEqualCharactersAreNotAMatch() {
    assertThat(sut.firstMatchingIndex("aabb")).isEqualTo(-1);
  }

  // Step 9: a letter that repeats, but not at mirrored positions: 'c' sits at indices 2 and 6 while
  //         index 2 mirrors to 7. A solution that returns the first character that reappears
  //         anywhere later in the string answers 2
  @Test
  void repeatedCharacterOffTheMirrorIsNotAMatch() {
    assertThat(sut.firstMatchingIndex("abcdefcxyz")).isEqualTo(-1);
  }

  // ===========================================================================================
  // The official examples (Steps 10-12).
  // ===========================================================================================

  // Step 10: s[1] and s[5] are both 'b'. Rules out returning the partner index 5, the middle
  //          index 3, or 0 for the 'a' that reappears at index 3 off the mirror
  @Test
  void leetCodeExample1() {
    assertThat(sut.firstMatchingIndex("abcacbd")).isEqualTo(1);
  }

  // Step 11: the statement's own note on the odd middle: at i = 1 the two compared positions
  //          coincide, so the answer is 1 and not -1
  @Test
  void leetCodeExample2() {
    assertThat(sut.firstMatchingIndex("abc")).isEqualTo(1);
  }

  // Step 12: 'a' and 'b' each appear twice, but the pairs are a/b, b/a, c/d, so no index matches
  @Test
  void leetCodeExample3() {
    assertThat(sut.firstMatchingIndex("abcdab")).isEqualTo(-1);
  }

  // ===========================================================================================
  // Constraint bounds (Steps 13-16). n <= 100, so no complexity class is separated here. The
  // timeouts only turn a pointer loop that never advances into a failure instead of a hang.
  // ===========================================================================================

  // Step 13: maximum length, every pair matches. The answer is still the smallest index
  @Test
  @Timeout(value = 5, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void maxLengthAllEqualMatchesAtIndex0() {
    assertThat(sut.firstMatchingIndex("a".repeat(100))).isZero();
  }

  // Step 14: maximum length with no match: 50 'a' mirrored onto 50 'b', all 50 pairs differ
  @Test
  @Timeout(value = 5, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void maxLengthWithoutAnyMatch() {
    assertThat(sut.firstMatchingIndex("a".repeat(50) + "b".repeat(50))).isEqualTo(-1);
  }

  // Step 15: maximum length, only the innermost pair at indices 49 and 50 matches. The largest
  //          answer any input can have, reached after 49 failed comparisons
  @Test
  @Timeout(value = 5, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void maxLengthMatchesOnlyAtTheInnermostPair() {
    assertThat(sut.firstMatchingIndex("a".repeat(49) + "zz" + "b".repeat(49))).isEqualTo(49);
  }

  // Step 16: the largest odd length, n = 99, where only the middle index 49 matches. Step 4 at
  //          scale: a loop bounded by i < n / 2 answers -1
  @Test
  @Timeout(value = 5, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void maxOddLengthFallsBackToTheMiddleIndex() {
    assertThat(sut.firstMatchingIndex("a".repeat(49) + "z" + "b".repeat(49))).isEqualTo(49);
  }

  // ===========================================================================================
  // Hygiene (Step 17).
  // ===========================================================================================

  // Step 17: one instance answers several inputs of different lengths, largest in the middle.
  //          Catches pointers or a length cached on the instance instead of reset per call
  @Test
  void oneInstanceAnswersManyInputs() {
    assertThat(sut.firstMatchingIndex("xabay")).isEqualTo(1);
    assertThat(sut.firstMatchingIndex("a".repeat(49) + "zz" + "b".repeat(49))).isEqualTo(49);
    assertThat(sut.firstMatchingIndex("ab")).isEqualTo(-1);
    assertThat(sut.firstMatchingIndex("a")).isZero();
  }
}
