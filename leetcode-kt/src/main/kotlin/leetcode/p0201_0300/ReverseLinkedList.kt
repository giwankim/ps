package leetcode.p0201_0300

import leetcode.support.ListNode

/** [206. Reverse Linked List](https://leetcode.com/problems/reverse-linked-list/) */
class ReverseLinkedList {
    fun reverseList(head: ListNode?): ListNode? {
        var node: ListNode? = head
        var prev: ListNode? = null
        while (node != null) {
            val next = node.next
            node.next = prev
            prev = node
            node = next
        }
        return prev
    }
}
