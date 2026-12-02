package leetcode.p1201_1300;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

class SmallestStringWithSwapsTest {
  SmallestStringWithSwaps sut = new SmallestStringWithSwaps();

  // ===========================================================================================
  // No swaps, then a single pair (Steps 1-7).
  // ===========================================================================================

  // Step 1: the floor. 1 <= s.length and 0 <= pairs.length, so one letter with no pairs is legal
  //         and the only possible answer is the input itself
  @Test
  void singleLetterWithoutPairsIsUnchanged() {
    assertThat(sut.smallestStringWithSwaps("z", List.of())).isEqualTo("z");
  }

  // Step 2: no pairs means no moves at all. A solution that ignores pairs and sorts the whole
  //         string answers "abcd"
  @Test
  void noPairsLeavesTheStringUnchanged() {
    assertThat(sut.smallestStringWithSwaps("dcab", List.of())).isEqualTo("dcab");
  }

  // Step 3: one pair whose swap helps. The smaller letter moves to the front
  @Test
  void singlePairSwapsWhenThatIsSmaller() {
    assertThat(sut.smallestStringWithSwaps("ba", List.of(List.of(0, 1)))).isEqualTo("ab");
  }

  // Step 4: the mirror of Step 3. Swaps are optional ("any number of times" includes zero), so an
  //         already-ordered pair stays put. A solution that applies every pair once answers "ba"
  @Test
  void singlePairDoesNotSwapWhenAlreadyOrdered() {
    assertThat(sut.smallestStringWithSwaps("ab", List.of(List.of(0, 1)))).isEqualTo("ab");
  }

  // Step 5: [a, b] is unordered. A pair listed high index first is the same edge, so a solution
  //         that only swaps when s[a] > s[b] with a < b assumed misses it
  @Test
  void pairListedHighIndexFirstIsTheSameEdge() {
    assertThat(sut.smallestStringWithSwaps("ba", List.of(List.of(1, 0)))).isEqualTo("ab");
  }

  // Step 6: nothing forbids a == b. A self-pair swaps a letter with itself, a no-op, and must not
  //         be mistaken for an edge to some neighbor
  @Test
  void selfPairIsANoOp() {
    assertThat(sut.smallestStringWithSwaps("ba", List.of(List.of(0, 0)))).isEqualTo("ba");
  }

  // Step 7: duplicate pairs are allowed. A solution that toggles each listed pair once swaps
  //         twice and lands back on "ba"
  @Test
  void duplicatePairDoesNotCancelItself() {
    assertThat(sut.smallestStringWithSwaps("ba", List.of(List.of(0, 1), List.of(0, 1))))
        .isEqualTo("ab");
  }

  // ===========================================================================================
  // Connected components (Steps 8-14).
  // ===========================================================================================

  // Step 8: pairs need not be adjacent. Swapping index 0 with index 2 leaves index 1 alone
  @Test
  void nonAdjacentPairSkipsTheMiddle() {
    assertThat(sut.smallestStringWithSwaps("cba", List.of(List.of(0, 2)))).isEqualTo("abc");
  }

  // Step 9: two disjoint pairs sort independently. Indices 0 and 1 hold {d, c}, indices 2 and 3
  //         hold {b, a}, and no letter crosses between them. Sorting the whole string answers
  //         "abcd"
  @Test
  void disjointPairsSortOnlyWithinThemselves() {
    assertThat(sut.smallestStringWithSwaps("dcba", List.of(List.of(0, 1), List.of(2, 3))))
        .isEqualTo("cdab");
  }

  // Step 10: swaps chain transitively. Pairs 0-1 and 1-2 make {0, 1, 2} one component, so "a" can
  //          travel from index 2 to index 0. A single greedy pass over the pairs in order
  //          (swap when the left letter is larger) answers "bac": 0-1 sees "b" < "c" and does
  //          nothing, then 1-2 moves "a" only as far as index 1
  @Test
  void chainedPairsLetALetterTravelPastItsOwnPair() {
    assertThat(sut.smallestStringWithSwaps("bca", List.of(List.of(0, 1), List.of(1, 2))))
        .isEqualTo("abc");
  }

