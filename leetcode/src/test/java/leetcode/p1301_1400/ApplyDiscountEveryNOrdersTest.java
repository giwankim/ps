package leetcode.p1301_1400;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import java.util.Arrays;
import java.util.concurrent.TimeUnit;
import leetcode.p1301_1400.ApplyDiscountEveryNOrders.Cashier;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

class ApplyDiscountEveryNOrdersTest {
  private static final double TOLERANCE = 1e-5;

  // ===========================================================================================
  // The subtotal (Steps 1-5). Every cashier here has n = 2 or discount = 0, and only the first
  // customer pays, so no discount can interfere with the sum of amount[j] * price.
  // ===========================================================================================

  // Step 1: the smallest legal input on every axis (1 <= n, 0 <= discount, one product priced 1,
  //         one unit bought). n = 1 makes this customer a discounted one, and 0 percent off 1 is
  //         still 1
  @Test
  void n1SingleUnitOfTheOnlyProductCostsItsPrice() {
    Cashier cashier = new Cashier(1, 0, new int[] {1}, new int[] {1});
    assertThat(cashier.getBill(new int[] {1}, new int[] {1})).isCloseTo(1.0, within(TOLERANCE));
  }

  // Step 2: amount multiplies the price, 3 * 100. A solution that sums prices and ignores amount
  //         answers 100
  @Test
  void amountMultipliesThePrice() {
    Cashier cashier = new Cashier(2, 50, new int[] {1}, new int[] {100});
    assertThat(cashier.getBill(new int[] {1}, new int[] {3})).isCloseTo(300.0, within(TOLERANCE));
  }

  // Step 3: the subtotal adds up every line of the bill, 2 * 100 + 1 * 300. The catalog also
  //         holds product 2, which this customer did not buy and must not be charged for
  @Test
  void subtotalSumsEveryLineOfTheBill() {
    Cashier cashier = new Cashier(2, 50, new int[] {1, 2, 3}, new int[] {100, 200, 300});
    assertThat(cashier.getBill(new int[] {1, 3}, new int[] {2, 1}))
        .isCloseTo(500.0, within(TOLERANCE));
  }

  // Step 4: the bill is parallel to itself, not to the catalog. product[0] is ID 2, whose price
  //         is 200. A solution that reads prices[j] for the jth line of the bill answers 100
  @Test
  void priceIsLookedUpByProductIdNotByPositionInTheBill() {
    Cashier cashier = new Cashier(2, 50, new int[] {1, 2}, new int[] {100, 200});
    assertThat(cashier.getBill(new int[] {2}, new int[] {1})).isCloseTo(200.0, within(TOLERANCE));
  }

  // Step 5: IDs are arbitrary labels in 1..200, neither sorted nor contiguous, so
  //         2 * 9 + 1 * 5 = 23. Indexing prices by position answers 17, indexing prices by ID runs
  //         off a 3-element array, a lookup table of size 200 has no slot for ID 200, and a binary
  //         search over the unsorted products misses
  @Test
  void productIdsAreSparseUnsortedLabels() {
    Cashier cashier = new Cashier(2, 50, new int[] {50, 10, 200}, new int[] {5, 7, 9});
    assertThat(cashier.getBill(new int[] {200, 50}, new int[] {2, 1}))
        .isCloseTo(23.0, within(TOLERANCE));
  }

  // ===========================================================================================
  // Which customer gets the discount (Steps 6-9). One call to getBill is one customer.
  // ===========================================================================================

  // Step 6: customers are counted from 1, so with n = 3 the first two pay in full and the third
  //         pays half. A counter tested for divisibility before it is incremented discounts the
  //         very first customer and answers 50, 100, 100
  @Test
  void n3ThirdCustomerIsTheFirstToGetTheDiscount() {
    Cashier cashier = new Cashier(3, 50, new int[] {1}, new int[] {100});
    assertThat(cashier.getBill(new int[] {1}, new int[] {1})).isCloseTo(100.0, within(TOLERANCE));
    assertThat(cashier.getBill(new int[] {1}, new int[] {1})).isCloseTo(100.0, within(TOLERANCE));
    assertThat(cashier.getBill(new int[] {1}, new int[] {1})).isCloseTo(50.0, within(TOLERANCE));
  }

  // Step 7: every nth customer, so the discount comes back at customer 4. A one-shot check for
  //         count == n answers 100 for the fourth customer, and a check for count >= n answers 50
  //         for the third
  @Test
  void n2DiscountRecursOnEverySecondCustomer() {
    Cashier cashier = new Cashier(2, 50, new int[] {1}, new int[] {100});
    assertThat(cashier.getBill(new int[] {1}, new int[] {1})).isCloseTo(100.0, within(TOLERANCE));
    assertThat(cashier.getBill(new int[] {1}, new int[] {1})).isCloseTo(50.0, within(TOLERANCE));
    assertThat(cashier.getBill(new int[] {1}, new int[] {1})).isCloseTo(100.0, within(TOLERANCE));
    assertThat(cashier.getBill(new int[] {1}, new int[] {1})).isCloseTo(50.0, within(TOLERANCE));
  }

