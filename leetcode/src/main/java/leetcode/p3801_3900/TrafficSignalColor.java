package leetcode.p3801_3900;

/** <a href="https://leetcode.com/problems/traffic-signal-color/">3894. Traffic Signal Color</a> */
public class TrafficSignalColor {
  /**
   * Green and orange are the single values {@code 0} and {@code 30}, and red is the range
   * {@code (30, 90]}. Every other timer, including the gap {@code [1, 29]}, is invalid.
   *
   * @implNote Time {@code O(1)}, space {@code O(1)}.
   */
  public String trafficSignal(int timer) {
    if (timer == 0) {
      return "Green";
    }
    if (timer == 30) {
      return "Orange";
    }
    if (30 < timer && timer <= 90) {
      return "Red";
    }
    return "Invalid";
  }
}
