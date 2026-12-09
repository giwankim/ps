package leetcode.p2301_2400;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

class MatchSubstringAfterReplacementTest {
  MatchSubstringAfterReplacement sut = new MatchSubstringAfterReplacement();

  // ===========================================================================================
  // One character against one character (Steps 1-5).
  //
  // sub[j] can stand at s[i + j] when the two are equal, or when the ordered pair of sub[j] then
  // s[i + j] is one of the mappings. Everything else in the problem is built from that test.
  // ===========================================================================================

  // Step 1: the floor. 1 <= sub.length <= s.length, and mappings may be empty. Equal single
  //         characters match with zero replacements
  @Test
  void equalSingleCharactersMatchWithNoMappings() {
    assertThat(sut.matchReplacement("a", "a", new char[0][])).isTrue();
  }

  // Step 2: without a mapping, different characters never match. A solution that returns true
  //         whenever the lengths fit answers true
  @Test
  void differentSingleCharactersDoNotMatchWithNoMappings() {
    assertThat(sut.matchReplacement("a", "b", new char[0][])).isFalse();
  }

  // Step 3: a mapping from a to b turns sub = "a" into "b"
  @Test
  void mappingReplacesCharacterOfSub() {
    assertThat(sut.matchReplacement("b", "a", new char[][] {{'a', 'b'}})).isTrue();
  }

  // Step 4: the mirror of Step 3. Mappings are one-way and apply to sub, never to s, so sub = "b"
  //         has no way to become "a". A solution that treats the pair as symmetric, or that
  //         rewrites s instead of sub, answers true
  @Test
  void mappingIsOneWayFromOldToNew() {
    assertThat(sut.matchReplacement("a", "b", new char[][] {{'a', 'b'}})).isFalse();
  }

  // Step 5: "zero or more" replacements. The mapping from b to x exists but must go unused here.
  //         A solution that always applies an available mapping looks for "x" and answers false
  @Test
  void availableMappingMayBeLeftUnused() {
    assertThat(sut.matchReplacement("abc", "b", new char[][] {{'b', 'x'}})).isTrue();
  }

  // ===========================================================================================
  // The shape of the mappings (Steps 6-11).
  // ===========================================================================================

  // Step 6: each position of sub decides on its own. The first e stays, the second becomes 3.
  //         A solution that replaces every e at once can only produce "ee" or "33" and answers
  //         false
  @Test
  void sameCharacterIsReplacedAtOnePositionAndKeptAtAnother() {
    assertThat(sut.matchReplacement("e3", "ee", new char[][] {{'e', '3'}})).isTrue();
  }

  // Step 7: one old character may have several new ones, and two positions may pick different
  //         ones. A Map from old to a single new keeps only t to 7 or only t to 8, whichever
  //         insert wins, and answers false either way
  @Test
  void oneOldCharacterMapsToSeveralNewCharacters() {
    char[][] mappings = {{'t', '7'}, {'t', '8'}};
    assertThat(sut.matchReplacement("78", "tt", mappings)).isTrue();
  }

  // Step 8: the mirror of Step 7. Several old characters may share one new character. A Map
  //         from new back to a single old keeps only one of d and p and answers false
  @Test
  void severalOldCharactersMapToOneNewCharacter() {
    char[][] mappings = {{'d', 'b'}, {'p', 'b'}};
    assertThat(sut.matchReplacement("bb", "dp", mappings)).isTrue();
  }

  // Step 9: "each character in sub cannot be replaced more than once", so mappings do not chain.
  //         a becomes b, but that b is spent and cannot go on to c. A solution that takes the
  //         transitive closure, or unions the pairs into groups, answers true
  @Test
  void mappingsDoNotChain() {
    char[][] mappings = {{'a', 'b'}, {'b', 'c'}};
    assertThat(sut.matchReplacement("c", "a", mappings)).isFalse();
  }

