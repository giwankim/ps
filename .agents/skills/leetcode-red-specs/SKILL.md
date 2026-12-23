---
name: leetcode-red-specs
description: Given a LeetCode problem number (or URL/title), create the solution stub that throws UnsupportedOperationException in the ps repo's leetcode/ module and write its failing TDD spec suite, without implementing anything. Use this whenever someone names a LeetCode problem and asks for tests, "TDD tests", "iterative test cases", "red specs", a stub, or tests "without touching the implementation" — including bare asks like "add tests for 1431", "set up 3612", or "stub leetcode 300 and spec it out". It resolves the number to its package, class name, exact Java signature, and statement, and verifies the suite fails on nothing but the stub exception.
---

# LeetCode red specs

The deliverable is two files and a verified red test run:

- `leetcode/src/main/java/leetcode/p{range}/{Class}.java` — a stub whose every
  method throws `UnsupportedOperationException("Not implemented yet")`
- `leetcode/src/test/java/leetcode/p{range}/{Class}Test.java` — a comprehensive
  spec suite that currently fails, and fails **only** with that exception

**Do not implement the solution.** The suite is an executable spec: someone
(often the user, as practice) makes it green later, and the value is entirely in
how precisely the specs pin the problem down. If the request seems to want a
working solution, ask before writing one.

The whole job is four commands: resolve, compute the expected values, write the
test, verify. This file covers an ordinary problem completely, so there is no
need to open an existing test as a model.

## Step 1 — Resolve the problem and write the stub

From the repository root:

```bash
python3 .agents/skills/leetcode-red-specs/scripts/problem_meta.py 1431 --write-stub
```

Pass `--slug two-sum` instead of the number when given a URL or title. This
creates the stub file and prints it, along with the paths, the statement with
its examples and constraints, and the hints. The signature is LeetCode's own, so
do not adjust it to what the examples suggest.

Take from the statement:

- every rule, including the Note sentences — those exist to head off a specific
  wrong reading, and each one deserves its own spec
- the constraints: the floor on `n` decides which "smallest input" spec is even
  legal, and the ceilings decide the stress steps
- every example with its Explanation, which is ground truth for expected values

Some problems need one more step here:

- **The statement or the signature is missing** (a premium problem, or the
  request was refused): read `references/chrome.md`.
- **The script says "Design problem":** read `references/design-problems.md`.
- **The path prints `(EXISTS)`:** the script leaves the class alone. See
  *When the class already exists* below.

## Step 2 — Compute the expected values

A wrong expected value is the one defect the red run cannot catch: everything
fails with the stub exception either way, and the bad number silently misdirects
the implementer. So plan the whole list of steps first (see *The progression*),
then settle all of its numbers with one Python script in the scratchpad, never
in the repo:

- a brute force and the intended algorithm, asserted equal on many small random
  inputs
- each wrong approach a Step comment will name, so that "a greedy that commits
  to the earliest profitable trade answers 10" is a checked number
- one table over all the planned inputs: the expected value beside what each
  wrong approach answers. A step whose wrong approaches all answer correctly
  kills nothing, so change its input here, while that is cheap

Run the brute force only on inputs it can finish. On the constraint-sized ones
use the intended algorithm, plus a second fast one where the answer is not
obvious by construction. Values printed in the official examples are ground
truth, so assert that both implementations reproduce them.

## Step 3 — Write the test file

Write it in one go. Step 4 points at the exact line of anything that is wrong.

```java
package leetcode.p1401_1500;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class KidsWithTheGreatestNumberOfCandiesTest {
  KidsWithTheGreatestNumberOfCandies sut = new KidsWithTheGreatestNumberOfCandies();

  // Step 1: ...
  @Test
  void descriptiveNameOfTheBehavior() {
    assertThat(sut.kidsWithCandies(new int[] {1, 2}, 1)).containsExactly(true, true);
  }
}
```

Package-private class, one shared `sut` field, JUnit 5 and AssertJ only.

One `@Test` per case, never a `@ParameterizedTest` with a long argument list:
when a spec goes red, the method name is the diagnosis. When the problem is
parameterized by a scalar, use the terse `<param><value>` prefix
(`n1ReturnsSinglePair`, `k3PicksThreeLargest`), which makes the sorted report
mirror the progression. Otherwise name the behavior, never spelling numbers out
in words.

### The Step comment is the point

Every test carries a `// Step N:` comment that names **the wrong solution this
case kills**. One that only restates the assertion is dead weight:

```java
  // Step 3: the mirror of Step 2. Every transaction is optional, so a falling market is worth 0 and
  //         never a loss. A solution that always trades, or that reports prices[n-1] - prices[0],
  //         answers -4
```

The implementer reads these as a list of the traps, in the order they are worth
thinking about. When the expected value is not obvious from the input, show the
intermediate state (`altitudes = [0, 1, 3, 6] -> highest is 6`).

