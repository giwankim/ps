package leetcode.p0501_0600

/** [561. Array Partition](https://leetcode.com/problems/array-partition/) */
class ArrayPartitionSum {
    fun arrayPairSum(nums: IntArray): Int {
        nums.sort()
        var ans = 0
        for ((i, n) in nums.withIndex()) {
            if (i % 2 == 0) {
                ans += n
            }
        }
        return ans
    }
}
