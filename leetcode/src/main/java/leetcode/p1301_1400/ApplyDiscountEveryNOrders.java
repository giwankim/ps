package leetcode.p1301_1400;

/**
 * <a href="https://leetcode.com/problems/apply-discount-every-n-orders/">1357. Apply Discount Every
 * n Orders</a>
 *
 * @implNote Time {@code O(p)} for the constructor and {@code O(m)} for {@code getBill}, space
 *     {@code O(1)}, where {@code p} is the number of products in the catalog and {@code m} is the
 *     number of distinct products in the bill; the price table is a fixed 201-slot array indexed by
 *     product id.
 */
public class ApplyDiscountEveryNOrders {
  public static class Cashier {
    private final int n;
    private int count;
    private final int discount;
    private final int[] price = new int[201];

    public Cashier(int n, int discount, int[] products, int[] prices) {
      this.n = n;
      this.count = 0;
      this.discount = discount;
      for (int i = 0; i < products.length; i++) {
        price[products[i]] = prices[i];
      }
    }

    public double getBill(int[] product, int[] amount) {
      count++;
      double bill = 0;
      for (int i = 0; i < product.length; i++) {
        bill += price[product[i]] * amount[i];
      }
      if (count % n == 0) {
        bill -= bill * discount / 100;
      }
      return bill;
    }
  }
}