  // Step 10: uppercase and lowercase are different characters, both in s and in a mapping's new
  //          side. A solution that lowercases its input answers true to both
  @Test
  void matchingIsCaseSensitive() {
    assertThat(sut.matchReplacement("A", "a", new char[0][])).isFalse();
    assertThat(sut.matchReplacement("B", "a", new char[][] {{'a', 'b'}})).isFalse();
  }

  // Step 11: the alphabet is digits, uppercase and lowercase, on both sides of a mapping. Here
  //          0 becomes Z, Z becomes z and z becomes 9, each at its own position, which is three
  //          single replacements and not a chain. A lookup table sized for 26 lowercase letters
  //          indexes out of bounds
  @Test
  void digitsAndBothCasesAreAllMappable() {
    char[][] mappings = {{'0', 'Z'}, {'Z', 'z'}, {'z', '9'}};
    assertThat(sut.matchReplacement("Zz9", "0Zz", mappings)).isTrue();
  }

  // ===========================================================================================
  // Where the window sits (Steps 12-17).
  // ===========================================================================================

  // Step 12: sub may start anywhere in s, including the last legal start, s.length -
  //          sub.length. A solution that only tests a prefix, or whose loop bound stops one
  //          window short, answers false
  @Test
  void matchAtTheLastWindow() {
    assertThat(sut.matchReplacement("xxab", "ab", new char[0][])).isTrue();
  }

  // Step 13: a substring is contiguous. a and b both occur in order, but x sits between them.
  //          A subsequence matcher answers true
  @Test
  void matchedCharactersMustBeContiguous() {
    assertThat(sut.matchReplacement("axb", "ab", new char[0][])).isFalse();
  }

  // Step 14: sub.length may equal s.length, which leaves exactly one window. Two of its four
  //          positions are replaced
  @Test
  void subAsLongAsSHasASingleWindow() {
    char[][] mappings = {{'e', '3'}, {'t', '7'}};
    assertThat(sut.matchReplacement("l3e7", "leet", mappings)).isTrue();
  }

  // Step 15: "bc" matches at the end of s, but the d has nothing left to stand on. A window
  //          that would run past the end of s is not a window. A solution whose start index
  //          runs to s.length reads out of bounds
  @Test
  void windowRunningPastTheEndOfSDoesNotMatch() {
    assertThat(sut.matchReplacement("abc", "bcd", new char[0][])).isFalse();
  }

  // Step 16: a failed window must be retried from the very next start. The window at 0 matches
  //          "aa" and then fails, and the answer is the window at 1. A solution that resumes
  //          after the characters it already matched, or that walks s once and only resets its
  //          position in sub, steps over start 1 and answers false
  @Test
  void failedWindowIsRetriedFromTheNextStart() {
    assertThat(sut.matchReplacement("aaab", "aab", new char[0][])).isTrue();
  }

  // Step 17: KMP's failure function is not sound here. It assumes the text just consumed is
  //          equal to a prefix of sub, but the a at index 1 was consumed as a replaced b. The
  //          window at 0 is "aab" and fails, the window at 1 is "aba" exactly. KMP with a
  //          failure function built on plain equality falls back to 0, loses that a and
  //          answers false
  @Test
  void characterMatchedThroughAMappingCanStartTheNextWindow() {
    assertThat(sut.matchReplacement("aaba", "aba", new char[][] {{'b', 'a'}})).isTrue();
  }

  // ===========================================================================================
  // The official examples (Steps 18-20).
  // ===========================================================================================

  // Step 18: one e is replaced and the other kept, and t picks 7 out of its two options. Rules
  //          out replacing all occurrences together and keeping one new character per old
  @Test
  void leetCodeExample1() {
    char[][] mappings = {{'e', '3'}, {'t', '7'}, {'t', '8'}};
    assertThat(sut.matchReplacement("fool3e7bar", "leet", mappings)).isTrue();
  }

  // Step 19: "we cannot replace '0' with 'o'". sub holds the new character and s the old one,
  //          which is the wrong way around. Rules out the symmetric reading
  @Test
  void leetCodeExample2() {
    char[][] mappings = {{'o', '0'}};
    assertThat(sut.matchReplacement("fooleetbar", "f00l", mappings)).isFalse();
  }

