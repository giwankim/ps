package leetcode.p2201_2300;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

class ReplaceElementsInAnArrayTest {
  private static final int MAX_LENGTH = 100_000;
  private static final int MAX_VALUE = 1_000_000;

  ReplaceElementsInAnArray sut = new ReplaceElementsInAnArray();

  // ===========================================================================================
  // A single replacement (Steps 1-3).
  // ===========================================================================================

  // Step 1: the floor, 1 <= n, m. One element, one operation. operations[i][0] is a value to look
  //         for, so a solution that writes to index 5 of a one-element array goes out of bounds
  @Test
  void singleElementIsReplacedByTheOnlyOperation() {
    assertThat(sut.arrayChange(new int[] {5}, new int[][] {{5, 7}})).containsExactly(7);
  }

  // Step 2: the value 1 sits at index 2, and that is the slot that changes. Reading the 1 as a
  //         0-indexed position answers [2, 9, 1], and as a 1-indexed position answers [9, 3, 1]
  @Test
  void replacementTargetsTheValueNotTheIndex() {
    assertThat(sut.arrayChange(new int[] {2, 3, 1}, new int[][] {{1, 9}})).containsExactly(2, 3, 9);
  }

  // Step 3: operations arrive in their own order, here last slot first, and every slot they do
  //         not name keeps both its value and its position. The result is never sorted or compacted
  @Test
  void untouchedElementsKeepTheirValueAndPosition() {
    assertThat(sut.arrayChange(new int[] {10, 20, 30}, new int[][] {{30, 3}, {10, 1}}))
        .containsExactly(1, 20, 3);
  }

  // ===========================================================================================
  // Operations that build on earlier operations (Steps 4-8).
  // ===========================================================================================

  // Step 4: the second operation names a value that only exists because of the first, so the
  //         position of the new value must be recorded. Translating each original element once
  //         through a from-to table answers [2, 3]. A position table that never learns where 3
  //         went, and so falls back to index 0, answers [5, 3]
  @Test
  void secondOperationReplacesTheValueWrittenByTheFirst() {
    assertThat(sut.arrayChange(new int[] {2, 1}, new int[][] {{1, 3}, {3, 5}}))
        .containsExactly(2, 5);
  }

  // Step 5: m is independent of n. Four operations walk one slot through 8, 1, 2, 3, 9 while the
  //         other slot never moves. The one-pass table answers [4, 1]
  @Test
  void moreOperationsThanElementsChainThroughOneSlot() {
    assertThat(sut.arrayChange(new int[] {4, 8}, new int[][] {{8, 1}, {1, 2}, {2, 3}, {3, 9}}))
        .containsExactly(4, 9);
  }

  // Step 6: a value that was replaced away is free to come back in a different slot. The 1 that
  //         appears at index 1 is unrelated to the 1 that left index 0. Following the from-to table
  //         transitively, 2 to 1 to 3, merges the two slots and answers [3, 3]
  @Test
  void freedValueIsReusedInADifferentSlot() {
    assertThat(sut.arrayChange(new int[] {1, 2}, new int[][] {{1, 3}, {2, 1}}))
        .containsExactly(3, 1);
  }

  // Step 7: the reused value is then replaced again, and it must be found at its new home, index
  //         1. A position table that keeps the stale entry for 1 at index 0 answers [4, 1], and so
  //         does the one-pass table
  @Test
  void reusedValueIsFoundAtItsNewPosition() {
    assertThat(sut.arrayChange(new int[] {1, 2}, new int[][] {{1, 3}, {2, 1}, {1, 4}}))
        .containsExactly(3, 4);
  }

  // Step 8: a value may leave and return to its own slot, which leaves the array unchanged. The
  //         from-to table now holds a cycle, 1 to 3 to 1, so following it transitively never
  //         terminates, and the one-pass table answers [3, 2]
  @Test
  void valueCanReturnToItsOriginalSlot() {
    assertThat(sut.arrayChange(new int[] {1, 2}, new int[][] {{1, 3}, {3, 1}}))
        .containsExactly(1, 2);
  }

  // Step 9: everything at once on five elements. Slot 2 goes 9, 2, 4, then the freed 9 lands in
  //         slot 0 and the freed 7 lands in slot 3. The one-pass table answers [9, 5, 2, 7, 3]
  @Test
  void chainsAndReusedValuesInterleaveAcrossSlots() {
    assertThat(sut.arrayChange(
            new int[] {7, 5, 9, 1, 3}, new int[][] {{9, 2}, {2, 4}, {7, 9}, {1, 7}}))
        .containsExactly(9, 5, 4, 7, 3);
  }

  // ===========================================================================================
  // The official examples (Steps 10-11).
  // ===========================================================================================

  // Step 10: nums goes [3,2,4,6], [3,2,7,6], [3,2,7,1]. The last operation reintroduces the 1 that
  //          the first one removed. Following the from-to table transitively turns that 1 into 3
  //          and answers [3, 2, 7, 3]
  @Test
  void leetCodeExample1() {
    assertThat(sut.arrayChange(new int[] {1, 2, 4, 6}, new int[][] {{1, 3}, {4, 7}, {6, 1}}))
        .containsExactly(3, 2, 7, 1);
  }

