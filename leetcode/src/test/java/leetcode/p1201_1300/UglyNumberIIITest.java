package leetcode.p1201_1300;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

class UglyNumberIIITest {
  UglyNumberIII sut = new UglyNumberIII();

  // ===========================================================================================
  // The floor and a single effective divisor (Steps 1-3).
  // ===========================================================================================

  // Step 1: the smallest input the constraints permit. Every positive integer is divisible by 1,
  //         so the 1st ugly number is 1. "Ugly" here has nothing to do with the prime factors
  //         2, 3, 5 of Ugly Number I and II
  @Test
  void n1AllOnesReturns1() {
    assertThat(sut.nthUglyNumber(1, 1, 1, 1)).isEqualTo(1);
  }

  // Step 2: the 1st ugly number is the smallest of the three divisors, wherever it sits. The
  //         arguments are not sorted. A solution that treats a as the smallest answers 7
  @Test
  void n1ReturnsTheSmallestDivisorNotTheFirst() {
    assertThat(sut.nthUglyNumber(1, 7, 5, 9)).isEqualTo(5);
  }

  // Step 3: three equal divisors describe one sequence, 7, 14, 21, and not three. A count of
  //         k/a + k/b + k/c with nothing subtracted sees three ugly numbers at 7 and answers 7
  @Test
  void n3EqualDivisorsCountEachMultipleOnce() {
    assertThat(sut.nthUglyNumber(3, 7, 7, 7)).isEqualTo(21);
  }

  // ===========================================================================================
  // Inclusion-exclusion, one term per step (Steps 4-9).
  // ===========================================================================================

  // Step 4: a number divisible by two of the divisors is still one ugly number. The sequence is
  //         2, 3, 4, 6, 8, 9 and 6 appears once. Without subtracting the multiples of 6 the count
  //         reaches 6 at k = 8, so the answer comes out as 8
  @Test
  void n6CommonMultipleOfTwoDivisorsCountsOnce() {
    assertThat(sut.nthUglyNumber(6, 2, 3, 1000)).isEqualTo(9);
  }

  // Step 5: the overlap of a and b is the multiples of lcm(a, b), not of a * b. With 4 and 6 the
  //         sequence is 4, 6, 8, 12, 16 and 12 is shared, although 4 * 6 = 24. Subtracting k / 24
  //         leaves 12 counted twice and answers 12
  @Test
  void n5PairOverlapUsesLcmNotProduct() {
    assertThat(sut.nthUglyNumber(5, 4, 6, 1000)).isEqualTo(16);
  }

  // Step 6: when one divisor divides the others, only the smallest matters. The sequence is
  //         2, 4, 6, 8, 10. Here every pairwise lcm equals the larger of the two, so both the
  //         no-subtraction count and the product-as-lcm count answer 8, and a solution that drops
  //         the three-way term answers 12
  @Test
  void n5NestedDivisorsCollapseToTheSmallest() {
    assertThat(sut.nthUglyNumber(5, 2, 4, 8)).isEqualTo(10);
  }

  // Step 7: the three-way term. 30 is divisible by all three, so the single terms add it three
  //         times and the pair terms remove it three times. It has to be added back once.
  //         count(30) = 15 + 10 + 6 - 5 - 3 - 2 + 1 = 22. Without the final + 1 the count at 30
  //         is 21 and the answer slides to 32
  @Test
  void n22CommonMultipleOfAllThreeIsAddedBack() {
    assertThat(sut.nthUglyNumber(22, 2, 3, 5)).isEqualTo(30);
  }

  // Step 8: the three-way term uses lcm(a, b, c) as well. 6, 10 and 15 are pairwise non-coprime
  //         with every lcm equal to 30, while a * b * c = 900. The sequence is 6, 10, 12, 15, 18,
  //         20, 24, 30, 36, 40, 42. Products everywhere answer 36, and correct pair lcms with a
  //         product for the triple answer 45
  @Test
  void n11TripleOverlapUsesLcmNotProduct() {
    assertThat(sut.nthUglyNumber(11, 6, 10, 15)).isEqualTo(42);
  }

  // Step 9: the answer does not depend on the order of the divisors. Steps 7 and 8 again with
  //         the arguments rotated, which catches a formula that handles one pair differently
  //         from the other two
  @Test
  void divisorOrderDoesNotMatter() {
    assertThat(sut.nthUglyNumber(22, 5, 2, 3)).isEqualTo(30);
    assertThat(sut.nthUglyNumber(11, 15, 6, 10)).isEqualTo(42);
  }

  // ===========================================================================================
  // Official examples (Steps 10-12).
  // ===========================================================================================

