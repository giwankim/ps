package leetcode.p1701_1800;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

class FindCenterOfStarGraphTest {
  FindCenterOfStarGraph sut = new FindCenterOfStarGraph();

  // ===========================================================================================
  // Where the center sits in the first two edges (Steps 1-4). The graph is the same every time,
  // node 1 joined to 2 and 3, and only the order inside each pair changes. Edges are undirected,
  // so all four layouts must agree.
  // ===========================================================================================

  // Step 1: the floor, n = 3, with the center written first in both edges. The center has only two
  //         edges here, so a solution that looks for a node with more than two finds none. One that
  //         returns the second endpoint of the first edge answers 2
  @Test
  void n3CenterFirstInBothEdges() {
    assertThat(sut.findCenter(new int[][] {{1, 2}, {1, 3}})).isEqualTo(1);
  }

  // Step 2: the mirror of Step 1. Returning the first endpoint of the first edge answers 2, and
  //         counting only first endpoints never sees node 1 at all
  @Test
  void n3CenterSecondInBothEdges() {
    assertThat(sut.findCenter(new int[][] {{2, 1}, {3, 1}})).isEqualTo(1);
  }

  // Step 3: the shared node changes columns. A solution that compares first with first and second
  //         with second finds no match between these two edges
  @Test
  void n3CenterSecondThenFirst() {
    assertThat(sut.findCenter(new int[][] {{2, 1}, {1, 3}})).isEqualTo(1);
  }

  // Step 4: the other diagonal. A solution that checks only whether the two first endpoints match,
  //         and otherwise falls back to the second endpoint of the first edge, passes Steps 1-3 and
  //         answers 2 here
  @Test
  void n3CenterFirstThenSecond() {
    assertThat(sut.findCenter(new int[][] {{1, 2}, {3, 1}})).isEqualTo(1);
  }

  // ===========================================================================================
  // Which label the center has, and how many edges (Steps 5-9).
  // ===========================================================================================

  // Step 5: the center is not always node 1. Returning 1, or the smallest label, passes Steps 1-4
  //         and answers 1 here
  @Test
  void centerIsTheMiddleLabel() {
    assertThat(sut.findCenter(new int[][] {{3, 2}, {2, 1}})).isEqualTo(2);
  }

  // Step 6: the center is node n. Labels run from 1 to n while there are only n - 1 edges, so a
  //         search over labels up to edges.length never tries 3, and a degree array of size n
  //         without a shift by one goes out of bounds
  @Test
  void centerIsTheLargestLabel() {
    assertThat(sut.findCenter(new int[][] {{3, 1}, {2, 3}})).isEqualTo(3);
  }

  // Step 7: an even n gives the center an odd number of edges, three here. Every node then has odd
  //         degree, so parity tricks break: XOR of all endpoints with 1 to n leaves 0, and a set
  //         that toggles each label ends up holding all four. A search for the label that appears
  //         exactly twice also finds none
  @Test
  void n4CenterHasOddDegree() {
    assertThat(sut.findCenter(new int[][] {{3, 1}, {4, 3}, {2, 3}})).isEqualTo(3);
  }

  // Step 8: the center alternates columns in a larger star, and the leaves come in no order. The
  //         pairs have no direction, so a "town judge" count that expects all n - 1 appearances in
  //         one column finds only 2 on the left and 3 on the right
  @Test
  void centerAlternatesColumnsAmongUnorderedLeaves() {
    assertThat(sut.findCenter(new int[][] {{4, 6}, {2, 4}, {4, 1}, {5, 4}, {3, 4}}))
        .isEqualTo(4);
  }

  // Step 9: labels and degrees above 127, where boxed Integer objects are no longer cached.
  //         Comparing two of them with == instead of equals works on every smaller case and finds
  //         no center here, whether it compares labels or a degree with n - 1
  @Test
  void n200LabelsBeyondTheIntegerCache() {
    assertThat(sut.findCenter(star(200, 150))).isEqualTo(150);
  }

  // ===========================================================================================
  // The official examples (Steps 10-11).
  // ===========================================================================================

  // Step 10: node 2 is second, then first, then second. Rules out reading a pair as an arrow from
  //          the center to a leaf, which answers 1
  @Test
  void leetCodeExample1() {
    assertThat(sut.findCenter(new int[][] {{1, 2}, {2, 3}, {4, 2}})).isEqualTo(2);
  }

  // Step 11: the first two edges share node 1 on the diagonal of Step 4. Rules out the reading in
  //          which consecutive edges form a path 1-2, 5-1, which answers 2 or 5
  @Test
  void leetCodeExample2() {
    assertThat(sut.findCenter(new int[][] {{1, 2}, {5, 1}, {1, 3}, {1, 4}})).isEqualTo(1);
  }

  // ===========================================================================================
  // The constraint bounds, n = 10^5 (Steps 12-14). Counting degrees in O(n), or reading two edges
  // in O(1), finishes in milliseconds. Rescanning every edge for every candidate label is O(n^2),
  // up to 10^10 checks and several seconds, and an n by n adjacency matrix needs about 10 GB.
  // ===========================================================================================

  // Step 12: the smallest label at the largest n. An adjacency matrix runs out of memory
  @Test
  @Timeout(value = 2, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void maxNWithTheSmallestCenter() {
    assertThat(sut.findCenter(star(100_000, 1))).isEqualTo(1);
  }

  // Step 13: the largest label at the largest n. A rescan that tries labels in ascending order
  //          reaches the center last, so it pays for all 10^10 checks. The endpoints add up to
  //          about 1.5 * 10^10, so solving for the center from that sum in an int wraps and answers
  //          14098
  @Test
  @Timeout(value = 2, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void maxNWithTheLargestCenter() {
    assertThat(sut.findCenter(star(100_000, 100_000))).isEqualTo(100_000);
  }

  // Step 14: a center in the middle of the range, so scanning labels from either end is equally
  //          slow. The wrapped int sum of Step 13 answers 7049 here
  @Test
  @Timeout(value = 2, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void maxNWithAMiddleCenter() {
    assertThat(sut.findCenter(star(100_000, 50_000))).isEqualTo(50_000);
  }

  // ===========================================================================================
  // Hygiene (Step 15).
  // ===========================================================================================

  // Step 15: one instance, several graphs, largest in the middle. Degree counts kept in a field
  //          still hold the 999 edges of node 777 when the smaller graphs arrive
  @Test
  void oneInstanceAnswersSeveralInputs() {
    assertThat(sut.findCenter(new int[][] {{2, 1}, {2, 3}})).isEqualTo(2);
    assertThat(sut.findCenter(star(1_000, 777))).isEqualTo(777);
    assertThat(sut.findCenter(new int[][] {{4, 1}, {2, 4}, {3, 4}})).isEqualTo(4);
    assertThat(sut.findCenter(new int[][] {{1, 3}, {1, 2}})).isEqualTo(1);
  }

  /**
   * Star on nodes 1 to n, leaves ascending, with the center first in even rows and second in odd.
   */
  private static int[][] star(int n, int center) {
    int[][] edges = new int[n - 1][];
    int i = 0;
    for (int leaf = 1; leaf <= n; leaf++) {
      if (leaf == center) {
        continue;
      }
      edges[i] = i % 2 == 0 ? new int[] {center, leaf} : new int[] {leaf, center};
      i++;
    }
    return edges;
  }
}