Align continuation lines under the text and aim for 100 columns; Step 4 wraps
the lines that run over. Write prose rather than code in
them: no trailing semicolons, and "row 1, column 1" rather than `(1, 1)`, which
trip the commented-out-code rule (S125). Use American spelling.

### The progression

Each step adds a single new idea. Past roughly a dozen tests, group them with
banner comments:

```java
  // ===========================================================================================
  // One transaction or two (Steps 6-9).
  // ===========================================================================================
```

1. **The floor.** The smallest input the constraints actually permit. If
   `2 <= n`, there is no single-element case and writing one is a bug.
2. **One rule per step.** Walk the statement's rules in order. When a rule is
   asymmetric (`word1` goes first, `i < j`), write its mirror as the next step;
   that pair kills the whole family of solutions that confuse the two operands.
3. **Interactions and tie-breaks.** Ties, duplicates, zeros, empty results, the
   case the Note sentence exists to disambiguate. This is usually where the
   problem's real difficulty lives.
4. **The official examples, verbatim**, named `leetCodeExample1`,
   `leetCodeExample2`, … Their comment says what reading each one rules out.
5. **The constraint bounds.** Maximum `n`, extreme values at both ends of the
   range, and any combination that overflows a careless `int`. Build these with
   a deterministic generator (`Arrays.setAll`, a `%`-wrapped ramp,
   `"a".repeat(100)`), never `Random`, in a `private static` helper at the bottom
   of the class when it repeats. Give each a timeout:

   ```java
   @Timeout(value = 2, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
   ```

   `SEPARATE_THREAD` matters: the default mode only checks the clock after the
   method returns, so a genuinely too-slow solution would hang the build. Two
   seconds is deliberate: a plain O(n^2) loop over 10^5 elements takes only 3 to
   6 seconds in Java, so a looser limit passes solutions the judge rejects. Raise
   it only when the intended solution needs it. The banner above this group says
   which complexity classes the timeouts separate ("10^5 elements: O(n^2) needs
   ~10^10 operations and takes several seconds; O(n log n) finishes in
   milliseconds"). When `n` is too small for them to separate any
   realistic ones, say that instead.
6. **Hygiene, last.** One `sut` answers several inputs of different sizes, out of
   order, largest in the middle, which catches state cached on the instance. Do
   not add an "input is not modified" step: the judge allows mutating inputs.

An Easy problem comes to about ten steps and a Hard one to twenty or more. Fewer
than eight usually means an interaction or a bound went unspecified; go back to
the statement rather than padding with variations.

### Assertion idioms by return type

| Return | Idiom |
| --- | --- |
| `int` / `long` | `assertThat(sut.f(x)).isEqualTo(6)`; `.isZero()` for 0 |
| `boolean` | `.isTrue()` / `.isFalse()` |
| `int[]` / `List<T>`, order matters | `.containsExactly(1, 2, 3)` |
| result order unspecified | `.containsExactlyInAnyOrder(...)` — and say so in the comment |
| `List<List<Integer>>` | `.containsExactlyInAnyOrderElementsOf(List.of(List.of(1, 2), ...))` |
| in-place mutation with a returned length | mutate, then `assertThat(Arrays.copyOf(chars, length)).containsExactly(...)` |
| `double` | `.isCloseTo(0.99, within(TOLERANCE))` with the statement's tolerance as a constant |

## Step 4 — Verify that it is red for the right reason

```bash
python3 .agents/skills/leetcode-red-specs/scripts/verify_red.py KidsWithTheGreatestNumberOfCandies
```

This formats the two files, runs the suite, and checks every failure. It picks
the right JDK, touches nobody else's files, and works around an unfinished
solution elsewhere in the module that does not compile. Done looks like this:

```
RED OK: 23 of 23 tests failed with the stub's UnsupportedOperationException
```

Anything else is a real defect, listed with its line: a compile error, an
assertion that ran without calling `sut`, a test that passes, or a comment line
to fix. Correct it and run the command again. A clean first run needs no second.

If you use Gradle directly for some reason, always filter with `--tests`: a bare
`:leetcode:test` runs out of memory on the module's other stubs and hangs.

## Step 5 — Report

Say what the suite pins down, not just that it ran: the count, the exception all
of them fail with, and a short list of the traps the steps encode. That list is
what tells the user whether the spec matches the problem they had in mind. Leave
the files uncommitted.

## When the class already exists

- **As a stub:** write only the tests, against the signature it already has.
- **Implemented:** this is not a red-spec job, since the suite should go green.
  Write it the same way, verify with `--green`, and report any test that fails:
  that is a real bug found.
- **With a second stubbed method** (`lengthOfLIS2` beside a working
  `lengthOfLIS`, an alternative the user intends to write): assert both in every
  test, as `LongestIncreasingSubsequenceTest` does.
