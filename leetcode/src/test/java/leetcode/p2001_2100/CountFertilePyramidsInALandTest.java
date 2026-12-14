package leetcode.p2001_2100;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.TimeUnit;
import java.util.function.IntBinaryOperator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

class CountFertilePyramidsInALandTest {
  CountFertilePyramidsInALand sut = new CountFertilePyramidsInALand();

  // Step 1: smallest valid input (1 <= m, n). "The number of cells in the set has to be greater
  //         than 1", so a lone fertile cell is not a plot. A solution that counts height 1 as a
  //         plot answers 2, one for each orientation
  @Test
  void singleFertileCellIsNotAPlot() {
    assertThat(sut.countPyramids(new int[][] {{1}})).isZero();
  }

  // Step 2: a height 2 plot needs two rows, so a single row holds none however fertile it is.
  //         A solution that counts any run of three fertile cells answers 1
  @Test
  void singleRowHoldsNoPlots() {
    assertThat(sut.countPyramids(new int[][] {{1, 1, 1}})).isZero();
  }

  // Step 3: the mirror of Step 2. Row k of a plot is 2k + 1 cells wide, so a single column cannot
  //         hold the three cells of a second row. A vertical run is not a plot either
  @Test
  void singleColumnHoldsNoPlots() {
    assertThat(sut.countPyramids(new int[][] {{1}, {1}, {1}})).isZero();
  }

  // ===========================================================================================
  // The smallest plot and what breaks it (Steps 4-9).
  // ===========================================================================================

  // Step 4: the smallest pyramid, an apex with the three cells centered under it
  @Test
  void apexOverThreeFertileCellsIsOnePyramid() {
    assertThat(sut.countPyramids(new int[][] {{0, 1, 0}, {1, 1, 1}})).isEqualTo(1);
  }

  // Step 5: the mirror of Step 4, with the apex at the bottom. A solution that counts upright
  //         pyramids only answers 0
  @Test
  void apexUnderThreeFertileCellsIsOneInversePyramid() {
    assertThat(sut.countPyramids(new int[][] {{1, 1, 1}, {0, 1, 0}})).isEqualTo(1);
  }

  // Step 6: "all cells must be fertile" - one barren corner in the base and the plot is gone
  @Test
  void barrenRightCornerOfTheBaseBreaksThePyramid() {
    assertThat(sut.countPyramids(new int[][] {{0, 1, 0}, {1, 1, 0}})).isZero();
  }

  // Step 7: the mirror of Step 6. The base extends one cell to each side of the apex column, and
  //         both sides are checked
  @Test
  void barrenLeftCornerOfTheBaseBreaksThePyramid() {
    assertThat(sut.countPyramids(new int[][] {{0, 1, 0}, {0, 1, 1}})).isZero();
  }

  // Step 8: the apex is part of the plot, so a fertile base under a barren apex counts nothing
  @Test
  void barrenApexOverFertileBaseIsNotAPyramid() {
    assertThat(sut.countPyramids(new int[][] {{0, 0, 0}, {1, 1, 1}})).isZero();
  }

  // Step 9: both corners of the base are fertile but the cell straight under the apex is barren.
  //         The recurrence height = min(lower left, lower right) + 1 reads only the two diagonal
  //         neighbors, never the cell between them, and answers 1
  @Test
  void barrenCellStraightUnderTheApexBreaksThePyramid() {
    assertThat(sut.countPyramids(new int[][] {{0, 1, 0}, {1, 0, 1}})).isZero();
  }

  // ===========================================================================================
  // Grid edges and orientation (Steps 10-11).
  // ===========================================================================================

  // Step 10: "All cells outside the grid are considered barren". Every apex in a 2 x 2 grid would
  //          need a base that pokes out of the grid by one column. A solution that clips the base
  //          to the grid instead of rejecting it answers 4
  @Test
  void baseThatLeavesTheGridIsNotAPlot() {
    assertThat(sut.countPyramids(new int[][] {{1, 1}, {1, 1}})).isZero();
  }

  // Step 11: Step 4 turned on its side. Plots widen downward or upward, never sideways, so this
  //          is nothing. A solution that also scans the transposed grid answers 1
  @Test
  void sidewaysTriangleIsNotAPlot() {
    assertThat(sut.countPyramids(new int[][] {{1, 0}, {1, 1}, {1, 0}})).isZero();
  }

  // ===========================================================================================
  // Taller plots (Steps 12-18).
  //
  // An apex that supports height h is the apex of h - 1 plots, one for each height from 2 to h.
  // ===========================================================================================