  // Step 11: the same chain listed right to left, high index first. One greedy pass answers "xzy"
  @Test
  void chainListedRightToLeftStillSortsFully() {
    assertThat(sut.smallestStringWithSwaps("zyx", List.of(List.of(2, 1), List.of(1, 0))))
        .isEqualTo("xyz");
  }

  // Step 12: a component with gaps. {0, 2, 4} holds {e, c, a} and sorts to a, c, e while indices
  //          1 and 3 keep "d" and "b". Toggling each pair once answers "adebc", sorting
  //          everything answers "abcde"
  @Test
  void componentWithGapsSortsOnlyItsOwnPositions() {
    assertThat(sut.smallestStringWithSwaps("edcba", List.of(List.of(0, 4), List.of(4, 2))))
        .isEqualTo("adcbe");
  }

  // Step 13: two interleaved components. {0, 2} holds {z, x}, {1, 3} holds {y, w}, giving
  //          x, w, z, y. The answer is not globally sorted ("wxyz" is wrong)
  @Test
  void interleavedComponentsSortSeparately() {
    assertThat(sut.smallestStringWithSwaps("zyxw", List.of(List.of(0, 2), List.of(1, 3))))
        .isEqualTo("xwzy");
  }

  // Step 14: repeated letters inside one component. All four indices connect, so the multiset
  //          {a, a, b, b} sorts to "aabb". A single greedy pass answers "abab"
  @Test
  void repeatedLettersInOneComponentGroupTogether() {
    assertThat(sut.smallestStringWithSwaps(
            "baba", List.of(List.of(0, 1), List.of(1, 2), List.of(2, 3))))
        .isEqualTo("aabb");
  }

  // Step 15: the sorted letters go to the component's indices in ascending index order, not in
  //          the order a traversal happens to discover them. Starting a DFS at the pair's first
  //          endpoint (index 2) and handing out letters in visit order puts "x" at index 2 and
  //          answers "zyx"
  @Test
  void sortedLettersFillIndicesInAscendingOrder() {
    assertThat(sut.smallestStringWithSwaps("zyx", List.of(List.of(2, 0)))).isEqualTo("xyz");
  }

  // ===========================================================================================
  // The official examples (Steps 16-18).
  // ===========================================================================================

  // Step 16: two disjoint pairs. "a" sits in the {1, 2} component and cannot reach index 0, so
  //          "abcd" is out of reach
  @Test
  void leetCodeExample1() {
    assertThat(sut.smallestStringWithSwaps("dcab", List.of(List.of(0, 3), List.of(1, 2))))
        .isEqualTo("bacd");
  }

  // Step 17: adding 0-2 merges both components into one, so the whole string sorts. A single
  //          greedy pass over the pairs in order answers "bacd", and toggling each once "cabd"
  @Test
  void leetCodeExample2() {
    assertThat(sut.smallestStringWithSwaps(
            "dcab", List.of(List.of(0, 3), List.of(1, 2), List.of(0, 2))))
        .isEqualTo("abcd");
  }

  // Step 18: the explanation swaps 0-1 twice. Reusing a pair is allowed, so a one-pass greedy
  //          that answers "bac" falls short
  @Test
  void leetCodeExample3() {
    assertThat(sut.smallestStringWithSwaps("cba", List.of(List.of(0, 1), List.of(1, 2))))
        .isEqualTo("abc");
  }

  // ===========================================================================================
  // Constraint bounds (Steps 19-22). s.length and pairs.length both reach 10^5. Repeating greedy
  // passes until nothing changes is bubble sort, about 10^5 passes of 10^5 pairs (10^10 work)
  // on a reversed chain, and cannot finish. Union-find or an iterative BFS with a per-component
  // sort is O((n + p) log n) and takes milliseconds. A recursive DFS on the 10^5-long chain
  // risks a StackOverflowError.
  // ===========================================================================================

