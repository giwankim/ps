package leetcode.p3801_3900;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

class ToggleLightBulbsTest {
  ToggleLightBulbs sut = new ToggleLightBulbs();

  // ===========================================================================================
  // The toggle rule (Steps 1-6).
  // ===========================================================================================

  // Step 1: the smallest legal input. Every bulb starts off, so one toggle switches bulb 1 on. A
  //         solution that reports 0-based indexes answers [0]
  @Test
  void singleToggleSwitchesTheBulbOn() {
    assertThat(sut.toggleLightBulbs(List.of(1))).containsExactly(1);
  }

  // Step 2: the other half of the rule. The second toggle finds the bulb on and switches it off. A
  //         solution that only ever switches bulbs on, or that returns the distinct values, answers
  //         [5]
  @Test
  void secondToggleSwitchesTheBulbOff() {
    assertThat(sut.toggleLightBulbs(List.of(5, 5))).isEmpty();
  }

  // Step 3: off -> on -> off -> on. What matters is an odd number of toggles, not exactly one. A
  //         solution that keeps the values appearing exactly once answers [], and both official
  //         examples let it through
  @Test
  void thirdToggleSwitchesTheBulbBackOn() {
    assertThat(sut.toggleLightBulbs(List.of(5, 5, 5))).containsExactly(5);
  }

  // Step 4: toggling one bulb leaves the others alone. Bulb 4 goes on and off around bulb 9. A
  //         solution that cancels only neighboring duplicates never pairs up the two 4s and answers
  //         [4, 4, 9]
  @Test
  void togglesOfTheSameBulbNeedNotBeAdjacent() {
    assertThat(sut.toggleLightBulbs(List.of(4, 9, 4))).containsExactly(9);
  }

  // Step 5: the overlapping version of Step 4. The two pairs interleave, so no equal values are
  //         ever neighbors, and still both bulbs end up off
  @Test
  void interleavedPairsAllCancel() {
    assertThat(sut.toggleLightBulbs(List.of(6, 2, 6, 2))).isEmpty();
  }

  // Step 6: bulb k is toggled k times, so 1 and 3 stay on while 2 and 4 go off. Keeping values that
  //         appear once answers [1], and keeping distinct values answers [1, 2, 3, 4]
  @Test
  void onlyOddToggleCountsStayOn() {
    assertThat(sut.toggleLightBulbs(List.of(1, 2, 2, 3, 3, 3, 4, 4, 4, 4))).containsExactly(1, 3);
  }

  // ===========================================================================================
  // The output order, and collection traps (Steps 7-11).
  // ===========================================================================================

  // Step 7: the result is ascending whatever the toggle order was. Returning bulbs in the order
  //         they were switched on answers [2, 1]
  @Test
  void resultIsSortedNotInToggleOrder() {
    assertThat(sut.toggleLightBulbs(List.of(2, 1))).containsExactly(1, 2);
  }

  // Step 8: a HashSet of small integers often looks sorted, but it is ordered by bucket. With the
  //         default 16 buckets, 17 lands in bucket 1, ahead of 2, so copying the set without
  //         sorting answers [17, 2]
  @Test
  void hashSetOrderIsNotAscendingOrder() {
    assertThat(sut.toggleLightBulbs(List.of(17, 2))).containsExactly(2, 17);
  }

  // Step 9: ascending means numeric. Sorting the numbers as strings answers [10, 2, 9]
  @Test
  void sortIsNumericNotLexicographic() {
    assertThat(sut.toggleLightBulbs(List.of(10, 9, 2))).containsExactly(2, 9, 10);
  }

  // Step 10: a bulb switched back on returns to its numeric place, not to the end. Toggle order
  //          would give [2, 3, 1]
  @Test
  void bulbSwitchedBackOnKeepsItsNumericPlace() {
    assertThat(sut.toggleLightBulbs(List.of(1, 2, 3, 1, 1))).containsExactly(1, 2, 3);
  }

  // Step 11: switching bulb 2 off must remove the value 2. Calling List.remove with an int removes
  //          by index instead. Here that silently drops bulb 3 from [2, 1, 3], and the answer
  //          becomes [1, 2]
  @Test
  void switchingOffRemovesTheBulbNotTheIndex() {
    assertThat(sut.toggleLightBulbs(List.of(2, 1, 3, 2))).containsExactly(1, 3);
  }

