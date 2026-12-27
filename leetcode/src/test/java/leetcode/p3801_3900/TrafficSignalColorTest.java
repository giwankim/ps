package leetcode.p3801_3900;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class TrafficSignalColorTest {
  TrafficSignalColor sut = new TrafficSignalColor();

  // Step 1: the smallest legal timer is a state of its own. A solution that treats an expired timer
  //         as out of range answers "Invalid"
  @Test
  void timer0IsGreen() {
    assertThat(sut.trafficSignal(0)).isEqualTo("Green");
  }

  // Step 2: green is the single value 0, not a range that starts there. Reading the rules as
  //         "green until 30" answers "Green", and "orange up to 30" answers "Orange"
  @Test
  void timer1IsInvalid() {
    assertThat(sut.trafficSignal(1)).isEqualTo("Invalid");
  }

  // Step 3: the far end of the gap between green and orange. A solution that patches 1 alone and
  //         still calls everything up to 30 orange answers "Orange"
  @Test
  void timer29IsInvalid() {
    assertThat(sut.trafficSignal(29)).isEqualTo("Invalid");
  }

  // Step 4: orange is exactly 30. The red range excludes its lower end, so a solution that checks
  //         for red first with 30 <= timer answers "Red"
  @Test
  void timer30IsOrange() {
    assertThat(sut.trafficSignal(30)).isEqualTo("Orange");
  }

  // Step 5: red starts on the very next second. A lower bound that is off by one, such as
  //         timer > 31, answers "Invalid"
  @Test
  void timer31IsRed() {
    assertThat(sut.trafficSignal(31)).isEqualTo("Red");
  }

  // Step 6: the mirror of Step 4. The red range includes its upper end, so timer < 90 answers
  //         "Invalid"
  @Test
  void timer90IsRed() {
    assertThat(sut.trafficSignal(90)).isEqualTo("Red");
  }

  // Step 7: red ends right after 90. A solution whose last branch is "anything above 30 is red"
  //         answers "Red"
  @Test
  void timer91IsInvalid() {
    assertThat(sut.trafficSignal(91)).isEqualTo("Invalid");
  }

  // Step 8: the inside of the red range. Orange is the value 30 and not every multiple of it, so a
  //         timer % 30 test answers "Orange"
  @Test
  void leetCodeExample1() {
    assertThat(sut.trafficSignal(60)).isEqualTo("Red");
  }

  // Step 9: the inside of the gap between green and orange. No rule covers it, so rounding to the
  //         nearest state, "Green" or "Orange", is wrong
  @Test
  void leetCodeExample2() {
    assertThat(sut.trafficSignal(5)).isEqualTo("Invalid");
  }

  // Step 10: the signal does not cycle. A solution that wraps the timer with timer % 90 lands on 0
  //          and answers "Green"
  @Test
  void timer180DoesNotWrapAround() {
    assertThat(sut.trafficSignal(180)).isEqualTo("Invalid");
  }

  // Step 11: the largest legal timer, far beyond every rule. The input range is too small for any
  //          complexity class to matter, so this pins only the value. An open-ended red branch
  //          answers "Red"
  @Test
  void timer1000IsInvalid() {
    assertThat(sut.trafficSignal(1000)).isEqualTo("Invalid");
  }

  // Step 12: one instance answers every state, out of order and with repeats. A solution that keeps
  //          the previous signal in a field and falls back to it fails on the second or later calls
  @Test
  void oneInstanceAnswersSeveralTimers() {
    assertThat(sut.trafficSignal(30)).isEqualTo("Orange");
    assertThat(sut.trafficSignal(1000)).isEqualTo("Invalid");
    assertThat(sut.trafficSignal(0)).isEqualTo("Green");
    assertThat(sut.trafficSignal(15)).isEqualTo("Invalid");
    assertThat(sut.trafficSignal(45)).isEqualTo("Red");
    assertThat(sut.trafficSignal(30)).isEqualTo("Orange");
  }
}
