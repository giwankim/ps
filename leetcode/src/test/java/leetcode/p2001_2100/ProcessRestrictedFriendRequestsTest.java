package leetcode.p2001_2100;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

class ProcessRestrictedFriendRequestsTest {
  ProcessRestrictedFriendRequests sut = new ProcessRestrictedFriendRequests();

  // ===========================================================================================
  // A single request against a single restriction (Steps 1-5).
  // ===========================================================================================

  // Step 1: the constraint floor is n = 2 with no restrictions and one request. Nothing forbids
  //         anything, so the request succeeds. A solution that returns a fresh boolean array
  //         untouched answers false
  @Test
  void twoPeopleWithoutRestrictionsBecomeFriends() {
    assertThat(sut.friendRequests(2, new int[][] {}, new int[][] {{0, 1}})).containsExactly(true);
  }

  // Step 2: the same two people, now directly restricted. The only request names the restricted
  //         pair itself and fails. A solution that ignores restrictions answers true
  @Test
  void directlyRestrictedPairIsRejected() {
    assertThat(sut.friendRequests(2, new int[][] {{0, 1}}, new int[][] {{0, 1}}))
        .containsExactly(false);
  }

  // Step 3: restrictions are unordered pairs. Here the restriction is listed as 1 then 0 while
  //         the request asks for 0 then 1. A solver that only matches the restriction's first
  //         person against the request's first person answers true
  @Test
  void restrictionListedInReverseOrderStillBlocks() {
    assertThat(sut.friendRequests(2, new int[][] {{1, 0}}, new int[][] {{0, 1}}))
        .containsExactly(false);
  }

  // Step 4: the mirror of Step 3, with the request reversed instead of the restriction. The same
  //         one-directional solver answers true here as well
  @Test
  void requestListedInReverseOrderIsStillBlocked() {
    assertThat(sut.friendRequests(2, new int[][] {{0, 1}}, new int[][] {{1, 0}}))
        .containsExactly(false);
  }

  // Step 5: a restriction only forbids its own pair. Person 0 is restricted from person 1 but is
  //         free to befriend person 2. A solver that rejects any request whose endpoint appears
  //         in some restriction answers false
  @Test
  void restrictedPersonMayStillBefriendSomeoneElse() {
    assertThat(sut.friendRequests(3, new int[][] {{0, 1}}, new int[][] {{0, 2}}))
        .containsExactly(true);
  }

  // ===========================================================================================
  // Indirect friendship: a restriction binds whole groups (Steps 6-9).
  // ===========================================================================================

  // Step 6: 0 and 3 are restricted, and the requests build the chain 0--1--2 before asking for
  //         2--3. Accepting it would connect 0 to 3 through two intermediaries. A solver that
  //         only rejects the restricted pair itself answers [true, true, true], and so does one
  //         that looks no further than the direct friends of the two requesters
  @Test
  void restrictionBlocksAnIndirectLinkThroughAChain() {
    assertThat(sut.friendRequests(4, new int[][] {{0, 3}}, new int[][] {{0, 1}, {1, 2}, {2, 3}}))
        .containsExactly(true, true, false);
  }

  // Step 7: the restricted people need not be the requesters. Groups 0--1 and 2--3 form first,
  //         then 0 asks 3, and neither of them appears in the restriction between 1 and 2. A
  //         solver that only consults restrictions naming the two requesters answers
  //         [true, true, true]
  @Test
  void restrictionBetweenOtherGroupMembersBlocksTheRequesters() {
    assertThat(sut.friendRequests(4, new int[][] {{1, 2}}, new int[][] {{0, 1}, {2, 3}, {0, 3}}))
        .containsExactly(true, true, false);
  }