  // Step 12: the top cell supports height 3 and counts twice, as height 2 and as height 3. Each of
  //          the three middle cells tops a height 2 pyramid, and the middle row is also the base
  //          of 1 inverse pyramid: 2 + 3 + 1 = 6. A solution that counts each apex once answers 5
  @Test
  void apexOfHeightThreeCountsOncePerHeight() {
    int[][] grid = {
      {0, 0, 1, 0, 0},
      {0, 1, 1, 1, 0},
      {1, 1, 1, 1, 1}
    };
    assertThat(sut.countPyramids(grid)).isEqualTo(6);
  }

  // Step 13: Step 12 upside down gives the same 6, now as 5 inverse pyramids and 1 pyramid.
  //          A solution that doubles the upright count instead of counting each orientation
  //          answers 2 here and 10 in Step 12
  @Test
  void invertedApexOfHeightThreeCountsOncePerHeight() {
    int[][] grid = {
      {1, 1, 1, 1, 1},
      {0, 1, 1, 1, 0},
      {0, 0, 1, 0, 0}
    };
    assertThat(sut.countPyramids(grid)).isEqualTo(6);
  }

  // Step 14: Step 12 with the center of the middle row barren. Nothing can be built on the top
  //          cell any more, and only the two outer middle cells still top a height 2 pyramid.
  //          The diagonal-only recurrence of Step 9 sees heights 2 and 2 under the top cell,
  //          awards it height 3, and answers 5
  @Test
  void barrenCellInsideTheTallPyramidRemovesEveryPlotThroughIt() {
    int[][] grid = {
      {0, 0, 1, 0, 0},
      {0, 1, 0, 1, 0},
      {1, 1, 1, 1, 1}
    };
    assertThat(sut.countPyramids(grid)).isEqualTo(2);
  }

  // Step 15: Step 12 with one corner of the bottom row barren. Height 3 is lost but height 2 on
  //          the same apex survives, and so do the middle and right height 2 pyramids below it:
  //          3 pyramids + 1 inverse. Losing the tallest plot must not discard the shorter ones
  @Test
  void barrenBottomCornerCostsOnlyThePlotsThatReachIt() {
    int[][] grid = {
      {0, 0, 1, 0, 0},
      {0, 1, 1, 1, 0},
      {0, 1, 1, 1, 1}
    };
    assertThat(sut.countPyramids(grid)).isEqualTo(4);
  }

  // Step 16: a plus sign holds a pyramid and an inverse pyramid that share their three-cell base.
  //          Plots are counted as sets of cells, and overlapping does not merge or cancel them
  @Test
  void pyramidAndInversePyramidMayShareACommonBase() {
    assertThat(sut.countPyramids(new int[][] {{0, 1, 0}, {1, 1, 1}, {0, 1, 0}})).isEqualTo(2);
  }

  // Step 17: an hourglass, where the center cell is the apex of both a pyramid and an inverse
  //          pyramid. A solution that marks a cell as used once it is an apex answers 1
  @Test
  void oneCellCanBeTheApexOfBothOrientations() {
    assertThat(sut.countPyramids(new int[][] {{1, 1, 1}, {0, 1, 0}, {1, 1, 1}})).isEqualTo(2);
  }

  // Step 18: a fully fertile 3 x 5 grid. Upright: the center of the top row reaches height 3 for
  //          2 plots, its two neighbors and the three inner cells of the middle row reach height 2
  //          for 5 more. The inverse count is the same by symmetry: 7 + 7 = 14. Counting each
  //          apex once answers 12, and clipping bases at the grid edge answers 30
  @Test
  void fullyFertileGridCountsEveryApexAtEveryHeight() {
    assertThat(sut.countPyramids(filled(3, 5))).isEqualTo(14);
  }

  // ===========================================================================================
  // The official examples (Steps 19-21).
  // ===========================================================================================

  // Step 19: LeetCode Example 1 - two overlapping pyramids and no inverse ones, so the two
  //          orientations are counted separately. Doubling the upright count answers 4
  @Test
  void leetCodeExample1() {
    assertThat(sut.countPyramids(new int[][] {{0, 1, 1, 0}, {1, 1, 1, 1}})).isEqualTo(2);
  }

  // Step 20: LeetCode Example 2 - only the middle column can hold an apex, because the corner
  //          cells would need a base outside the grid. Clipping bases at the edge answers 6
  @Test
  void leetCodeExample2() {
    assertThat(sut.countPyramids(new int[][] {{1, 1, 1}, {1, 1, 1}})).isEqualTo(2);
  }

  // Step 21: LeetCode Example 3 - 7 pyramids and 6 inverse pyramids. Counting each apex once
  //          answers 12 and doubling the upright count answers 14
  @Test
  void leetCodeExample3() {
    int[][] grid = {
      {1, 1, 1, 1, 0},
      {1, 1, 1, 1, 1},
      {1, 1, 1, 1, 1},
      {0, 1, 0, 0, 1}
    };
    assertThat(sut.countPyramids(grid)).isEqualTo(13);
  }