  // Step 20: both e become 3, t stays, and d becomes b, a new character it shares with p. The
  //          capital F and R are untouched bystanders. Rules out one old character per new
  @Test
  void leetCodeExample3() {
    char[][] mappings = {{'e', '3'}, {'t', '7'}, {'t', '8'}, {'d', 'b'}, {'p', 'b'}};
    assertThat(sut.matchReplacement("Fool33tbaR", "leetd", mappings)).isTrue();
  }

  // ===========================================================================================
  // The constraint bounds (Steps 21-23).
  //
  // s.length = 5000 with sub.length = 2500 gives 2501 windows of 2500 comparisons, about
  // 6 * 10^6. That quadratic scan is the intended solution and finishes in milliseconds, as
  // long as each comparison is O(1): a table or a hash set of the pairs. A solution that walks
  // all 1000 mappings for every comparison needs about 6 * 10^9 probes, measured at roughly 2.5
  // seconds, and the 1 second timeouts exist to reject it.
  // ===========================================================================================

  // Step 21: both lengths at 5000, a single window, and every position needs its replacement
  @Test
  @Timeout(value = 1, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void maxLengthWithEveryPositionReplaced() {
    String s = "b".repeat(5000);
    String sub = "a".repeat(5000);
    assertThat(sut.matchReplacement(s, sub, new char[][] {{'a', 'b'}})).isTrue();
  }

  // Step 22: the worst case for the scan. Every window matches 2499 replaced characters and
  //          only the last one finds the c that d maps to. The two pairs that matter sit at the
  //          end of 1000 mappings. A solution that skips ahead past a failed window's matched
  //          characters answers false
  @Test
  @Timeout(value = 1, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void maxMappingsWithMatchOnlyAtTheLastWindow() {
    String s = "b".repeat(4999) + "c";
    String sub = "a".repeat(2499) + "d";
    assertThat(sut.matchReplacement(s, sub, paddedMappings())).isTrue();
  }

  // Step 23: the same scan with no c anywhere in s, so every one of the 2501 windows fails on
  //          its last character and nothing returns early
  @Test
  @Timeout(value = 1, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void maxMappingsWithEveryWindowFailingOnItsLastCharacter() {
    String s = "b".repeat(5000);
    String sub = "a".repeat(2499) + "d";
    assertThat(sut.matchReplacement(s, sub, paddedMappings())).isFalse();
  }

  // ===========================================================================================
  // Hygiene (Step 24).
  // ===========================================================================================

  // Step 24: one instance answers several inputs, largest in the middle. The mapping from a to
  //          b belongs to the first two calls only. A lookup table kept on the instance and
  //          never cleared still holds it on the last call and answers true
  @Test
  void oneInstanceAnswersManyInputs() {
    assertThat(sut.matchReplacement("b", "a", new char[][] {{'a', 'b'}})).isTrue();
    assertThat(sut.matchReplacement("b".repeat(5000), "a".repeat(5000), new char[][] {{'a', 'b'}}))
        .isTrue();
    assertThat(sut.matchReplacement("b", "a", new char[0][])).isFalse();
  }

  /**
   * Builds the maximum of 1000 distinct mappings: 998 pairs over digits and uppercase letters,
   * which never touch a lowercase input, followed by a to b and d to c.
   */
  private static char[][] paddedMappings() {
    String alphabet = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    char[][] mappings = new char[1000][];
    int size = 0;
    for (int i = 0; i < alphabet.length() && size < 998; i++) {
      for (int j = 0; j < alphabet.length() && size < 998; j++) {
        if (i != j) {
          mappings[size++] = new char[] {alphabet.charAt(i), alphabet.charAt(j)};
        }
      }
    }
    mappings[998] = new char[] {'a', 'b'};
    mappings[999] = new char[] {'d', 'c'};
    return mappings;
  }
}