  // Step 8: a group inherits the restrictions of everyone it absorbs. groups after each request:
  //         0--2, then 1 is refused, then 1--3, then 2--3 would join 0 and 1. A union-find that
  //         keeps a restricted set per root, hangs the first root under the second, and forgets
  //         to merge the sets answers [true, false, true, true]
  @Test
  void mergedGroupKeepsTheRestrictionsOfTheAbsorbedSide() {
    assertThat(sut.friendRequests(
            4, new int[][] {{0, 1}}, new int[][] {{0, 2}, {1, 2}, {1, 3}, {2, 3}}))
        .containsExactly(true, false, true, false);
  }

  // Step 9: the mirror of Step 8 with every request reversed, so the opposite side is absorbed.
  //         The same stale-set solver with the other union direction, hanging the second root
  //         under the first, answers [true, false, true, true]
  @Test
  void mergedGroupKeepsTheRestrictionsWhicheverSideIsAbsorbed() {
    assertThat(sut.friendRequests(
            4, new int[][] {{0, 1}}, new int[][] {{2, 0}, {2, 1}, {3, 1}, {3, 2}}))
        .containsExactly(true, false, true, false);
  }

  // ===========================================================================================
  // What a request leaves behind (Steps 10-14).
  // ===========================================================================================

  // Step 10: a rejected request changes nothing, so repeating it is rejected again. A solver that
  //          unions first, checks afterwards, and never rolls back sees the pair as already
  //          connected the second time and answers [false, true]
  @Test
  void repeatedRejectedRequestIsRejectedAgain() {
    assertThat(sut.friendRequests(2, new int[][] {{0, 1}}, new int[][] {{0, 1}, {0, 1}}))
        .containsExactly(false, false);
  }

  // Step 11: after 0--1 is refused, 0 and 1 are still strangers, so 1--2 and 0--3 put them in
  //          separate groups and both succeed. The union-first solver from Step 10 believes 0 and
  //          1 are joined, finds the restriction violated ever after, and answers
  //          [false, false, false]
  @Test
  void rejectedRequestLeavesNoTraceForLaterRequests() {
    assertThat(sut.friendRequests(4, new int[][] {{0, 1}}, new int[][] {{0, 1}, {1, 2}, {0, 3}}))
        .containsExactly(false, true, true);
  }

  // Step 12: the Note sentence. A request between people who are already direct friends is still
  //          successful. A solver that reports whether a new friendship was created answers
  //          [true, false]
  @Test
  void requestBetweenExistingDirectFriendsSucceeds() {
    assertThat(sut.friendRequests(2, new int[][] {}, new int[][] {{0, 1}, {0, 1}}))
        .containsExactly(true, true);
  }

  // Step 13: the mirror of Step 12. Friendship is mutual, so the repeat may arrive reversed. A
  //          solver that reports whether a new friendship was created answers [true, false]
  @Test
  void reversedRequestBetweenExistingDirectFriendsSucceeds() {
    assertThat(sut.friendRequests(2, new int[][] {}, new int[][] {{0, 1}, {1, 0}}))
        .containsExactly(true, true);
  }

  // Step 14: the Note extends to indirect friends. 2 and 0 are already connected through 1, so
  //          making them direct friends violates nothing new, while 2--3 still fails on the
  //          restriction between 0 and 3. A solver that treats an already connected pair as a
  //          failure answers [true, true, false, false]
  @Test
  void requestBetweenIndirectFriendsSucceeds() {
    assertThat(sut.friendRequests(
            4, new int[][] {{0, 3}}, new int[][] {{0, 1}, {1, 2}, {2, 0}, {2, 3}}))
        .containsExactly(true, true, true, false);
  }

  // ===========================================================================================
  // Several restrictions and several groups at once (Steps 15-17).
  // ===========================================================================================

  // Step 15: the constraints do not promise distinct restrictions. The same pair listed three
  //          times, in both orientations, behaves like one restriction. The union-first solver
  //          from Step 10 answers [true, false, true]
  @Test
  void duplicateRestrictionsBehaveLikeOne() {
    assertThat(sut.friendRequests(
            3, new int[][] {{0, 1}, {1, 0}, {0, 1}}, new int[][] {{0, 2}, {1, 2}, {0, 1}}))
        .containsExactly(true, false, false);
  }