  // ===========================================================================================
  // Constraint bounds (Steps 22-28): 1 <= m, n <= 1000 and m * n <= 10^5.
  //
  // On a fully fertile grid of 10^5 cells, re-scanning every candidate plot cell by cell costs
  // about 5 * 10^10 cell reads on the square grid and 8 * 10^10 on the tallest one, and cannot
  // finish. One pass per orientation that derives each apex height from the row before it is
  // O(m * n) and finishes in milliseconds. The largest answer is about 1.5 * 10^7, well inside
  // int.
  // ===========================================================================================

  // Step 22: the largest square grid, fully fertile
  @Test
  @Timeout(value = 5, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void fullyFertileSquareGridAtTheCellLimit() {
    assertThat(sut.countPyramids(filled(316, 316))).isEqualTo(13_047_956);
  }

  // Step 23: 224 x 446 is the shape that fits the tallest plot, height 223, into 10^5 cells
  @Test
  @Timeout(value = 5, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void fullyFertileGridShapedForTheTallestPlot() {
    assertThat(sut.countPyramids(filled(224, 446))).isEqualTo(14_785_792);
  }

  // Step 24: the most rows the constraints allow. Height is capped by the 100 columns here
  @Test
  @Timeout(value = 5, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void fullyFertileGridWithTheMostRows() {
    assertThat(sut.countPyramids(filled(1000, 100))).isEqualTo(4_816_700);
  }

  // Step 25: the mirror of Step 24, where height is capped by the 100 rows instead. The answer is
  //          not symmetric in m and n, so a solution that swaps the two dimensions fails one of
  //          these two steps or runs off the end of a row
  @Test
  @Timeout(value = 5, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void fullyFertileGridWithTheMostColumns() {
    assertThat(sut.countPyramids(filled(100, 1000))).isEqualTo(9_233_400);
  }

  // Step 26: two rows of 50,000 fertile cells, the widest grid that holds any plot at all. Every
  //          top cell but the two end ones tops a pyramid, and likewise for the bottom row
  @Test
  @Timeout(value = 5, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void twoLongRowsHoldOnePlotPerInnerCell() {
    assertThat(sut.countPyramids(filled(2, 50_000))).isEqualTo(99_996);
  }

  // Step 27: the mirror of Step 26 is Step 10 stretched to 50,000 rows - two columns are too
  //          narrow for any base
  @Test
  @Timeout(value = 5, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void twoLongColumnsHoldNoPlots() {
    assertThat(sut.countPyramids(filled(50_000, 2))).isZero();
  }

  // Step 28: a 250 x 400 grid with every seventh diagonal barren. The barren diagonals slant one
  //          way only, so the two orientations differ: 84,686 pyramids and 84,691 inverse ones.
  //          Doubling the upright count answers 169,372, and the diagonal-only recurrence of
  //          Step 9 answers 419,630
  @Test
  @Timeout(value = 5, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void barrenDiagonalsGiveTheTwoOrientationsDifferentCounts() {
    int[][] grid = grid(250, 400, (i, j) -> (i + j) % 7 == 0 ? 0 : 1);
    assertThat(sut.countPyramids(grid)).isEqualTo(169_377);
  }

  // ===========================================================================================
  // Hygiene (Step 29).
  // ===========================================================================================

  // Step 29: one instance answers grids of different shapes, largest in the middle. A height table
  //          kept on the instance and not reset or resized per call leaks the big grid's heights
  //          into the small ones that follow
  @Test
  @Timeout(value = 5, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void oneInstanceAnswersManyGrids() {
    assertThat(sut.countPyramids(new int[][] {{0, 1, 0}, {1, 1, 1}})).isEqualTo(1);
    assertThat(sut.countPyramids(filled(316, 316))).isEqualTo(13_047_956);
    assertThat(sut.countPyramids(new int[][] {{1}})).isZero();
    assertThat(sut.countPyramids(new int[][] {{0, 1, 1, 0}, {1, 1, 1, 1}})).isEqualTo(2);
    assertThat(sut.countPyramids(new int[][] {{1, 1, 1}, {0, 1, 0}})).isEqualTo(1);
  }

  private static int[][] filled(int m, int n) {
    return grid(m, n, (i, j) -> 1);
  }

  private static int[][] grid(int m, int n, IntBinaryOperator cell) {
    int[][] grid = new int[m][n];
    for (int i = 0; i < m; i++) {
      for (int j = 0; j < n; j++) {
        grid[i][j] = cell.applyAsInt(i, j);
      }
    }
    return grid;
  }
}
