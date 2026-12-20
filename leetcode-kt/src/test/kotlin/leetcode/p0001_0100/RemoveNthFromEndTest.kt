package leetcode.p0001_0100

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import leetcode.support.ListNode

class RemoveNthFromEndTest :
    FunSpec(
        {
            lateinit var sut: RemoveNthFromEnd

            beforeTest { sut = RemoveNthFromEnd() }

            context("remove nth from end") {
                test("remove last node, then empty list") {
                    val head = ListNode.of(1)
                    val expected = ListNode.of()
                    sut.removeNthFromEnd(head, 1) shouldBe expected
                }

                test("remove first node from length 2 list") {
                    val head = ListNode.of(1, 2)
                    val expected = ListNode.of(1)
                    sut.removeNthFromEnd(head, 1) shouldBe expected
                }

                test("remove second to last node") {
                    val head = ListNode.of(1, 2, 3, 4, 5)
                    val expected = ListNode.of(1, 2, 3, 5)
                    sut.removeNthFromEnd(head, 2) shouldBe expected
                }
            }
        },
    )
