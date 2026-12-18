package leetcode.p3401_3500;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

class MinimumCostToDivideArrayIntoSubarraysTest {
  MinimumCostToDivideArrayIntoSubarrays sut = new MinimumCostToDivideArrayIntoSubarrays();

  // Step 1: smallest valid input (1 <= nums.length). One element allows exactly one division, the
  //         whole array as subarray number 1, so the answer is the formula itself:
  //         (5 + 2 * 1) * 3 = 21. A solution that numbers subarrays from 0 drops the k term and
  //         answers 15
  @Test
  void singleElementIsTheFirstSubarray() {
    assertThat(sut.minimumCost(new int[] {5}, new int[] {3}, 2)).isEqualTo(21);
  }

  // Step 2: the first input with a choice. Keeping both elements together charges the expensive
  //         first cost against the big second number, (1 + 10 + 1) * (10 + 1) = 132. Cutting
  //         between them lets cost 10 pay only for the prefix that ends at 1:
  //         (1 + 1) * 10 + (1 + 10 + 2) * 1 = 33. A solution that never divides answers 132
  @Test
  void cuttingShieldsAnExpensiveCostFromLaterNumbers() {
    assertThat(sut.minimumCost(new int[] {1, 10}, new int[] {10, 1}, 1)).isEqualTo(33);
  }

  // Step 3: the mirror of Step 2. Now the cut saves almost nothing and pushes the expensive cost
  //         into subarray number 2, where it pays k twice: (10 + 1) * 1 + (11 + 2) * 10 = 141. One
  //         subarray costs (11 + 1) * 11 = 132. A solution that always divides answers 141
  @Test
  void cuttingIsOptionalWhenItOnlyRaisesTheOrder() {
    assertThat(sut.minimumCost(new int[] {10, 1}, new int[] {1, 10}, 1)).isEqualTo(132);
  }

  // ===========================================================================================
  // The two factors of the formula (Steps 4-6).
  // ===========================================================================================

  // Step 4: the nums factor is the prefix sum nums[0..r] of the whole array, not the subarray's own
  //         sum nums[l..r]. Three singletons cost
  //         (10 + 1) * 5 + (20 + 2) * 5 + (30 + 3) * 5 = 330. Reading the factor as the subarray's
  //         own sum makes every singleton see only 10 and answers 180
  @Test
  void numsFactorIsThePrefixSumFromIndexZero() {
    assertThat(sut.minimumCost(new int[] {10, 10, 10}, new int[] {5, 5, 5}, 1)).isEqualTo(330);
  }

  // Step 5: the k term is multiplied by the subarray's order. With k = 1000 the cut is still worth
  //         it, and the second subarray pays 2 * 1000:
  //         (1 + 1000) * 100 + (101 + 2000) * 1 = 102201. Charging a flat k per subarray answers
  //         101201, and never dividing answers 111201
  @Test
  void k1000SecondSubarrayPaysKTwice() {
    assertThat(sut.minimumCost(new int[] {1, 100}, new int[] {100, 1}, 1000)).isEqualTo(102201);
  }

  // Step 6: the cost factor is the subarray's own sum cost[l..r], which is what makes a middle
  //         division possible at all. Neither extreme wins here: one subarray costs 12, three
  //         singletons cost 12, and the division into the first two elements and the last one
  //         costs (2 + 1) * 2 + (3 + 2) * 1 = 11
  @Test
  void bestDivisionCanBeNeitherOneSubarrayNorAllSingletons() {
    assertThat(sut.minimumCost(new int[] {1, 1, 1}, new int[] {1, 1, 1}, 1)).isEqualTo(11);
  }

  // ===========================================================================================
  // k decides whether a cut pays (Steps 7-10). For two elements the cut changes the total by
  // k * cost[1] - nums[1] * cost[0], so nums[0] plays no part in the decision.
  // ===========================================================================================

  // Step 7: below the threshold, 3 * 3 = 9 < 6 * 2 = 12, so the cut pays:
  //         (1 + 3) * 2 + (7 + 6) * 3 = 47 against (7 + 3) * 5 = 50 undivided
  @Test
  void k3BelowTheThresholdCuts() {
    assertThat(sut.minimumCost(new int[] {1, 6}, new int[] {2, 3}, 3)).isEqualTo(47);
  }

  // Step 8: exactly on the threshold, 4 * 3 = 6 * 2. Both divisions cost 55, so the minimum is
  //         reached twice and a solution must not depend on which of the two it finds
  @Test
  void k4OnTheThresholdBothDivisionsTie() {
    assertThat(sut.minimumCost(new int[] {1, 6}, new int[] {2, 3}, 4)).isEqualTo(55);
  }

