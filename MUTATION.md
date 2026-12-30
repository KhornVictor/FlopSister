# Mutation Testing Report (PIT)

- **Plugins:** `org.pitest:pitest-maven:1.31.1` with `org.pitest:pitest-junit5-plugin:1.2.3`
- **Target classes:** `edu.itc.shop.domain.*`, `edu.itc.shop.service.*`
- **Target tests:** `edu.itc.shop.*Test` (with `@Tag("e2e")` excluded)
- **Output formats:** `HTML`, `XML` (`target/pit-reports/index.html`, `target/pit-reports/mutations.xml`)
- **Command:** `./mvnw -B test-compile org.pitest:pitest-maven:mutationCoverage`

> Note on build config: `pom.xml` sets `<parseSurefireArgLine>false</parseSurefireArgLine>` in PIT because
> Surefire's quoted Mockito `-javaagent` path gets split on spaces by PIT when the local `.m2` directory
> path contains a space.

## Score Before and After

| Metric | Before | After | Delta |
|---|---:|---:|---:|
| Line coverage (mutated classes) | 132/150 (88%) | 139/150 (93%) | +5 pp |
| Mutations generated | 77 | 77 | 0 |
| Mutations killed | 67 (87%) | 77 (100%) | +10 (+13 pp) |
| Survived | 2 | 0 | -2 |
| No coverage | 8 | 0 | -8 |
| Test strength | 97% | 100% | +3 pp |

## Analysis of All Non-Killed Baseline Mutants

Every baseline non-killed mutant (2 `SURVIVED` and 8 `NO_COVERAGE`) represented a genuine missing assertion or untested branch; none were equivalent mutants. All 10 were killed.

| Class | Line | Baseline Status | Mutator | Mutation & Why It Survived | What Changed |
|---|---:|---|---|---|---|
| `edu.itc.shop.domain.Product` (`id()`) | 75 | `SURVIVED` | `EmptyObjectReturnValsMutator` | Replaced `Long` return with `0L`. Unit tests only created unsaved `Product` instances (where `id()` is `null`) and never asserted `dto.id()` was `null`. | Added `assertThat(result.id()).isNull()` in `ProductServiceTest.getReturnsTheRequestedProduct()`. |
| `edu.itc.shop.service.ProductService` (`restock()`) | 67 | `SURVIVED` | `ConditionalsBoundaryMutator` | Changed `<` to `<=` in `product.stock() + delta < 0`. Tests only checked `delta = -10` and `delta = -6` on stock `5`, never the exact boundary `delta = -5` (allowed to reach `0`). | Added `ProductServiceTest.restockAllowsRemovingAllUnitsToReachZero()` (`stock = 5`, `delta = -5` -> stock `0`, `repo.save` called). |
| `edu.itc.shop.domain.Product` (`changeStock()`) | 109 | `NO_COVERAGE` | `MathMutator` | Replaced `stock += delta` with `stock -= delta`. No unit test covered a successful `restock()` call. | Covered by `restockAllowsRemovingAllUnitsToReachZero()` and `restockAddsPositiveDeltaAndSaves()` (`stock = 5`, `delta = 3` -> `8`). |
| `edu.itc.shop.service.ProductService` (`lambda$3` in `restock()`) | 66 | `NO_COVERAGE` | `NullReturnValsMutator` | Replaced `ProductNotFoundException` supplier return with `null`. No unit test called `restock()` for a missing product ID. | Added `ProductServiceTest.restockThrowsWhenProductDoesNotExist()` verifying exception type, message, no `save`, and no `prices` interaction. |
| `edu.itc.shop.service.ProductService` (`restock()`) | 70 | `NO_COVERAGE` | `VoidMethodCallMutator` | Removed call to `product.changeStock(delta)`. Uncovered because only the failing `restock()` branch was tested. | Covered by `restockAllowsRemovingAllUnitsToReachZero()` and `restockAddsPositiveDeltaAndSaves()`, asserting `product.stock()`. |
| `edu.itc.shop.service.ProductService` (`restock()`) | 72 | `NO_COVERAGE` | `NullReturnValsMutator` | Replaced `ProductDto.from(product)` return with `null`. Same untested happy path in `restock()`. | Covered by `restockAllowsRemovingAllUnitsToReachZero()` and `restockAddsPositiveDeltaAndSaves()`, asserting `result.stock()`. |
| `edu.itc.shop.service.PricingService` (`discounted()`) | 54 | `NO_COVERAGE` | `ConditionalsBoundaryMutator` | Changed `>` to `>=` in `net.amount().signum() > 0`. No test called `discounted(Money.ZERO, off)` with `off < 100`, so the short-circuit never reached the third clause. | Added `Arguments.of(Money.ZERO, Percent.of(50), Money.ZERO)` to `PricingRulesParamTest.discountCases()`. |
| `edu.itc.shop.service.PricingService` (`discounted()`) | 54 | `NO_COVERAGE` | `NegateConditionalsMutator` | Negated `net.amount().signum() > 0`. Same missing zero-amount partial-discount case. | Covered by the same `Arguments.of(Money.ZERO, Percent.of(50), Money.ZERO)` case. |
| `edu.itc.shop.service.TaxTable` (`name()`) | 16 | `NO_COVERAGE` | `EmptyObjectReturnValsMutator` | Replaced record accessor `name()` return with `""`. No test read `table.name()`. | Added `TaxTableTest.loadsTableNameAndRates()` asserting `table.name()` equals `"eu-2026"` (plus unknown-table and `null`-country rejection tests). |
| `edu.itc.shop.service.TaxTable` (`rates()`) | 16 | `NO_COVERAGE` | `EmptyObjectReturnValsMutator` | Replaced record accessor `rates()` return with `Collections.emptyMap()`. No test inspected `table.rates()`. | Asserted `DE=19`, `FR=20`, and `IE=23` in `TaxTableTest.loadsTableNameAndRates()`. |

## Post-Merge Verification (After Merging Task 5)

After merging Task 5 (`eb5a9d5`, which adds `jacoco-maven-plugin` and `PriceClientTest`), PIT reported 68 mutations (`132/139 = 95%` line coverage) with one surviving boundary mutant:

| Class | Line | Baseline Status | Mutator | Mutation & Why It Survived | What Changed |
|---|---:|---|---|---|---|
| `edu.itc.shop.domain.Product` (`<init>`) | 61 | `SURVIVED` | `ConditionalsBoundaryMutator` | Changed `priceCents < 0` to `priceCents <= 0`. No test constructed a free product (`priceCents == 0`). | Added `ProductTest.allowsZeroPriceAndRejectsNegativePrice()` asserting `0` is allowed and `-1` throws `IllegalArgumentException`. |

Re-running PIT after adding `ProductTest` reached **68/68 (100%)** mutations killed, **0** no-coverage, **100%** test strength, and **133/139 (96%)** line coverage on mutated classes.

## Remaining Coverage Note

The 11 uncovered lines remaining in mutated classes (`139/150`) are mostly `PriceClient`'s error-handling paths (5xx `onStatus` callback and `catch (ResourceAccessException)`) and `TaxTable`'s `IOException` catch block. PIT's default mutator set does not mutate `throw` statements or `catch` clauses, so they produce no mutants here; Task 5's `PriceClientTest` (not part of this branch) is where `PriceClient` error mapping is tested directly.