  // Step 8: n = 1 is legal and means every customer is an nth customer, the first one included
  @Test
  void n1EveryCustomerGetsTheDiscount() {
    Cashier cashier = new Cashier(1, 25, new int[] {1}, new int[] {100});
    assertThat(cashier.getBill(new int[] {1}, new int[] {1})).isCloseTo(75.0, within(TOLERANCE));
    assertThat(cashier.getBill(new int[] {1}, new int[] {1})).isCloseTo(75.0, within(TOLERANCE));
    assertThat(cashier.getBill(new int[] {1}, new int[] {1})).isCloseTo(75.0, within(TOLERANCE));
  }

  // Step 9: the counter counts customers, not bill lines and not units. The first customer has
  //         three lines and the second buys three units, and neither is the third customer. A
  //         counter advanced per line answers 150 first, one advanced per unit does the same
  @Test
  void n3CountsCustomersNotLinesOrUnits() {
    Cashier cashier = new Cashier(3, 50, new int[] {1, 2, 3}, new int[] {100, 100, 100});
    assertThat(cashier.getBill(new int[] {1, 2, 3}, new int[] {1, 1, 1}))
        .isCloseTo(300.0, within(TOLERANCE));
    assertThat(cashier.getBill(new int[] {1}, new int[] {3})).isCloseTo(300.0, within(TOLERANCE));
    assertThat(cashier.getBill(new int[] {1}, new int[] {1})).isCloseTo(50.0, within(TOLERANCE));
  }

  // ===========================================================================================
  // The discount arithmetic (Steps 10-13). n = 1 throughout, so every call is discounted and
  // the only thing under test is bill * ((100 - discount) / 100).
  // ===========================================================================================

  // Step 10: the percentage comes off the whole subtotal of 300, not off one line. Discounting
  //          only the last line answers 200, only the first answers 250
  @Test
  void discountAppliesToTheWholeSubtotal() {
    Cashier cashier = new Cashier(1, 50, new int[] {1, 2}, new int[] {100, 200});
    assertThat(cashier.getBill(new int[] {1, 2}, new int[] {1, 1}))
        .isCloseTo(150.0, within(TOLERANCE));
  }

  // Step 11: discount = 0 is legal. The nth customer is still the nth customer and simply pays
  //          the subtotal
  @Test
  void discount0LeavesTheSubtotalUnchanged() {
    Cashier cashier = new Cashier(1, 0, new int[] {1}, new int[] {100});
    assertThat(cashier.getBill(new int[] {1}, new int[] {1})).isCloseTo(100.0, within(TOLERANCE));
    assertThat(cashier.getBill(new int[] {1}, new int[] {1})).isCloseTo(100.0, within(TOLERANCE));
  }

  // Step 12: discount = 100 is legal too, and the customer pays nothing. A solution that
  //          subtracts discount as a flat amount also answers 0 here, which is why Step 10 exists
  @Test
  void discount100MakesTheBillFree() {
    Cashier cashier = new Cashier(1, 100, new int[] {1}, new int[] {100});
    assertThat(cashier.getBill(new int[] {1}, new int[] {1})).isCloseTo(0.0, within(TOLERANCE));
    assertThat(cashier.getBill(new int[] {1}, new int[] {1})).isCloseTo(0.0, within(TOLERANCE));
  }

  // Step 13: the return type is double because the answer need not be whole. 1 percent off 1 is
  //          0.99 and 33 percent off 3 is 2.01. With int operands, (100 - discount) / 100 truncates
  //          to 0 and answers 0, discount / 100 truncates to 0 and gives no discount at all, and
  //          subtotal * (100 - discount) / 100 truncates to 0 and 2
  @Test
  void discountedBillKeepsItsFraction() {
    Cashier onePercent = new Cashier(1, 1, new int[] {1}, new int[] {1});
    assertThat(onePercent.getBill(new int[] {1}, new int[] {1})).isCloseTo(0.99, within(TOLERANCE));

    Cashier thirtyThreePercent = new Cashier(1, 33, new int[] {1}, new int[] {1});
    assertThat(thirtyThreePercent.getBill(new int[] {1}, new int[] {3}))
        .isCloseTo(2.01, within(TOLERANCE));
  }

  // ===========================================================================================
  // The official example (Step 14).
  // ===========================================================================================

