package leetcode.p1701_1800;

/**
 * <a href="https://leetcode.com/problems/find-center-of-star-graph/">1791. Find Center of Star
 * Graph</a>
 */
public class FindCenterOfStarGraph {
  /**
   * @implNote Time {@code O(n)}: one pass over the edges counts degrees, and one scan over the
   *     labels finds the only node with more than one edge. Space {@code O(n)} for the {@code deg}
   *     array, where {@code n = edges.length + 1} is the number of nodes.
   */
  public int findCenter(int[][] edges) {
    int n = edges.length + 1;
    int[] deg = new int[n + 1];
    for (int[] edge : edges) {
      deg[edge[0]]++;
      deg[edge[1]]++;
    }
    for (int i = 1; i <= n; i++) {
      if (deg[i] > 1) {
        return i;
      }
    }
    return -1;
  }
}
