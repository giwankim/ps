package leetcode.p0101_0200

/** [200. Number of Islands](https://leetcode.com/problems/number-of-islands/) */
class NumberOfIslands {
    fun numIslands(grid: Array<CharArray>): Int {
        fun dfs(
            i: Int,
            j: Int,
        ) {
            when {
                (i < 0) ||
                    (i >= grid.size) ||
                    (j < 0) ||
                    (j >= grid[i].size) ||
                    (grid[i][j] == '0') -> return
            }
            grid[i][j] = '0'
            dfs(i, j + 1)
            dfs(i, j - 1)
            dfs(i + 1, j)
            dfs(i - 1, j)
        }

        var count = 0
        for (i in grid.indices) {
            for (j in grid[i].indices) {
                if (grid[i][j] == '1') {
                    dfs(i, j)
                    count += 1
                }
            }
        }
        return count
    }
}
