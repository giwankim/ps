package leetcode.p1701_1800;

/**
 * <a href="https://leetcode.com/problems/find-center-of-star-graph/">1791. Find Center of Star
 * Graph</a>
 */
public class FindCenterOfStarGraph {
  /**
   * @implNote Time {@code O(n)} despite the nested loops: a leaf belongs to exactly one edge, so
   *     its scan breaks by the second edge at the latest, and only the center scans all {@code n -
   *     1} edges. Space {@code O(1)}, where {@code n = edges.length + 1} is the number of nodes.
   */
  public int findCenter(int[][] edges) {
    int n = edges.length + 1;
    for (int i = 1; i <= n; i++) {
      boolean found = true;
      for (int[] edge : edges) {
        if (i != edge[0] && i != edge[1]) {
          found = false;
          break;
        }
      }
      if (found) {
        return i;
      }
    }
    return -1;
  }
}