  // Step 9: above the threshold the same arrays stay whole: (7 + 5) * 5 = 60 against 63 divided.
  //         A solution that always divides answers 63
  @Test
  void k5AboveTheThresholdStaysWhole() {
    assertThat(sut.minimumCost(new int[] {1, 6}, new int[] {2, 3}, 5)).isEqualTo(60);
  }

  // Step 10: LeetCode Example 1 with k raised to its ceiling. At k = 1 the answer divides the
  //          array, but every extra subarray now costs 1000 times a suffix of cost, so the whole
  //          array stays together: (8 + 1000) * 16 = 16128. Three singletons cost 34084
  @Test
  void k1000KeepsExampleOneWhole() {
    assertThat(sut.minimumCost(new int[] {3, 1, 4}, new int[] {4, 6, 6}, 1000)).isEqualTo(16128);
  }

  // ===========================================================================================
  // Cuts cannot be chosen locally (Steps 11-12).
  // ===========================================================================================

  // Step 11: the best division is the first three elements and then the last one,
  //          (6 + 2) * 6 + (10 + 4) * 4 = 104. A left-to-right greedy that cuts as soon as closing
  //          the current subarray beats absorbing the next element cuts after index 1 and
  //          answers 109. One subarray costs 120 and four singletons cost 125
  @Test
  void greedyCutAtTheFirstLocalGainIsNotOptimal() {
    assertThat(sut.minimumCost(new int[] {1, 2, 3, 4}, new int[] {1, 2, 3, 4}, 2))
        .isEqualTo(104);
  }

  // Step 12: the same nums with cost reversed moves every cut. Falling costs favor early cuts, and
  //          the best division is the first two elements and then two singletons:
  //          (3 + 2) * 7 + (6 + 4) * 2 + (10 + 6) * 1 = 71. Four singletons cost 75 and one
  //          subarray costs 120
  @Test
  void reversingCostMovesTheCuts() {
    assertThat(sut.minimumCost(new int[] {1, 2, 3, 4}, new int[] {4, 3, 2, 1}, 2))
        .isEqualTo(71);
  }

  // ===========================================================================================
  // The official examples (Steps 13-14).
  // ===========================================================================================

  // Step 13: LeetCode Example 1. Its explanation spells out both readings pinned in Steps 4 and 5:
  //          the second subarray uses 3 + 1 + 4, the prefix from index 0, and pays 1 * 2. The
  //          subarray's own sum answers 76, a flat k answers 100, one subarray answers 144, and
  //          three singletons answer 118
  @Test
  void leetCodeExample1() {
    assertThat(sut.minimumCost(new int[] {3, 1, 4}, new int[] {4, 6, 6}, 1)).isEqualTo(110);
  }

  // Step 14: LeetCode Example 2, three subarrays of uneven lengths 4, 3, and 2, so the third one
  //          pays 7 * 3. The greedy of Step 11 answers 1061, one subarray answers 1624, and nine
  //          singletons answer 1316
  @Test
  void leetCodeExample2() {
    assertThat(sut.minimumCost(
            new int[] {4, 8, 5, 1, 14, 2, 2, 12, 1}, new int[] {7, 2, 8, 4, 2, 2, 1, 1, 2}, 7))
        .isEqualTo(985);
  }

  // ===========================================================================================
  // Constraint bounds (Steps 15-21). n = 1000 has 2^999 divisions, so enumerating them cannot
  // finish, while the intended O(n^2) DP needs about 10^6 steps. The answers reach 10^12, far past
  // int. Steps 16-20 separate exponential from polynomial only: a cubic DP memoized on subarray
  // order and index is about 1.7 * 10^8 steps, half a second per call, and passes each of them
  // alone. Step 21 is the one that rejects it, as the judge does with Time Limit Exceeded.
  // ===========================================================================================

  // Step 15: every value at its ceiling on a single element (nums[i], cost[i], k <= 1000):
  //          (1000 + 1000) * 1000 = 2000000
  @Test
  void singleElementAtTheValueCeiling() {
    assertThat(sut.minimumCost(new int[] {1000}, new int[] {1000}, 1000)).isEqualTo(2_000_000L);
  }

