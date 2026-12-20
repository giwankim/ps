package leetcode.p0001_0100

import leetcode.support.ListNode

/** [19. Remove Nth Node From End of List](https://leetcode.com/problems/remove-nth-node-from-end-of-list/) */
class RemoveNthFromEnd {
    fun removeNthFromEnd(
        head: ListNode?,
        n: Int,
    ): ListNode? {
        var dummy = ListNode(-1).apply { next = head }

        var fast = dummy
        repeat(n) { fast = fast.next!! }

        var slow = dummy
        while (fast.next != null) {
            fast = fast.next!!
            slow = slow.next!!
        }

        slow.next = slow.next?.next
        return dummy.next
    }
}