  // Step 11: nums goes [3,2], [3,1], [2,1], a swap of the two values through the temporary 3. The
  //          operations form a full cycle, so they cannot be resolved offline as a rename table.
  //          The one-pass table answers [3, 1]
  @Test
  void leetCodeExample2() {
    assertThat(sut.arrayChange(new int[] {1, 2}, new int[][] {{1, 3}, {2, 1}, {3, 2}}))
        .containsExactly(2, 1);
  }

  // ===========================================================================================
  // Constraint bounds (Steps 12-16). Values reach 10^6, and n and m both reach 10^5. Scanning nums
  // for each operation costs up to 10^10 comparisons, measured at 2 to 3.5 seconds, while a
  // value-to-index table finishes in milliseconds. The timeouts are 1 second for that reason.
  // ===========================================================================================

  // Step 12: the largest value, 10^6, is a legal element to look up. A position array sized 10^6
  //          rather than 10^6 + 1 goes out of bounds
  @Test
  void maximumValueCanBeReplaced() {
    assertThat(sut.arrayChange(new int[] {MAX_VALUE}, new int[][] {{MAX_VALUE, 1}}))
        .containsExactly(1);
  }

  // Step 13: the mirror of Step 12. 10^6 is also a legal value to write, and then to look up again
  @Test
  void maximumValueCanBeWrittenAndThenReplaced() {
    assertThat(sut.arrayChange(new int[] {1}, new int[][] {{1, MAX_VALUE}, {MAX_VALUE, 2}}))
        .containsExactly(2);
  }

  // Step 14: nums = 1..10^5 and all 10^5 operations walk the last slot from 10^5 up to 2 * 10^5.
  //          A front-to-back scan per operation reads the whole array every time
  @Test
  @Timeout(value = 1, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void maximumSizeChainOnTheLastSlot() {
    int[] nums = ramp(1);
    int[][] operations = new int[MAX_LENGTH][];
    Arrays.setAll(operations, i -> new int[] {MAX_LENGTH + i, MAX_LENGTH + i + 1});

    int[] expected = ramp(1);
    expected[MAX_LENGTH - 1] = 2 * MAX_LENGTH;

    assertThat(sut.arrayChange(nums, operations)).isEqualTo(expected).hasSize(MAX_LENGTH);
  }

  // Step 15: the mirror of Step 14 for a back-to-front scan. The first slot goes from 1 to
  //          10^5 + 1 and is then walked up to 2 * 10^5
  @Test
  @Timeout(value = 1, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void maximumSizeChainOnTheFirstSlot() {
    int[] nums = ramp(1);
    int[][] operations = new int[MAX_LENGTH][];
    Arrays.setAll(
        operations,
        i -> i == 0
            ? new int[] {1, MAX_LENGTH + 1}
            : new int[] {MAX_LENGTH + i, MAX_LENGTH + i + 1});

    int[] expected = ramp(1);
    expected[0] = 2 * MAX_LENGTH;

    assertThat(sut.arrayChange(nums, operations)).isEqualTo(expected).hasSize(MAX_LENGTH);
  }

  // Step 16: every one of the 10^5 slots is replaced exactly once, from the last slot back to the
  //          first, each value v becoming v + 10^5. Nothing is left untouched and nothing chains
  @Test
  @Timeout(value = 1, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void maximumSizeEverySlotReplacedOnce() {
    int[] nums = ramp(1);
    int[][] operations = new int[MAX_LENGTH][];
    Arrays.setAll(operations, i -> new int[] {MAX_LENGTH - i, 2 * MAX_LENGTH - i});

    assertThat(sut.arrayChange(nums, operations))
        .isEqualTo(ramp(MAX_LENGTH + 1))
        .hasSize(MAX_LENGTH);
  }

  // ===========================================================================================
  // Hygiene (Step 17).
  // ===========================================================================================

  // Step 17: one instance answers three inputs of different sizes, the largest in the middle. The
  //          first call leaves 3 mapped to index 2 and the second leaves 1 at index 3. A position
  //          table kept on the instance and not rebuilt per call writes outside the one-element
  //          array of the third call
  @Test
  void oneInstanceAnswersManyInputs() {
    assertThat(sut.arrayChange(new int[] {1, 2, 3}, new int[][] {{1, 4}})).containsExactly(4, 2, 3);
    assertThat(sut.arrayChange(
            new int[] {7, 5, 9, 1, 3}, new int[][] {{9, 2}, {2, 4}, {7, 9}, {1, 7}}))
        .containsExactly(9, 5, 4, 7, 3);
    assertThat(sut.arrayChange(new int[] {3}, new int[][] {{3, 1}, {1, 3}})).containsExactly(3);
  }

  private static int[] ramp(int first) {
    int[] values = new int[MAX_LENGTH];
    Arrays.setAll(values, i -> first + i);
    return values;
  }
}
