package leetcode.p2101_2200

/** [2104. Sum of Subarray Ranges](https://leetcode.com/problems/sum-of-subarray-ranges/) */
class SumOfSubarrayRanges {
  /** Time `O(n^2)`, auxiliary space `O(1)`, where `n = nums.size`. */
  fun subArrayRanges(nums: IntArray): Long {
    val n = nums.size
    var ans = 0L
    for (i in 0 until n) {
      var min = nums[i]
      var max = nums[i]
      for (j in i + 1 until n) {
        min = minOf(min, nums[j])
        max = maxOf(max, nums[j])
        ans += max - min
      }
    }
    return ans
  }
}
