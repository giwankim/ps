package leetcode.p1201_1300;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Queue;

/**
 * <a href="https://leetcode.com/problems/smallest-string-with-swaps/">1202. Smallest String With
 * Swaps</a>
 */
@SuppressWarnings("unchecked")
public class SmallestStringWithSwaps {
  /**
   * @implNote Time {@code O(n log n + p)} to build the swap graph, BFS every connected component
   *     once, and sort each component's indices and characters, auxiliary space {@code O(n + p)}
   *     for the adjacency lists, {@code visited}, the BFS queue, and the answer buffer, where
   *     {@code n = s.length()} and {@code p = pairs.size()}.
   */
  public String smallestStringWithSwaps(String s, List<List<Integer>> pairs) {
    int n = s.length();
    List<Integer>[] g = new List[n];
    for (int i = 0; i < n; i++) {
      g[i] = new ArrayList<>();
    }
    for (List<Integer> pair : pairs) {
      int a = pair.getFirst();
      int b = pair.getLast();
      g[a].add(b);
      g[b].add(a);
    }

    char[] ans = new char[n];
    boolean[] visited = new boolean[n];
    for (int i = 0; i < n; i++) {
      if (visited[i]) {
        continue;
      }
      // find the connected component
      List<Integer> component = new ArrayList<>();
      Queue<Integer> q = new ArrayDeque<>();
      q.offer(i);
      visited[i] = true;
      while (!q.isEmpty()) {
        int curr = q.poll();
        component.add(curr);
        for (int next : g[curr]) {
          if (visited[next]) {
            continue;
          }
          q.offer(next);
          visited[next] = true;
        }
      }
      // sort the characters in the component and put them back to the answer
      int m = component.size();
      char[] chars = new char[m];
      for (int j = 0; j < m; j++) {
        chars[j] = s.charAt(component.get(j));
      }
      Arrays.sort(chars);
      component.sort(null);
      for (int j = 0; j < m; j++) {
        ans[component.get(j)] = chars[j];
      }
    }

    return String.valueOf(ans);
  }
}
