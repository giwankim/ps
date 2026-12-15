package leetcode.p1901_2000;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

class FindAllGroupsOfFarmlandTest {
  static final int MAX = 300;

  FindAllGroupsOfFarmland sut = new FindAllGroupsOfFarmland();

  // The answer may come back in any order, so every assertion sorts the returned groups
  // lexicographically first and the expected groups are written in that sorted order.

  // ===========================================================================================
  // The floor and the shape of one group (Steps 1-5).
  // ===========================================================================================

  // Step 1: the smallest grid the constraints permit, 1 <= m, n. A single farmland hectare is its
  //         own top left and its own bottom right corner, so all four coordinates are 0
  @Test
  void singleFarmlandCellIsItsOwnTopLeftAndBottomRight() {
    int[][] land = {{1}};
    assertThat(sorted(sut.findFarmland(land))).isDeepEqualTo(new int[][] {{0, 0, 0, 0}});
  }

  // Step 2: no farmland at all means an empty array, never null and never a placeholder group
  @Test
  void allForestReturnsEmptyArray() {
    int[][] land = {{0, 0, 0}, {0, 0, 0}};
    assertThat(sut.findFarmland(land)).isEmpty();
  }

  // Step 3: three hectares side by side are one group, reported once. A scan that calls a cell a
  //         top left corner whenever the cell above it is not farmland, and forgets the cell to
  //         its left, reports three groups here
  @Test
  void horizontalStripIsOneGroup() {
    int[][] land = {{1, 1, 1}};
    assertThat(sorted(sut.findFarmland(land))).isDeepEqualTo(new int[][] {{0, 0, 0, 2}});
  }

  // Step 4: the mirror of Step 3. A scan that checks only the left neighbor and forgets the cell
  //         above reports three groups here
  @Test
  void verticalStripIsOneGroup() {
    int[][] land = {{1}, {1}, {1}};
    assertThat(sorted(sut.findFarmland(land))).isDeepEqualTo(new int[][] {{0, 0, 2, 0}});
  }

  // Step 5: a 2 x 3 group away from the origin in a non-square grid. The layout is row first,
  //         then column, for both corners. A solution that writes column before row answers
  //         2, 1, 4, 2 and no symmetric input can tell the difference
  @Test
  void offsetGroupReportsRowBeforeColumn() {
    int[][] land = {
      {0, 0, 0, 0, 0},
      {0, 0, 1, 1, 1},
      {0, 0, 1, 1, 1}
    };
    assertThat(sorted(sut.findFarmland(land))).isDeepEqualTo(new int[][] {{1, 2, 2, 4}});
  }

  // ===========================================================================================
  // Several groups and what separates them (Steps 6-11).
  // ===========================================================================================

  // Step 6: one forest hectare is enough to separate two groups in the same row
  @Test
  void forestColumnSeparatesTwoGroups() {
    int[][] land = {{1, 0, 1}};
    assertThat(sorted(sut.findFarmland(land)))
        .isDeepEqualTo(new int[][] {{0, 0, 0, 0}, {0, 2, 0, 2}});
  }

  // Step 7: the mirror of Step 6, separation in the same column
  @Test
  void forestRowSeparatesTwoGroups() {
    int[][] land = {{1}, {0}, {1}};
    assertThat(sorted(sut.findFarmland(land)))
        .isDeepEqualTo(new int[][] {{0, 0, 0, 0}, {2, 0, 2, 0}});
  }

  // Step 8: adjacency is four-directional, so hectares that touch only at a corner are different
  //         groups. A flood fill over eight directions merges them into one group 0, 0, 1, 1
  @Test
  void diagonalNeighborsAreSeparateGroups() {
    int[][] land = {{1, 0}, {0, 1}};
    assertThat(sorted(sut.findFarmland(land)))
        .isDeepEqualTo(new int[][] {{0, 0, 0, 0}, {1, 1, 1, 1}});
  }

  // Step 9: the mirror of Step 8 along the other diagonal, which a fill that adds only the
  //         down-right diagonal still gets right in Step 8
  @Test
  void antiDiagonalNeighborsAreSeparateGroups() {
    int[][] land = {{0, 1}, {1, 0}};
    assertThat(sorted(sut.findFarmland(land)))
        .isDeepEqualTo(new int[][] {{0, 1, 0, 1}, {1, 0, 1, 0}});
  }

  // Step 10: groups of different shapes sharing rows. A 3 x 1 strip, a 2 x 2 block and a lone
  //          hectare in the last cell of the grid, where extending right or down must stop at
  //          the border instead of reading past it
  @Test
  void groupsOfDifferentShapesIncludingTheLastCell() {
    int[][] land = {
      {1, 0, 1, 1},
      {1, 0, 1, 1},
      {1, 0, 0, 0},
      {0, 0, 0, 1}
    };
    assertThat(sorted(sut.findFarmland(land)))
        .isDeepEqualTo(new int[][] {{0, 0, 2, 0}, {0, 2, 1, 3}, {3, 3, 3, 3}});
  }

  // Step 11: a checkerboard is the densest legal layout, every farmland hectare is its own group.
  //          Five groups here, and an eight-directional fill collapses them all into 0, 0, 2, 2
  @Test
  void checkerboardMakesEveryFarmlandCellItsOwnGroup() {
    int[][] land = {
      {1, 0, 1},
      {0, 1, 0},
      {1, 0, 1}
    };
    assertThat(sorted(sut.findFarmland(land)))
        .isDeepEqualTo(
            new int[][] {{0, 0, 0, 0}, {0, 2, 0, 2}, {1, 1, 1, 1}, {2, 0, 2, 0}, {2, 2, 2, 2}});
  }

