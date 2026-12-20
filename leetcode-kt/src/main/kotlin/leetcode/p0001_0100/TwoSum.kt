package leetcode.p0001_0100

/** [1. Two Sum](https://leetcode.com/problems/two-sum/) */
class TwoSum {
    fun twoSum(
        nums: IntArray,
        target: Int,
    ): IntArray {
        val numToIndex: MutableMap<Int, Int> = mutableMapOf()
        for ((i, num) in nums.withIndex()) {
            if (numToIndex.containsKey(target - num)) {
                return intArrayOf(numToIndex[target - num] ?: 0, i)
            }
            numToIndex.put(num, i)
        }
        return intArrayOf(0, 0)
    }
}
