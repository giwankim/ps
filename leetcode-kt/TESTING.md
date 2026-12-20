# Testing Style Guide

Tests in this module use JUnit 5 with AssertJ, the same pair as the Java
`leetcode/` module, so a suite reads the same in either language.

Tests committed before this guide changed are Kotest `FunSpec` specs. Leave them
as they are, and write new tests in the style below.

## Skeleton

```kotlin
package leetcode.p0301_0400

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class CoinChangeTest {
    val sut = CoinChange()

    // Step 1: the smallest amount. No coins are needed to make 0
    @Test
    fun amount0NeedsNoCoins() {
        assertThat(sut.coinChange(intArrayOf(1), 0)).isZero()
    }
}
```

## Structure

- Keep each test file focused on one class, named `{Class}Test`, in the same
  range package as the class it tests.
- Declare `sut` once as a class property. Do not create it again in every test
  unless a test needs isolation.
- For a design problem (a constructor plus methods), construct the instance on
  the first line of each test instead.

## Naming

- Write one `@Test` function per case, with a camelCase name that says which
  behavior it pins down. When a test goes red, the name is the diagnosis.
- When the problem is parameterized by a scalar, use the `<param><value>`
  prefix (`n1ReturnsSinglePair`, `k3PicksThreeLargest`), so the report sorts in
  the order of the progression.
- Put a `// Step N:` comment above each test that names the wrong solution the
  case rules out.
- Use `@ParameterizedTest` only when the rows are mechanical variations of one
  scenario and no row has its own story.

## Assertions

Use AssertJ `assertThat` throughout. Do not mix in Kotest matchers or JUnit
assertions.

- `Int` or `Long`: `assertThat(sut.f(x)).isEqualTo(6)`, and `.isZero()` for 0
- `Boolean`: `.isTrue()` or `.isFalse()`
- `IntArray` or `List<T>` where order matters: `.containsExactly(1, 2, 3)`
- order unspecified: `.containsExactlyInAnyOrder(...)`, and say so in the comment

## Large inputs

Build them with a deterministic generator such as `IntArray(n) { it % 7 }`,
never `Random`. Give each a timeout that runs on a separate thread, so a
solution that is too slow fails instead of hanging the build:

```kotlin
@Test
@Timeout(value = 5, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
fun maxLengthInputFinishesInTime() {
    assertThat(sut.f(IntArray(100_000) { it % 7 })).isEqualTo(42)
}
```

## Running

Always filter to the class you are working on:

    ./gradlew :leetcode-kt:test --tests 'leetcode.p0301_0400.CoinChangeTest'
