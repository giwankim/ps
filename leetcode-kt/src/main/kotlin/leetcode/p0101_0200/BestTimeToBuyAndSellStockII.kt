package leetcode.p0101_0200

/** [122. Best Time to Buy and Sell Stock II](https://leetcode.com/problems/best-time-to-buy-and-sell-stock-ii/) */
class BestTimeToBuyAndSellStockII {
    fun maxProfit(prices: IntArray): Int {
        var result = 0
        for (i in 1 until prices.size) {
            val diff = prices[i] - prices[i - 1]
            if (diff > 0) {
                result += diff
            }
        }
        return result
    }
}