  // ===========================================================================================
  // The official examples (Steps 12-14).
  // ===========================================================================================

  // Step 12: the lone hectare touches the 2 x 2 block only at a corner, so they stay two groups
  @Test
  void leetCodeExample1() {
    int[][] land = {{1, 0, 0}, {0, 1, 1}, {0, 1, 1}};
    assertThat(sorted(sut.findFarmland(land)))
        .isDeepEqualTo(new int[][] {{0, 0, 0, 0}, {1, 1, 2, 2}});
  }

  // Step 13: the whole grid is one group, bounded on every side by the border rather than forest
  @Test
  void leetCodeExample2() {
    int[][] land = {{1, 1}, {1, 1}};
    assertThat(sorted(sut.findFarmland(land))).isDeepEqualTo(new int[][] {{0, 0, 1, 1}});
  }

  // Step 14: the smallest grid with no farmland returns an empty array
  @Test
  void leetCodeExample3() {
    int[][] land = {{0}};
    assertThat(sut.findFarmland(land)).isEmpty();
  }

  // ===========================================================================================
  // Constraint bounds (Steps 15-18). The grid is at most 300 x 300, 90,000 hectares, so one pass
  // over the cells finishes in milliseconds. The timeouts catch work that is quadratic in the
  // cell count, such as checking every cell against every group found so far.
  // ===========================================================================================

  // Step 15: the largest grid, all farmland, is one group spanning it. A recursive flood fill
  //          goes 90,000 calls deep on this input
  @Test
  @Timeout(value = 5, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void maxGridAllFarmlandIsOneGroup() {
    int[][] land = new int[MAX][MAX];
    for (int[] row : land) {
      Arrays.fill(row, 1);
    }
    assertThat(sorted(sut.findFarmland(land)))
        .isDeepEqualTo(new int[][] {{0, 0, MAX - 1, MAX - 1}});
  }

  // Step 16: the largest checkerboard holds the most groups possible, 45,000 of them. Testing
  //          each of the 90,000 cells against a list of the groups found so far costs about
  //          4 * 10^9 containment checks
  @Test
  @Timeout(value = 5, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void maxGridCheckerboardHas45000SingleCellGroups() {
    int[][] land = new int[MAX][MAX];
    int[][] expected = new int[MAX * MAX / 2][];
    int count = 0;
    for (int r = 0; r < MAX; r++) {
      for (int c = 0; c < MAX; c++) {
        if ((r + c) % 2 == 0) {
          land[r][c] = 1;
          expected[count++] = new int[] {r, c, r, c};
        }
      }
    }
    assertThat(sorted(sut.findFarmland(land)))
        .isDeepEqualTo(sorted(expected))
        .hasDimensions(45_000, 4);
  }

  // Step 17: every even row is farmland from border to border, 150 groups each 1 x 300
  @Test
  @Timeout(value = 5, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void maxGridRowStripesAreFullWidthGroups() {
    int[][] land = new int[MAX][MAX];
    int[][] expected = new int[MAX / 2][];
    for (int r = 0; r < MAX; r += 2) {
      Arrays.fill(land[r], 1);
      expected[r / 2] = new int[] {r, 0, r, MAX - 1};
    }
    assertThat(sorted(sut.findFarmland(land)))
        .isDeepEqualTo(sorted(expected))
        .hasDimensions(150, 4);
  }

  // Step 18: the mirror of Step 17, every even column is a 300 x 1 group
  @Test
  @Timeout(value = 5, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void maxGridColumnStripesAreFullHeightGroups() {
    int[][] land = new int[MAX][MAX];
    int[][] expected = new int[MAX / 2][];
    for (int c = 0; c < MAX; c += 2) {
      for (int r = 0; r < MAX; r++) {
        land[r][c] = 1;
      }
      expected[c / 2] = new int[] {0, c, MAX - 1, c};
    }
    assertThat(sorted(sut.findFarmland(land)))
        .isDeepEqualTo(sorted(expected))
        .hasDimensions(150, 4);
  }

  // ===========================================================================================
  // Hygiene (Step 19).
  // ===========================================================================================

  // Step 19: one instance answers grids of different sizes, the largest in the middle. A visited
  //          table or a result list kept on the instance leaks groups from one call into the next
  @Test
  void oneInstanceAnswersManyInputs() {
    assertThat(sorted(sut.findFarmland(new int[][] {{1, 0, 1}}))).isDeepEqualTo(new int[][] {
      {0, 0, 0, 0}, {0, 2, 0, 2}
    });
    assertThat(sorted(sut.findFarmland(new int[][] {
          {1, 0, 1, 1},
          {1, 0, 1, 1},
          {1, 0, 0, 0},
          {0, 0, 0, 1}
        })))
        .isDeepEqualTo(new int[][] {{0, 0, 2, 0}, {0, 2, 1, 3}, {3, 3, 3, 3}});
    assertThat(sut.findFarmland(new int[][] {{0}})).isEmpty();
    assertThat(sorted(sut.findFarmland(new int[][] {{1, 1}, {1, 1}}))).isDeepEqualTo(new int[][] {
      {0, 0, 1, 1}
    });
  }

  private static int[][] sorted(int[][] groups) {
    int[][] copy = groups.clone();
    Arrays.sort(copy, (a, b) -> Arrays.compare(a, b));
    return copy;
  }
}
