package leetcode.p2001_2100;

/**
 * <a href="https://leetcode.com/problems/process-restricted-friend-requests/">2076. Process
 * Restricted Friend Requests</a>
 */
public class ProcessRestrictedFriendRequests {
  private int[] parent;
  private int[] rank;

  /**
   * @implNote Time {@code O(n + m * r * a(n))}: each request scans every restriction and resolves
   *     both of its endpoints with a union-find lookup. Auxiliary space {@code O(n)} for the
   *     {@code parent} and {@code rank} arrays, where {@code m = requests.length}, {@code r =
   *     restrictions.length}, and {@code a} is the inverse Ackermann function from union by rank
   *     with path compression.
   */
  public boolean[] friendRequests(int n, int[][] restrictions, int[][] requests) {
    parent = new int[n];
    for (int i = 0; i < n; i++) {
      parent[i] = i;
    }
    rank = new int[n];

    int m = requests.length;
    boolean[] res = new boolean[m];
    for (int i = 0; i < m; i++) {
      int ru = find(requests[i][0]);
      int rv = find(requests[i][1]);
      if (ru == rv) {
        res[i] = true;
        continue;
      }

      boolean canBeFriends = true;
      for (int[] restriction : restrictions) {
        int rx = find(restriction[0]);
        int ry = find(restriction[1]);
        if ((ru == rx && rv == ry) || (rv == rx && ru == ry)) {
          canBeFriends = false;
          break;
        }
      }
      if (canBeFriends) {
        res[i] = true;
        union(ru, rv);
      } else {
        res[i] = false;
      }
    }
    return res;
  }

  private int find(int x) {
    if (parent[x] == x) {
      return x;
    }
    parent[x] = find(parent[x]);
    return parent[x];
  }

  private void union(int x, int y) {
    int rx = find(x);
    int ry = find(y);
    if (rx == ry) {
      return;
    }
    if (rank[rx] < rank[ry]) {
      parent[rx] = ry;
    } else if (rank[rx] > rank[ry]) {
      parent[ry] = rx;
    } else {
      parent[rx] = ry;
      rank[ry]++;
    }
  }
}