  // Step 16: maximum length with every value at its floor. The optimum is neither extreme, both of
  //          which cost 1001000
  @Test
  @Timeout(value = 5, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void maxLengthOfOnes() {
    assertThat(sut.minimumCost(filled(1000, 1), filled(1000, 1), 1)).isEqualTo(530_320L);
  }

  // Step 17: everything at its ceiling, the largest answer the constraints allow. A solution that
  //          accumulates in int wraps to 2039022592 mod 2^32, and even a long result is wrong if
  //          the prefix sum times the cost sum is multiplied as int first
  @Test
  @Timeout(value = 5, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void maxLengthAtTheValueCeilingOverflowsInt() {
    assertThat(sut.minimumCost(filled(1000, 1000), filled(1000, 1000), 1000))
        .isEqualTo(530_320_000_000L);
  }

  // Step 18: large numbers with the smallest k make every cut pay, so the optimum is 1000
  //          singletons. A solution that never divides answers 1000001000000
  @Test
  @Timeout(value = 5, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void k1MaxLengthDividesIntoSingletons() {
    assertThat(sut.minimumCost(filled(1000, 1000), filled(1000, 1000), 1))
        .isEqualTo(501_000_500_000L);
  }

  // Step 19: the mirror of Step 18. Small numbers with the largest k make every cut lose, so the
  //          whole array is one subarray: (1000 + 1000) * 1000 = 2000000. A solution that always
  //          divides answers 501000500
  @Test
  @Timeout(value = 5, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void k1000MaxLengthOfOnesStaysWhole() {
    assertThat(sut.minimumCost(filled(1000, 1), filled(1000, 1), 1000)).isEqualTo(2_000_000L);
  }

  // Step 20: maximum length with unequal values, two sawtooth ramps over the full 1..1000 range.
  //          No uniform rule works here: one subarray costs 250506756500 and 1000 singletons cost
  //          133168907750
  @Test
  @Timeout(value = 5, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void maxLengthSawtoothNeedsMixedSubarrayLengths() {
    int[] nums = new int[1000];
    int[] cost = new int[1000];
    Arrays.setAll(nums, i -> i * 37 % 1000 + 1);
    Arrays.setAll(cost, i -> i * 91 % 1000 + 1);
    assertThat(sut.minimumCost(nums, cost, 13)).isEqualTo(130_690_587_808L);
  }

  // Step 21: 40 different maximum-length inputs in one time budget. The O(n^2) DP over the start
  //          index alone answers all of them in well under a second. A DP whose state also carries
  //          the subarray order has 10^6 states with up to 1000 transitions each, needs about 20
  //          seconds here, and times out. The order can leave the state: opening a subarray at
  //          index l adds k times the sum of cost[l..n-1] to the total, whatever its order is. The
  //          expected value is the sum of the 40 answers, which run from 124482613846 at t = 1
  //          to 134171502725 at t = 40
  @Test
  @Timeout(value = 5, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void fortyMaxLengthInputsRejectTheCubicStateWithSubarrayOrder() {
    long sum = 0;
    for (int t = 1; t <= 40; t++) {
      int shift = t;
      int[] nums = new int[1000];
      int[] cost = new int[1000];
      Arrays.setAll(nums, i -> (i * 37 + shift * 101) % 1000 + 1);
      Arrays.setAll(cost, i -> (i * 91 + shift * 53) % 1000 + 1);
      sum += sut.minimumCost(nums, cost, t * 25);
    }
    assertThat(sum).isEqualTo(5_273_228_693_448L);
  }

  // ===========================================================================================
  // Hygiene (Step 22).
  // ===========================================================================================

  // Step 22: one instance answers inputs of different sizes, out of order, with the largest in the
  //          middle and the first input repeated at the end. This catches prefix sums or a memo
  //          kept on the instance and not reset per call
  @Test
  @Timeout(value = 5, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void oneInstanceAnswersManyInputs() {
    assertThat(sut.minimumCost(new int[] {3, 1, 4}, new int[] {4, 6, 6}, 1)).isEqualTo(110);
    assertThat(sut.minimumCost(filled(1000, 1000), filled(1000, 1000), 1000))
        .isEqualTo(530_320_000_000L);
    assertThat(sut.minimumCost(new int[] {5}, new int[] {3}, 2)).isEqualTo(21);
    assertThat(sut.minimumCost(
            new int[] {4, 8, 5, 1, 14, 2, 2, 12, 1}, new int[] {7, 2, 8, 4, 2, 2, 1, 1, 2}, 7))
        .isEqualTo(985);
    assertThat(sut.minimumCost(new int[] {3, 1, 4}, new int[] {4, 6, 6}, 1)).isEqualTo(110);
  }

  private static int[] filled(int n, int value) {
    int[] arr = new int[n];
    Arrays.fill(arr, value);
    return arr;
  }
}
