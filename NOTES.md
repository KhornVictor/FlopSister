# Lab-06 notes

Fill this file in while you work. The grader reads it.

## Bugs found in `src/main` (Tasks 1 to 5)

Do not fix them yet: write down the class, what you expected and what happened. The challenge is where you fix bugs.

-

## Task 3: the strict-stubs failure

I created a temporary test named StrictStubsDemoTest.java to demonstrate Mockito Strict Stubs.

I intentionally configured an unused stub:

when(repo.countByPriceCentsLessThan(1000))
        .thenReturn(5L);

The test did not call this mocked method.

I ran: ./mvnw -Dtest=StrictStubsDemoTest test

Test result

The test produced the expected UnnecessaryStubbingException.

Exception excerpt: org.mockito.exceptions.misusing.UnnecessaryStubbingException:

Unnecessary stubbings detected.
Clean & maintainable test code requires zero unnecessary code.

Following stubbings are unnecessary:
1. -> at edu.itc.shop.service.StrictStubsDemoTest.demonstratesUnusedStubbing(StrictStubsDemoTest.java:19)

Please remove unnecessary stubbings or use 'lenient' strictness.

Explanation

Mockito Strict Stubs detects unnecessary stubbing when a mock is configured but the stubbed method is never used.

This helps keep unit tests clean and maintainable.

Resolution

After recording the demonstration, I removed the temporary StrictStubsDemoTest.java file. The final test suite should pass without unnecessary stubbing.

## Task 4: how long do the tests take?

| Test class | Kind | Time |
|------------|------|------|
| MoneyTest | unit | 0.088 s |
| ProductControllerTest | web slice | 0.646 s |
| ProductRepositoryTest | JPA slice | 0.190 s |
| ProductQueryTest | JPA SQL fixture slice | 4.018 s |
| JwtFilterTest | web slice with security | 1.820 s |

## Task 5: coverage

Line coverage of the whole project (from `./mvnw -B clean verify`, excluding `ShopApplication` and `**/dto/**`): **91.08% (245 out of 269 lines)**.

- Required line coverage: 80%
- Instruction coverage: 88.96% (1112 / 1250)
- Branch coverage: 81.67% (49 / 60)

The three classes with the lowest line coverage:

| Class | Missed lines | Covered lines | Coverage |
|---|---:|---:|---:|
| ProductPageController | 8 | 4 | 33.33% |
| ApiExceptionHandler | 3 | 9 | 75.00% |
| Percent | 1 | 4 | 80.00% |

The overall line coverage exceeds the required threshold by 11.08 percentage points. No additional exclusions or extra coverage tests were necessary.

The default verification suite contains **270 tests**: **266** regular tests executed by Surefire and **4** integration tests executed by Failsafe (plus **1** Playwright `e2e` test excluded from the default build and run with `-Dgroups=e2e`).


## Other observations

-