  // Step 19: the longest string with no pairs. Nothing moves, so the answer is the input
  @Test
  @Timeout(value = 5, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void maxLengthWithoutPairsIsUnchanged() {
    String s = descendingRamp(100_000);
    assertThat(sut.smallestStringWithSwaps(s, List.of())).isEqualTo(s).hasSize(100_000);
  }

  // Step 20: a 10^5-long path, listed right to left, joins every index into one component, so
  //          the whole string sorts. This is the input that defeats bubble-style repetition and
  //          blows the stack of a recursive DFS
  @Test
  @Timeout(value = 5, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void maxLengthPathSortsTheWholeString() {
    String s = descendingRamp(100_000);
    List<List<Integer>> pairs = new ArrayList<>();
    for (int i = 0; i + 1 < 100_000; i++) {
      pairs.add(List.of(i + 1, i));
    }
    assertThat(sut.smallestStringWithSwaps(s, pairs)).isEqualTo(sorted(s)).hasSize(100_000);
  }

  // Step 21: a star centered on index 0. Naive union-find (no path compression, no union by
  //          size) links the root of 0 under i on every pair, growing a parent chain that find(0)
  //          walks again each time, about 5 * 10^9 steps in total
  @Test
  @Timeout(value = 5, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void maxLengthStarSortsTheWholeString() {
    String s = descendingRamp(100_000);
    List<List<Integer>> pairs = new ArrayList<>();
    for (int i = 1; i < 100_000; i++) {
      pairs.add(List.of(0, i));
    }
    assertThat(sut.smallestStringWithSwaps(s, pairs)).isEqualTo(sorted(s)).hasSize(100_000);
  }

  // Step 22: 50,000 two-element components, each listed twice for exactly 10^5 pairs. Index i
  //          pairs with i + 50,000, so the smaller of each two letters goes to the first half.
  //          Collecting letters per pair instead of per index puts each one in its bucket four
  //          times and returns a string of the wrong length
  @Test
  @Timeout(value = 5, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void maxPairsManySmallComponentsSortIndependently() {
    int n = 100_000;
    int half = n / 2;
    String s = descendingRamp(n);
    List<List<Integer>> pairs = new ArrayList<>();
    for (int round = 0; round < 2; round++) {
      for (int i = 0; i < half; i++) {
        pairs.add(List.of(i, i + half));
      }
    }
    char[] expected = s.toCharArray();
    for (int i = 0; i < half; i++) {
      expected[i] = (char) Math.min(s.charAt(i), s.charAt(i + half));
      expected[i + half] = (char) Math.max(s.charAt(i), s.charAt(i + half));
    }
    assertThat(sut.smallestStringWithSwaps(s, pairs))
        .isEqualTo(new String(expected))
        .startsWith("xwvutsrq");
  }

  // ===========================================================================================
  // Hygiene (Step 23).
  // ===========================================================================================

  // Step 23: one instance answers inputs of different sizes, largest in the middle. A parent
  //          array or visited set cached on the instance and sized by the first call either
  //          overflows on the larger call or leaks components into the smaller one after it
  @Test
  void oneInstanceAnswersManyInputs() {
    assertThat(sut.smallestStringWithSwaps("ba", List.of(List.of(0, 1)))).isEqualTo("ab");
    assertThat(sut.smallestStringWithSwaps(
            "dcab", List.of(List.of(0, 3), List.of(1, 2), List.of(0, 2))))
        .isEqualTo("abcd");
    assertThat(sut.smallestStringWithSwaps("cba", List.of())).isEqualTo("cba");
    assertThat(sut.smallestStringWithSwaps("dcab", List.of(List.of(0, 3), List.of(1, 2))))
        .isEqualTo("bacd");
  }

  private static String descendingRamp(int n) {
    StringBuilder sb = new StringBuilder(n);
    for (int i = 0; i < n; i++) {
      sb.append((char) ('z' - i % 26));
    }
    return sb.toString();
  }

  private static String sorted(String s) {
    char[] chars = s.toCharArray();
    Arrays.sort(chars);
    return new String(chars);
  }
}
