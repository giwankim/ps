# Design problems

A constructor plus methods, `Cashier` and friends. The file is named after the
problem title, like every other solution, and the class the judge instantiates
goes inside it as a `public static class` under the judge's own name:

```java
/** <a href="https://leetcode.com/problems/apply-discount-every-n-orders/">1357. ...</a> */
public class ApplyDiscountEveryNOrders {
  public static class Cashier {
    public Cashier(int n, int discount, int[] products, int[] prices) {
      throw new UnsupportedOperationException("Not implemented yet");
    }

    public double getBill(int[] product, int[] amount) {
      throw new UnsupportedOperationException("Not implemented yet");
    }
  }
}
```

The script writes the stub in this shape and prints the import line for the
test.

One exception: when the title-derived name and the judge's name are the same
(`LRU Cache` and `LRUCache`, `Min Stack` and `MinStack`), Java does not allow
the nesting, so the class stays top-level. The script detects this and says so.
Older design solutions that sit top-level under the judge's name (`NumArray`,
`SnapshotArray`) predate this layout; leave them where they are.

## The test

The test is named after the outer class and imports the nested one, so its
bodies read `new Cashier(...)` as they would on the judge. There is no shared
`sut` field: each test constructs its own instance on its first line, which also
keeps the stub's constructor exception inside the test method instead of turning
it into a class-instantiation error.

```java
import leetcode.p1301_1400.ApplyDiscountEveryNOrders.Cashier;

class ApplyDiscountEveryNOrdersTest {
  // Step 1: ...
  @Test
  void n1SingleUnitOfTheOnlyProductCostsItsPrice() {
    Cashier cashier = new Cashier(1, 0, new int[] {1}, new int[] {1});
    assertThat(cashier.getBill(new int[] {1}, new int[] {1})).isCloseTo(1.0, within(TOLERANCE));
  }
}
```

## The progression

Specs are operation sequences rather than single calls. In place of the floor,
rule, and interaction groups, write each method alone, then the interleavings
that make the data structure interesting: eviction on overflow, re-insert of an
existing key, read of a key just evicted.

The hygiene step changes too. Instead of one instance answering many inputs,
interleave calls on two instances built with different arguments. That catches a
counter or a table declared `static` inside the nested class, which no
single-instance sequence can.
