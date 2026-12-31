package leetcode.p1701_1800;

/**
 * <a href="https://leetcode.com/problems/find-center-of-star-graph/">1791. Find Center of Star
 * Graph</a>
 */
public class FindCenterOfStarGraph {
  /**
   * @implNote Time {@code O(1)}, space {@code O(1)}: every edge contains the center, so it is the
   *     one node that the first two edges share.
   */
  public int findCenter(int[][] edges) {
    if (edges[0][0] == edges[1][0] || edges[0][0] == edges[1][1]) {
      return edges[0][0];
    }
    return edges[0][1];
  }
}
