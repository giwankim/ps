package leetcode.p0201_0300

import leetcode.support.ListNode
import java.util.Deque
import java.util.LinkedList

/** [234. Palindrome Linked List](https://leetcode.com/problems/palindrome-linked-list/) */
class PalindromeLinkedList {
    fun isPalindrome(head: ListNode?): Boolean {
        val deque: Deque<Int> = LinkedList()
        var node = head
        while (node != null) {
            deque.add(node.`val`)
            node = node.next
        }
        while (deque.size > 1) {
            if (deque.pollFirst() != deque.pollLast()) {
                return false
            }
        }
        return true
    }
}
