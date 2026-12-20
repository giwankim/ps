package leetcode.p1101_1200

/** [1109. Corporate Flight Bookings](https://leetcode.com/problems/corporate-flight-bookings/) */
class CorporateFlightBookings {
    fun corpFlightBookings(
        bookings: Array<IntArray>,
        n: Int,
    ): IntArray {
        val result = IntArray(n)
        for ((first, last, seats) in bookings) {
            result[first - 1] += seats
            if (last < n) {
                result[last] -= seats
            }
        }
        for (i in 1 until result.size) {
            result[i] += result[i - 1]
        }
        return result
    }
}