  // Step 10: the ugly numbers are 2, 3, 4, 5, 6, 8, 9, 10 and the 3rd is 4. The answer is a
  //          multiple of a divisor, not a divisor itself. Returning the nth smallest of a, b, c
  //          answers 5
  @Test
  void leetCodeExample1() {
    assertThat(sut.nthUglyNumber(3, 2, 3, 5)).isEqualTo(4);
  }

  // Step 11: the ugly numbers are 2, 3, 4, 6, 8, 9, 10, 12 and the 4th is 6. c = 4 is itself a
  //          multiple of a = 2, so 4 is listed once. Counting it for both a and c answers 4
  @Test
  void leetCodeExample2() {
    assertThat(sut.nthUglyNumber(4, 2, 3, 4)).isEqualTo(6);
  }

  // Step 12: the ugly numbers are 2, 4, 6, 8, 10, 11, 12, 13 and the 5th is 10. The first five
  //          all come from a alone, before b = 11 and c = 13 contribute anything
  @Test
  void leetCodeExample3() {
    assertThat(sut.nthUglyNumber(5, 2, 11, 13)).isEqualTo(10);
  }

  // ===========================================================================================
  // Constraint bounds (Steps 13-16). Answers reach 2 * 10^9. Enumerating ugly numbers one by one,
  // or scanning every integer up to the answer, needs on the order of 10^9 steps with several
  // divisions each and does not fit in the timeout. A binary search on the answer with an O(1)
  // count finishes in about 31 probes.
  // ===========================================================================================

  // Step 13: the largest answer the statement guarantees, 2 * 10^9. It fits in an int, but with
  //          lo = 1 and hi = 2 * 10^9 the first probe moves lo past 10^9, and on the second probe
  //          lo + hi exceeds Integer.MAX_VALUE. The midpoint becomes -647483647 unless it is
  //          computed in long or as lo + (hi - lo) / 2
  @Test
  @Timeout(value = 1, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void nMaxAnswerAtTheUpperLimitOfTheResultRange() {
    assertThat(sut.nthUglyNumber(1_000_000_000, 2, 2, 2)).isEqualTo(2_000_000_000);
  }

  // Step 14: the same upper limit reached through all seven terms of the count.
  //          count(2 * 10^9) = 1466666666 and count(2 * 10^9 - 1) = 1466666665. A search whose
  //          upper bound is below 2 * 10^9 cannot return this
  @Test
  @Timeout(value = 1, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void largeNWithThreeCoprimeDivisorsLandsOnTheUpperLimit() {
    assertThat(sut.nthUglyNumber(1_466_666_666, 2, 3, 5)).isEqualTo(2_000_000_000);
  }

  // Step 15: a * b * c = 10^18, the largest product allowed, with the largest n. a = 1 makes every
  //          integer ugly, so the answer is n. lcm(b, c) is 10^9, but b * c is 10^18, so an lcm
  //          written as b * c / gcd in int overflows before the division. A solution that drops
  //          the three-way term answers 1000000001
  @Test
  @Timeout(value = 1, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void nMaxWithTheLargestAllowedProduct() {
    assertThat(sut.nthUglyNumber(1_000_000_000, 1, 1_000_000_000, 1_000_000_000))
        .isEqualTo(1_000_000_000);
  }

  // Step 16: an lcm that does not fit in an int even when computed carefully.
  //          lcm(1000000, 999999) = 999999000000, which is above every candidate answer, so its
  //          term contributes 0. Stored in an int it wraps to -728379968 and the term turns
  //          negative. count(2 * 10^9) = 2000 + 2000 + 2000000 - 0 - 2000 - 2 + 0 = 2001998
  @Test
  @Timeout(value = 1, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void pairLcmLargerThanIntRange() {
    assertThat(sut.nthUglyNumber(2_001_998, 1_000_000, 999_999, 1000)).isEqualTo(2_000_000_000);
  }

  // ===========================================================================================
  // Hygiene (Step 17).
  // ===========================================================================================

  // Step 17: one instance answers several inputs of different sizes, out of order, with the
  //          largest in the middle. This catches lcms or search bounds cached on the instance
  //          instead of being computed per call
  @Test
  @Timeout(value = 1, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void oneInstanceAnswersManyInputs() {
    assertThat(sut.nthUglyNumber(22, 2, 3, 5)).isEqualTo(30);
    assertThat(sut.nthUglyNumber(1_000_000_000, 2, 2, 2)).isEqualTo(2_000_000_000);
    assertThat(sut.nthUglyNumber(1, 1, 1, 1)).isEqualTo(1);
    assertThat(sut.nthUglyNumber(11, 6, 10, 15)).isEqualTo(42);
    assertThat(sut.nthUglyNumber(5, 2, 11, 13)).isEqualTo(10);
  }
}