  // ===========================================================================================
  // The official examples (Steps 12-13).
  // ===========================================================================================

  // Step 12: bulb 10 goes on and off around the others, which are then sorted. Toggle order answers
  //          [30, 20], and distinct values answer [10, 20, 30]
  @Test
  void leetCodeExample1() {
    assertThat(sut.toggleLightBulbs(List.of(10, 30, 20, 10))).containsExactly(20, 30);
  }

  // Step 13: no bulb is on, so the result is an empty list rather than null. It also uses bulb 100,
  //          which overflows a state array of length 100 indexed by bulb number
  @Test
  void leetCodeExample2() {
    assertThat(sut.toggleLightBulbs(List.of(100, 100))).isEmpty();
  }

  // ===========================================================================================
  // The constraint bounds (Steps 14-19). With at most 100 toggles of 100 bulbs, no realistic
  // complexity class is too slow. These steps pin the edges of the ranges, and the timeouts only
  // stop a loop that never ends.
  // ===========================================================================================

  // Step 14: the highest bulb left on. Example 2 switches bulb 100 off again, so a final scan that
  //          stops at 99 passes it, but answers [] here
  @Test
  @Timeout(value = 2, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void bulb100CanStayOn() {
    assertThat(sut.toggleLightBulbs(List.of(100))).containsExactly(100);
  }

  // Step 15: every bulb once, from 100 down to 1. All of them stay on, and the output is the exact
  //          reverse of the input
  @Test
  @Timeout(value = 2, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void n100AllBulbsOnInDescendingToggleOrder() {
    List<Integer> bulbs = IntStream.range(0, 100).mapToObj(i -> 100 - i).toList();

    assertThat(sut.toggleLightBulbs(bulbs)).containsExactlyElementsOf(ascending(1, 100));
  }

  // Step 16: one bulb toggled 100 times. An even count of any size ends off
  @Test
  @Timeout(value = 2, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void n100SameBulbEndsOff() {
    assertThat(sut.toggleLightBulbs(Collections.nCopies(100, 42))).isEmpty();
  }

  // Step 17: the odd neighbor of Step 16. Bulb 42 is toggled 99 times and stays on, then bulb 41
  //          joins it. Keeping values that appear once answers [41]
  @Test
  @Timeout(value = 2, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void n100SameBulb99TimesEndsOn() {
    List<Integer> bulbs = new ArrayList<>(Collections.nCopies(99, 42));
    bulbs.add(41);

    assertThat(sut.toggleLightBulbs(bulbs)).containsExactly(41, 42);
  }

  // Step 18: bulbs 1 to 50 in order, twice over. The first pass switches all of them on and the
  //          second switches all of them off
  @Test
  @Timeout(value = 2, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void n100TwoFullPassesCancel() {
    assertThat(sut.toggleLightBulbs(wrappingRamp(50))).isEmpty();
  }

  // Step 19: bulbs 1 to 60, then 1 to 40 again. The second pass is cut short, so only 41 to 60 keep
  //          a single toggle and stay on
  @Test
  @Timeout(value = 2, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void n100PartialSecondPassLeavesTheTailOn() {
    assertThat(sut.toggleLightBulbs(wrappingRamp(60))).containsExactlyElementsOf(ascending(41, 60));
  }

  // ===========================================================================================
  // Hygiene (Step 20).
  // ===========================================================================================

  // Step 20: every call starts with all bulbs off. If the state lives in a field and is not reset,
  //          bulb 1 is still on from the first call and shows up in the second answer
  @Test
  void oneInstanceAnswersSeveralInputs() {
    assertThat(sut.toggleLightBulbs(List.of(1))).containsExactly(1);
    assertThat(sut.toggleLightBulbs(wrappingRamp(60))).containsExactlyElementsOf(ascending(41, 60));
    assertThat(sut.toggleLightBulbs(List.of(1))).containsExactly(1);
  }

  /** 100 toggles that walk bulbs 1 to {@code period} and start over at 1 each time they run out. */
  private static List<Integer> wrappingRamp(int period) {
    return IntStream.range(0, 100).mapToObj(i -> i % period + 1).toList();
  }

  private static List<Integer> ascending(int first, int last) {
    return IntStream.rangeClosed(first, last).boxed().toList();
  }
}
