# shop-tests

The starter project of **Lab-06: Testing in Java Web Applications (JUnit, Mockito)**.

It is a small shop application that works, and it has **no tests at all**. Writing them is the lab:
`src/test` is empty on purpose.
The merged test suite includes **270** default tests (**266** Surefire + **4** Failsafe) plus **1** Playwright E2E test (`@Tag("e2e")`, excluded by default), covering unit testing, parameterized testing, Mockito, Spring Boot slice testing, integration testing, regression tests, consumer contracts, and browser E2E testing.

JaCoCo enforces a minimum of 80% line coverage.
The achieved line coverage from `./mvnw -B clean verify` is **91.08%** (245/269 lines).
> CI status: [Passing — GitHub Actions (pre-merge Task 5 run)](https://github.com/KhornVictor/FlopSister/actions/runs/50953084364) — _update this link to the new run after pushing the latest commit to `Lab06-TestinginJavaWebApplications`._

## What you need

| Tool   | Version | Check with |
|--------|---------|------------|
| JDK    | 25      | `java -version` |
| Maven  | 3.9     | not needed, the project brings `./mvnw` |
| Git    | any     | `git --version` |
| Docker | any     | `docker version`, needed for Task 5 only |

## First steps

```bash
unzip shop-tests.zip && cd shop-tests
chmod +x mvnw                    # macOS and Linux only: a zip file loses the "executable" flag
git init && git add . && git commit -m "starter"

./mvnw -q verify                 # BUILD SUCCESS, there are no tests yet
./mvnw spring-boot:run           # the application on http://localhost:8080
```

On Windows type `mvnw` or `.\mvnw` instead of `./mvnw`.

## Try the application

`./mvnw spring-boot:run` starts the **dev** profile. It needs no database and no other server:

- the data is in an in-memory H2 database and is gone when you stop the application;
- three demo products exist: `KB-01`, `MS-01`, `CB-01`;
- the application answers its own price requests (every new product costs 49.90);
- the log shows two demo tokens, one for the user `alice` and one for the administrator `admin`.

Every URL under `/api` needs a token. Copy one from the log:

```text
Demo token, user alice (ROLE_USER):  eyJhbGciOiJIUzI1NiJ9...
Demo token, user admin (ROLE_ADMIN): eyJhbGciOiJIUzI1NiJ9...
```

```bash
TOKEN=eyJhbGciOiJIUzI1NiJ9...        # paste the whole token

curl -H "Authorization: Bearer $TOKEN" http://localhost:8080/api/products
curl -H "Authorization: Bearer $TOKEN" "http://localhost:8080/api/products?q=key"
curl -H "Authorization: Bearer $TOKEN" http://localhost:8080/api/products/1

# these two need the admin token
curl -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" \
     -d '{"sku":"HS-01","name":"Headset"}' http://localhost:8080/api/products
curl -X PATCH -H "Authorization: Bearer $TOKEN" "http://localhost:8080/api/products/1/stock?delta=-2"
```

The product page needs no token: <http://localhost:8080/products/KB-01>

## The REST API

| Request | Who | Answer |
|---------|-----|--------|
| `GET /api/products` | any user | `200`, all products |
| `GET /api/products?q=key` | any user | `200`, products whose name contains `key` |
| `GET /api/products/{id}` | any user | `200`, or `404` |
| `POST /api/products` with `{"sku": "...", "name": "..."}` | ADMIN | `201` and a `Location` header, or `400`, `409` (SKU exists), `503` (no price) |
| `PATCH /api/products/{id}/stock?delta=-2` | ADMIN | `200`, or `404`, `409` (not enough stock) |
| `GET /products/{sku}` | everybody | the HTML product page, or `404` |

A product looks like this:

```json
{"id": 1, "sku": "KB-01", "name": "Mechanical Keyboard", "priceCents": 4990, "stock": 5}
```

Every error is a problem detail (`application/problem+json`):

```json
{"status": 404, "title": "Not Found", "detail": "Product 999 not found", "instance": "/api/products/999"}
```

Without a token the answer is `401`; with a token that lacks the role ADMIN, `POST` and `PATCH` answer `403`.

## The code

Read it before you test it. Every class is small, and its Javadoc states the rules it must follow.

```text
edu.itc.shop
├── ShopApplication            starts the application; the beans Clock, TaxTable, MoneyFormatter; the dev profile
├── domain/      Money, Percent, Product (JPA entity, table "product"), OrderStatus
├── service/     PricingService, TaxTable, PriceLine      VAT and discounts
│                IdGenerator                              order numbers
│                PriceClient                              calls the external price API
│                ProductService                           create, get, search, restock
│                ProductNotFoundException, InsufficientStockException, PriceUnavailableException
├── repository/  ProductRepository                        Spring Data JPA
├── web/         ProductController (/api/products), ApiExceptionHandler, dto/ ProductDto, CreateProduct
│                ProductPageController (/products/{sku})  the HTML page of the challenge's end-to-end test
├── security/    SecurityConfig, JwtFilter, JwtService, JwtClaims
└── util/        MoneyFormatter
```

`JwtException` is the class of the JWT library: `io.jsonwebtoken.JwtException`.

## Settings

| Property | Meaning | Where the value comes from |
|----------|---------|----------------------------|
| `spring.datasource.*` | the database: PostgreSQL in production | environment `SHOP_DB_URL`, `SHOP_DB_USER`, `SHOP_DB_PASSWORD` |
| `shop.jwt.secret` | signs the tokens, at least 32 bytes | environment `SHOP_JWT_SECRET` |
| `shop.jwt.ttl` | how long a token is valid | `1h` |
| `shop.price-api.base-url` | the external price API | environment `SHOP_PRICE_API_URL` |

- `src/main/resources/application.yml` holds the real settings and no secret.
- `src/main/resources/application-dev.yml` is the dev profile of `./mvnw spring-boot:run`.
- `src/test/resources/application-test.yml` is the **test** profile. You create it in the lab's Setup step.

## Notes for the tests (Spring Boot 4)

Spring Boot 4 moved the test support into new packages. These imports are the ones that work here:

| You use | Import |
|---------|--------|
| `@WebMvcTest` | `org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest` |
| `@DataJpaTest` | `org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest` |
| `TestEntityManager` | `org.springframework.boot.jpa.test.autoconfigure.TestEntityManager` |
| `@RestClientTest` | `org.springframework.boot.restclient.test.autoconfigure.RestClientTest` |
| `TestRestTemplate` | `org.springframework.boot.resttestclient.TestRestTemplate` |
| `@AutoConfigureTestRestTemplate` | `org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate` |
| `@MockitoBean` | `org.springframework.test.context.bean.override.mockito.MockitoBean` |
| `@ServiceConnection` | `org.springframework.boot.testcontainers.service.connection.ServiceConnection` |

Three things that are easy to miss:

- A `@SpringBootTest` only has a `TestRestTemplate` bean when the class also carries
  `@AutoConfigureTestRestTemplate`.
- `@WebMvcTest` does not load `SecurityConfig`. When a test needs the real rules (roles, no CSRF), add
  `@Import(SecurityConfig.class)` **and** a `@MockitoBean JwtService`, because the security chain needs one.
- `./mvnw test -Dtest='edu.itc.shop.regression.**'` runs every test of one package (two stars).

## Running the tests

```bash
./mvnw test                      # unit and slice tests (Surefire)
./mvnw verify                    # after Task 5: also the *IT classes (Failsafe) and the coverage gate
./mvnw test -Dtest=MoneyTest     # one class
```

### Challenge tests

#### Regression suite (`#101`, `#102`, `#103`)

```bash
./mvnw test -Dtest='edu.itc.shop.regression.**'
```

On Windows PowerShell, quote the `-Dtest` argument:

```powershell
.\mvnw.cmd test "-Dtest=edu.itc.shop.regression.**"
```

#### Consumer-driven contract test (Pact JVM)

Runs `PriceClient` against the Pact mock server and writes `target/pacts/shop-price-api.json`
containing only the fields `PriceClient` reads (`amount` and `currency`):

```bash
./mvnw test -Dtest=PriceClientPactTest
```

#### End-to-end test (Playwright)

`ProductPageE2E` is tagged `@Tag("e2e")` and excluded from the default `./mvnw test` build.
The `e2e` Maven profile activates automatically when `-Dgroups=e2e` is passed.

Run standalone (starts the application on a random port with the `test` profile and seeds `KB-01`):

```bash
./mvnw test -Dgroups=e2e
```

Or run against an already running server (for example `./mvnw spring-boot:run`):

```bash
./mvnw -q test -Dgroups=e2e -Dshop.url=http://localhost:8080
```

Playwright `1.56.0` is used to match the pre-installed Chromium revision (`chromium-1194`). If browsers
are not yet installed on another machine, install Chromium once with:

```bash
./mvnw exec:java -e -Dexec.mainClass=com.microsoft.playwright.CLI -Dexec.args="install chromium"
```

#### Mutation testing (PIT)

```bash
./mvnw test-compile org.pitest:pitest-maven:mutationCoverage
```

Open `target/pit-reports/index.html` for the HTML report and see [MUTATION.md](MUTATION.md) for the
before/after analysis.

## Task Progress & Summaries

| Section | Test classes | Current tests | Status |
|---|---|---:|---|
| Task 1 · JUnit 6 unit tests | `MoneyTest`, `PricingServiceTest` | 11 | Done (`2f7d6a8`) |
| Task 2 · Parameterized & repeated | `PricingRulesParamTest`, `IdGeneratorTest` | 222 | Done (`97a8617`) |
| Task 3 · Mockito service tests | `ProductServiceTest`, `MoneyFormatterSpyTest` | 12 | Done (`c72ce4e`) |
| Task 4 · Slice tests | `ProductControllerTest`, `ProductRepositoryTest`, `ProductQueryTest`, `JwtFilterTest` | 11 | Done (`02e00f9`) |
| Task 5 · ITs, JaCoCo gate & CI | `ProductApiIT`, `ProductRepositoryPostgresIT`, `PriceClientTest` | 6 (2 Surefire + 4 Failsafe) | Done (`eb5a9d5`) |
| Challenge · Regression, Pact, E2E, PIT | `Bug101–103*Test`, `PriceClientPactTest`, `ProductPageE2E` (`e2e`), `TaxTableTest`, `ProductTest` | 8 default + 1 e2e | Done (`637c896`–`2f8cbf7`) |

Default `./mvnw -B clean verify` runs **270** tests (**266** Surefire + **4** Failsafe; `0` failures, `0` errors, `0` skipped) with **91.08%** JaCoCo line coverage, and `ProductPageE2E` is excluded by `@Tag("e2e")`.

## Task 1 — Unit Tests with JUnit 6 - Khorn Victor (e20230078)

Pure unit tests (no Spring, no Mockito) using JUnit Jupiter lifecycle annotations, `@Nested`, `@DisplayName`, `assertAll`, `assertThrows`, and AssertJ:

- `MoneyTest` (7 tests, `src/test/java/edu/itc/shop/domain/MoneyTest.java`):
  - Verifies `Money.of("10.00")` keeps scale `2` with `assertAll`.
  - Covers `plus()`, `times(3)`, negative amount rejection (message contains `"negative"`), and mismatched currency rejection.
  - `@Nested` `rounding` class covers half-up rounding (`10.005` → `10.01`) and `percentOff(Percent.of(15))` on `100.00` → `85.00`.
- `PricingServiceTest` (4 tests, `src/test/java/edu/itc/shop/service/PricingServiceTest.java`):
  - Loads `TaxTable` once in `@BeforeAll`, creates a fresh `PricingService` in `@BeforeEach`, and nulls it in `@AfterEach`.
  - Checks `gross(Money.of("10.00"), "DE")` with one `assertAll("gross")` verifying amount, currency, and breakdown size.
  - Uses AssertJ `extracting(PriceLine::label, PriceLine::amount).containsExactly(tuple(...))` for the French VAT breakdown.
  - `@Nested` `WhenCountryIsUnknown` checks `gross()` and `breakdown()` throw `IllegalArgumentException` mentioning `"XX"`.

```bash
./mvnw test -Dtest=MoneyTest,PricingServiceTest
```

## Task 2 — Parameterized and Repeated Tests - Kim Boramey (e20231250)

This task adds parameterized tests and repeated tests using JUnit Jupiter.

### Parameterized tests

Implemented in `PricingRulesParamTest.java` (21 tests originally; 22 after the Challenge added the `Money.ZERO` discount case):

- `@CsvSource` — tests VAT rates for DE, FR, IE, and an empty country.
- `@CsvFileSource` — reads tax calculation test cases from `src/test/resources/fixtures/tax-rates.csv`.
- `@MethodSource` — tests discount calculations, including 0%, 15%, 50% (on `0.01` and `Money.ZERO`), 100%, and 33% discounts.
- `@NullAndEmptySource` and `@ValueSource` — verify that null, empty, and blank SKUs are rejected.
- `@EnumSource` — verifies that PAID, SHIPPED, and CANCELLED orders are not editable, while NEW orders remain editable.

### Repeated tests

Implemented in `IdGeneratorTest.java` (200 invocations):

- Uses `@RepeatedTest` to generate and validate 200 order IDs.
- Checks that each ID matches the format `ORD-[0-9A-Z]{8}`.
- Checks that all generated IDs are unique, reporting `RepetitionInfo` in failure messages.

```bash
./mvnw test -Dtest='*ParamTest,IdGeneratorTest'
```

| Test class | Tests | Failures | Errors |
|---|---:|---:|---:|
| IdGeneratorTest | 200 | 0 | 0 |
| PricingRulesParamTest | 22 | 0 | 0 |
| **Total** | **222** | **0** | **0** |

## Task 3 — Mockito: Isolating `ProductService` - Be Mengseang (e20230455)

Unit tests for `ProductService` with mocked boundaries and a real `MoneyFormatter` spy, supported by test data helpers:

- Test data helpers:
  - `src/test/java/edu/itc/shop/testing/ProductBuilder.java` — fluent builder (`aProduct().withSku(...).withName(...).withPriceCents(...).withStock(...).build()`) with a unique default SKU.
  - `src/test/java/edu/itc/shop/testing/Products.java` — object mother providing `keyboard()` and `soldOutMouse()`.
- `ProductServiceTest` (7 tests originally; 10 after the Challenge added 3 `restock()` tests to kill PIT mutants):
  - Uses `@ExtendWith(MockitoExtension.class)`, `@Mock ProductRepository`, `@Mock PriceClient`, `@Captor ArgumentCaptor<Product>`, and a fixed `Clock`.
  - Covers `create()` (verifies `prices.currentPrice` runs before `repo.save` with `InOrder`, checks captured SKU, `priceCents`, and `createdAt`), price API failure (`thenThrow` + `never()`), `get()` found/not-found, `search()` blank/matching, and `restock()` (negative overflow rejected, exact zero allowed, positive delta saved, missing product throws).
- `MoneyFormatterSpyTest` (2 tests):
  - Uses `@Spy MoneyFormatter(Locale.GERMANY)` to verify real formatting (`"49,90 €"`) and partial stubbing via `doReturn("n/a").when(formatter).format(Money.ZERO)` with `verify(formatter, times(1)).format(Money.ZERO)`.
- Strict-stubs demonstration (`UnnecessaryStubbingException`) is documented in [NOTES.md](NOTES.md).

```bash
./mvnw test -Dtest=ProductServiceTest,MoneyFormatterSpyTest
```

## Task 4 — Slice Tests (`@WebMvcTest`, `@DataJpaTest`, JWT Filter) - Heng Meylorng (e20230260)

Layer-isolated Spring Boot 4 slice tests (timings recorded in [NOTES.md](NOTES.md)):

- `ProductControllerTest` (5 tests, `@WebMvcTest(ProductController.class)` + `@Import(SecurityConfig.class)` + `MockMvcTester` + `@MockitoBean`):
  - `GET /api/products` as `@WithMockUser` → `200`, first name `"Mechanical Keyboard"`.
  - `GET /api/products/999` when missing → `404` `application/problem+json` with `"Product 999 not found"`.
  - `POST /api/products` with blank name as `ROLE_ADMIN` → `400` `application/problem+json` with `$.errors[0].field == "name"` and no service interactions.
  - `POST /api/products` as `ROLE_USER` → `403`, unauthenticated → `401` (service `create()` never called).
- `ProductRepositoryTest` (2 tests, `@DataJpaTest` + `@ActiveProfiles("test")` + `TestEntityManager`):
  - Persists products, calls `flush()` and `clear()`, asserts `findByNameContainingIgnoreCase("KEYBOARD")` and empty `findBySku("nope")`.
  - Verifies duplicate SKU throws `PersistenceException` on `persistAndFlush`.
- `ProductQueryTest` (1 test, `@DataJpaTest` + `@ActiveProfiles("test")` + `@Sql("/fixtures/products.sql")`):
  - Asserts `countByPriceCentsLessThan(2000) == 2`.
- `JwtFilterTest` (3 tests, `@WebMvcTest(ProductController.class)` + `@Import({SecurityConfig.class, JwtFilter.class})` + `MockMvc`):
  - Missing `Authorization` header → `401` and `JwtService` never called.
  - Valid `Bearer good` → `200` and authenticated username `"alice"`.
  - Expired `Bearer old` → `401` `application/problem+json` with `"detail": "expired"`.

```bash
./mvnw test -Dtest=ProductControllerTest,ProductRepositoryTest,ProductQueryTest,JwtFilterTest
```

## Task 5 — Integration Tests, Coverage Gate, and CI - Hour Samnang (e20230372)

Merged in `eb5a9d5` (`samnang-task5-lab6`):

- `ProductApiIT` (2 tests, Failsafe, `@SpringBootTest(webEnvironment = RANDOM_PORT)` + `@AutoConfigureTestRestTemplate` + `@ActiveProfiles("test")` + `@MockitoBean PriceClient`):
  - `POST /api/products` with admin JWT → `201` with `Location` header, then `GET` the location → `200` with `"Mechanical Keyboard"`.
  - `GET /api/products/999` → `404` problem detail with `"Product 999 not found"`.
- `ProductRepositoryPostgresIT` (2 tests, Failsafe, `@DataJpaTest` + `@Testcontainers(disabledWithoutDocker = true)` + `@ServiceConnection PostgreSQLContainer("postgres:17-alpine")`):
  - Verifies `findByNameContainingIgnoreCase("KEYBOARD")` and native PostgreSQL `ILIKE` query `searchByPattern("%KEY%")` on real PostgreSQL (skipped cleanly when Docker is unavailable).
- `PriceClientTest` (2 tests, Surefire, `@RestClientTest(PriceClient.class)` + `MockRestServiceServer`):
  - Parses a `200` JSON response to `Money.of("49.90")` and calls `server.verify()`.
  - Maps `5xx` server errors to `PriceUnavailableException` containing status `500` and SKU.
- Build & CI:
  - `maven-failsafe-plugin` runs `*IT` classes in the `verify` phase.
  - `jacoco-maven-plugin` `0.8.14` generates reports and enforces `>= 0.80` bundle line coverage (achieved **91.08%**; lowest 3 classes documented in [NOTES.md](NOTES.md)).
  - `.github/workflows/ci.yml` runs `./mvnw -B --no-transfer-progress verify` on `push` (`main`, `'lab-*'`, `Lab06-TestinginJavaWebApplications`, `samnang-task5-lab6`) and `pull_request`, and uploads Surefire, Failsafe, and JaCoCo reports as artifacts.

```bash
./mvnw -B verify
```

## Challenge — Regression Suite, Pact Contract, Playwright E2E, and PIT - Khorn Victor (e20230078)

- **Regression suite** (`src/test/java/edu/itc/shop/regression/`, 3 tests):
  - `Bug101RestockRegressionTest`: rejects `delta` that would push stock below zero (`ProductService.restock`). Red: `637c896`, fix: `5876042`.
  - `Bug102SearchRegressionTest`: strips leading/trailing whitespace before querying (`ProductService.search`). Red: `0985490`, fix: `54d79f9`.
  - `Bug103DiscountRegressionTest`: aligns `PricingService.discounted` with `Money.percentOff` using `RoundingMode.HALF_UP`. Red: `4e54091`, fix: `8118b3d`.
- **Consumer-driven contract** (`PriceClientPactTest`, 1 test, commit `f396285`):
  - Pact JVM (`au.com.dius.pact.consumer:junit5:4.7.7`, V4 spec) generates and commits `target/pacts/shop-price-api.json` with regex matchers for path, `amount`, and `currency` only (no `sku`).
- **End-to-end test** (`ProductPageE2E`, 1 test tagged `@Tag("e2e")`, commit `e13d3d0`):
  - Uses Playwright `1.56.0` (headless Chromium) to open `/products/KB-01`, verify heading and `"49,90 €"` price, click **Add to cart**, and assert cart counter updates from `0` to `1`.
  - Excluded from default `./mvnw test`; activated automatically with `-Dgroups=e2e` (see [Running the tests](#end-to-end-test-playwright)).
- **Mutation testing** (PIT `1.31.1` + `pitest-junit5-plugin:1.2.3`, commit `2f8cbf7`):
  - Added `TaxTableTest` (3 tests) and `ProductTest` (1 test) plus targeted tests/assertions in `ProductServiceTest` and `PricingRulesParamTest`.
  - Pre-merge: **67/77 (87%) → 77/77 (100%)**; post-merge (with JaCoCo plugin active): **67/68 (99%) → 68/68 (100%)** (**96%** line coverage on mutated classes). Full table in [MUTATION.md](MUTATION.md).