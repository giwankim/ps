package leetcode.p1901_2000;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;

/**
 * <a href="https://leetcode.com/problems/find-all-groups-of-farmland/">1992. Find All Groups of
 * Farmland</a>
 */
public class FindAllGroupsOfFarmland {
  private int n, m;
  private boolean[][] vis;

  /**
   * @implNote Time {@code O(n * m)} since the scan visits every cell once and the BFS enqueues each
   *     farmland cell at most once, auxiliary space {@code O(n * m)} for {@code vis} plus an
   *     {@code O(min(n, m))} queue because the down/right expansion keeps the frontier on one
   *     anti-diagonal of a rectangle, where {@code n = land.length} and {@code m = land[0].length}.
   */
  public int[][] findFarmland(int[][] land) {
    n = land.length;
    m = land[0].length;
    vis = new boolean[n][m];
    List<int[]> ans = new ArrayList<>();
    for (int i = 0; i < n; i++) {
      for (int j = 0; j < m; j++) {
        if (land[i][j] == 0 || vis[i][j]) {
          continue;
        }
        int[] bfs = bfs(land, i, j);
        ans.add(bfs);
      }
    }
    return ans.toArray(new int[0][]);
  }

  private int[] bfs(int[][] land, int i, int j) {
    int[] res = {n, m, 0, 0};
    Queue<int[]> q = new ArrayDeque<>();
    q.offer(new int[] {i, j});
    vis[i][j] = true;
    while (!q.isEmpty()) {
      int[] cur = q.poll();
      int x = cur[0];
      int y = cur[1];
      res[0] = Math.min(res[0], x);
      res[1] = Math.min(res[1], y);
      res[2] = Math.max(res[2], x);
      res[3] = Math.max(res[3], y);
      if (x + 1 < n && land[x + 1][y] == 1 && !vis[x + 1][y]) {
        q.offer(new int[] {x + 1, y});
        vis[x + 1][y] = true;
      }
      if (y + 1 < m && land[x][y + 1] == 1 && !vis[x][y + 1]) {
        q.offer(new int[] {x, y + 1});
        vis[x][y + 1] = true;
      }
    }
    return res;
  }
}
