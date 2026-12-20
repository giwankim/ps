package leetcode.p0101_0200

/** [121. Best Time to Buy and Sell Stock](https://leetcode.com/problems/best-time-to-buy-and-sell-stock/) */
class MaxProfit {
    fun maxProfit(prices: IntArray): Int {
        var maxProfit = 0
        var minPrice = Int.MAX_VALUE
        for (price in prices) {
            maxProfit = maxProfit.coerceAtLeast(price - minPrice)
            minPrice = minPrice.coerceAtMost(price)
        }
        return maxProfit
    }
}