  // Step 16: two restrictions, 0 with 3 and 1 with 4. Once 0--1 forms, the group carries both,
  //          so 1--3 and 0--4 fail on the other member's restriction. 3--4 is fine, 2 may join
  //          the group of 0 and 1, and is then barred from 3. A solver that only rejects
  //          restricted pairs themselves answers all true, and the union-first solver answers
  //          [true, false, false, true, false, true]
  @Test
  void groupCarriesTheRestrictionsOfAllItsMembers() {
    assertThat(sut.friendRequests(5, new int[][] {{0, 3}, {1, 4}}, new int[][] {
          {0, 1}, {1, 3}, {0, 4}, {3, 4}, {2, 0}, {2, 3}
        }))
        .containsExactly(true, false, false, true, true, false);
  }

  // Step 17: two groups of three, 0--1--2 and 3--4--5, with 0 and 5 restricted at the far ends.
  //          Every bridge between the groups fails, whoever asks, and a request inside a group
  //          still succeeds afterwards. A solver that looks only at direct friends accepts the
  //          bridge 2--3 and answers [true, true, true, true, true, false, false, true]
  @Test
  void everyBridgeBetweenTwoRestrictedGroupsIsRejected() {
    assertThat(sut.friendRequests(6, new int[][] {{0, 5}}, new int[][] {
          {0, 1}, {1, 2}, {3, 4}, {4, 5}, {2, 3}, {1, 4}, {0, 5}, {2, 1}
        }))
        .containsExactly(true, true, true, true, false, false, false, true);
  }

  // ===========================================================================================
  // The official examples (Steps 18-20).
  // ===========================================================================================

  // Step 18: 0 befriends 2, and then 2--1 would make the restricted 0 and 1 indirect friends.
  //          Rules out the reading that a restriction only forbids a direct friendship, which
  //          answers [true, true]
  @Test
  void leetCodeExample1() {
    assertThat(sut.friendRequests(3, new int[][] {{0, 1}}, new int[][] {{0, 2}, {2, 1}}))
        .containsExactly(true, false);
  }

  // Step 19: the same people with the requests arriving the other way around. Person 2 may side
  //          with either of 0 and 1, and whoever asks first wins. Rules out deciding each request
  //          in isolation from the ones before it
  @Test
  void leetCodeExample2() {
    assertThat(sut.friendRequests(3, new int[][] {{0, 1}}, new int[][] {{1, 2}, {0, 2}}))
        .containsExactly(true, false);
  }

  // Step 20: 1--2 fails directly and leaves no trace, 3--1 succeeds, and 3--4 fails because it
  //          would connect 0 and 1 along 0--4--3--1, where neither requester is restricted from
  //          the other. A solver that only consults restrictions naming the two requesters
  //          answers [true, false, true, true], and the union-first solver from Step 10 answers
  //          [true, false, false, false]
  @Test
  void leetCodeExample3() {
    assertThat(sut.friendRequests(
            5, new int[][] {{0, 1}, {1, 2}, {2, 3}}, new int[][] {{0, 4}, {1, 2}, {3, 1}, {3, 4}}))
        .containsExactly(true, false, true, false);
  }

  // ===========================================================================================
  // Constraint bounds (Steps 21-23): n, restrictions.length, and requests.length all reach 1000.
  // The limits are small, so these steps mainly pin correctness at full scale. A union-find that
  // scans every restriction per request needs about 10^6 root lookups and finishes in
  // milliseconds. Re-walking the friendship graph for every restriction on every request is
  // about 10^9 steps and is near the edge, so the timeout only catches runaway solutions.
  // ===========================================================================================