  // Step 14: seven customers at n = 3, so customers 3 and 6 pay half and customer 7 starts a new
  //          cycle at full price. The bills list their products in a different order from the
  //          catalog (7 before 3, then 7, 5, 3, 1, 6, 4, 2), which rules out positional lookup
  @Test
  void leetCodeExample1() {
    Cashier cashier = new Cashier(
        3, 50, new int[] {1, 2, 3, 4, 5, 6, 7}, new int[] {100, 200, 300, 400, 300, 200, 100});
    assertThat(cashier.getBill(new int[] {1, 2}, new int[] {1, 2}))
        .isCloseTo(500.0, within(TOLERANCE));
    assertThat(cashier.getBill(new int[] {3, 7}, new int[] {10, 10}))
        .isCloseTo(4000.0, within(TOLERANCE));
    assertThat(cashier.getBill(new int[] {1, 2, 3, 4, 5, 6, 7}, new int[] {1, 1, 1, 1, 1, 1, 1}))
        .isCloseTo(800.0, within(TOLERANCE));
    assertThat(cashier.getBill(new int[] {4}, new int[] {10})).isCloseTo(4000.0, within(TOLERANCE));
    assertThat(cashier.getBill(new int[] {7, 3}, new int[] {10, 10}))
        .isCloseTo(4000.0, within(TOLERANCE));
    assertThat(cashier.getBill(new int[] {7, 5, 3, 1, 6, 4, 2}, new int[] {10, 10, 10, 9, 9, 9, 7}))
        .isCloseTo(7350.0, within(TOLERANCE));
    assertThat(cashier.getBill(new int[] {2, 3, 5}, new int[] {5, 3, 2}))
        .isCloseTo(2500.0, within(TOLERANCE));
  }

  // ===========================================================================================
  // Constraint bounds (Steps 15-17). At most 1000 calls of at most 200 lines each: even a linear
  // scan of the catalog per line is 4 * 10^7 steps, so the limits do not separate a hash lookup
  // from a scan. The timeouts only guard against a solution that never returns. What the bounds
  // do expose is int overflow and a counter that drifts over a long run.
  // ===========================================================================================

  // Step 15: the largest possible bill, 200 products * price 1000 * amount 1000 = 2 * 10^8. The
  //          subtotal itself fits in an int, but subtotal * (100 - discount) is 1.98 * 10^10 and
  //          does not. Doing that multiplication in int before dividing answers -16748364.8
  @Test
  @Timeout(value = 5, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void maximumBillDoesNotOverflowWhenDiscounted() {
    int[] ids = idsOneTo(200);
    Cashier cashier = new Cashier(1, 1, ids, filled(200, 1000));
    assertThat(cashier.getBill(ids, filled(200, 1000))).isCloseTo(198_000_000.0, within(TOLERANCE));
  }

  // Step 16: the maximum 1000 calls with n = 7, on a catalog stored in descending ID order where
  //          product id costs 5 * id. Every customer buys 3 of each of the 200 products, a subtotal
  //          of 3 * 5 * 20100 = 301500, and exactly customers 7, 14, ..., 994 pay 271350
  @Test
  @Timeout(value = 5, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void n7StaysInStepOverOneThousandCustomers() {
    int[] products = new int[200];
    int[] prices = new int[200];
    Arrays.setAll(products, i -> 200 - i);
    Arrays.setAll(prices, i -> (200 - i) * 5);
    Cashier cashier = new Cashier(7, 10, products, prices);

    int[] ids = idsOneTo(200);
    int[] amounts = filled(200, 3);
    for (int customer = 1; customer <= 1000; customer++) {
      double expected = customer % 7 == 0 ? 271_350.0 : 301_500.0;
      assertThat(cashier.getBill(ids, amounts))
          .as("customer %d", customer)
          .isCloseTo(expected, within(TOLERANCE));
    }
  }

  // Step 17: the maximum n = 10^4 is larger than the 1000 calls that can ever be made, so nobody
  //          is discounted. discount = 100 turns any stray discount into a bill of 0
  @Test
  @Timeout(value = 5, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  void n10000IsNeverReachedInOneThousandCustomers() {
    Cashier cashier = new Cashier(10_000, 100, new int[] {1}, new int[] {1000});
    for (int customer = 1; customer <= 1000; customer++) {
      assertThat(cashier.getBill(new int[] {1}, new int[] {1000}))
          .as("customer %d", customer)
          .isCloseTo(1_000_000.0, within(TOLERANCE));
    }
  }

  // ===========================================================================================
  // Hygiene (Step 18).
  // ===========================================================================================

  // Step 18: two cashiers are two separate tills. Interleaved, each counts only its own customers
  //          and charges from its own catalog. A static counter makes the second cashier's first
  //          customer the "second" one and answers 150, and a static price table makes the first
  //          cashier charge 300 for a product it sells at 100
  @Test
  void twoCashiersKeepSeparateCountersAndCatalogs() {
    Cashier cheap = new Cashier(2, 50, new int[] {1}, new int[] {100});
    Cashier dear = new Cashier(2, 50, new int[] {1}, new int[] {300});
    assertThat(cheap.getBill(new int[] {1}, new int[] {1})).isCloseTo(100.0, within(TOLERANCE));
    assertThat(dear.getBill(new int[] {1}, new int[] {1})).isCloseTo(300.0, within(TOLERANCE));
    assertThat(cheap.getBill(new int[] {1}, new int[] {1})).isCloseTo(50.0, within(TOLERANCE));
    assertThat(dear.getBill(new int[] {1}, new int[] {1})).isCloseTo(150.0, within(TOLERANCE));
  }

  private static int[] idsOneTo(int count) {
    int[] ids = new int[count];
    Arrays.setAll(ids, i -> i + 1);
    return ids;
  }

  private static int[] filled(int length, int value) {
    int[] array = new int[length];
    Arrays.fill(array, value);
    return array;
  }
}