  // Step 21: 1000 people, no restrictions, 1000 requests closing a ring 0--1--...--999--0. Every
  //          request succeeds, including the last one between two people who are already
  //          connected the long way around. An array sized n - 1 breaks on label 999
  @Test
  @Timeout(value = 5, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void maxPeopleRingWithoutRestrictionsAcceptsEveryRequest() {
    boolean[] expected = new boolean[1000];
    Arrays.fill(expected, true);

    assertThat(sut.friendRequests(1000, new int[][] {}, ringRequests())).containsExactly(expected);
  }

  // Step 22: the same ring with 0 and 999 restricted. The chain 0--1--...--998 forms freely, then
  //          998--999 would connect 0 to 999 through 998 intermediaries, and the closing request
  //          999--0 is the restricted pair itself. Only the last two requests fail. A solver that
  //          only rejects the restricted pair itself, or that looks only at direct friends,
  //          accepts request 998
  @Test
  @Timeout(value = 5, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void maxLengthChainIsBlockedAtItsFarEnd() {
    boolean[] expected = new boolean[1000];
    Arrays.fill(expected, 0, 998, true);

    assertThat(sut.friendRequests(1000, new int[][] {{0, 999}}, ringRequests()))
        .containsExactly(expected);
  }

  // Step 23: 1000 restrictions and 1000 requests. Every person is restricted from both ring
  //          neighbors. Even request j asks j to befriend j + 2, growing one group of even
  //          people. Odd request j asks j to befriend j - 3, an even person. From j = 3 on, that
  //          person already sits in the even group together with j - 1, a neighbor of j, so the
  //          request fails. Request 1 is the exception: it asks for 998, which is still alone, so
  //          it succeeds and ties 998 to person 1. That later bars 998 from the even group, which
  //          holds 0 and 2, so requests 996 and 998 fail. A stale-set solver from Step 8 and a
  //          one-directional solver from Step 3 both get this wrong
  @Test
  @Timeout(value = 5, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void maxRestrictionsAndRequestsOnAlternatingRing() {
    int[][] restrictions = new int[1000][];
    for (int k = 0; k < 500; k++) {
      restrictions[k] = new int[] {2 * k, 2 * k + 1};
      restrictions[500 + k] = new int[] {2 * k + 1, (2 * k + 2) % 1000};
    }
    int[][] requests = new int[1000][];
    boolean[] expected = new boolean[1000];
    for (int j = 0; j < 1000; j++) {
      requests[j] = j % 2 == 0 ? new int[] {j, (j + 2) % 1000} : new int[] {j, (j + 997) % 1000};
      expected[j] = j == 1 || (j % 2 == 0 && j != 996 && j != 998);
    }

    assertThat(sut.friendRequests(1000, restrictions, requests)).containsExactly(expected);
  }

  // ===========================================================================================
  // Hygiene (Step 24).
  // ===========================================================================================

  // Step 24: one instance answers several inputs of different sizes, the largest in the middle.
  //          A solver that keeps its groups in a field and does not reset them per call still
  //          sees the 1000-person chain when the small inputs return, and accepts or rejects
  //          against friendships from an earlier call
  @Test
  void oneInstanceAnswersManyInputs() {
    boolean[] chain = new boolean[1000];
    Arrays.fill(chain, 0, 998, true);

    assertThat(sut.friendRequests(2, new int[][] {{0, 1}}, new int[][] {{1, 0}}))
        .containsExactly(false);
    assertThat(sut.friendRequests(
            5, new int[][] {{0, 1}, {1, 2}, {2, 3}}, new int[][] {{0, 4}, {1, 2}, {3, 1}, {3, 4}}))
        .containsExactly(true, false, true, false);
    assertThat(sut.friendRequests(1000, new int[][] {{0, 999}}, ringRequests()))
        .containsExactly(chain);
    assertThat(sut.friendRequests(3, new int[][] {{0, 1}}, new int[][] {{0, 2}, {2, 1}}))
        .containsExactly(true, false);
    assertThat(sut.friendRequests(2, new int[][] {}, new int[][] {{0, 1}})).containsExactly(true);
  }

  private static int[][] ringRequests() {
    int[][] requests = new int[1000][];
    for (int i = 0; i < 1000; i++) {
      requests[i] = new int[] {i, (i + 1) % 1000};
    }
    return requests;
  }
}
