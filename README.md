# Shopping Cart — Cucumber BDD (Part A)

**Repository:** https://github.com/heyMateen/ast-cart-bdd

A small Behaviour-Driven-Development exercise. The system under test is a plain Java
`shop.Cart` class (no Spring, no database, no browser). The behaviour is described in
Gherkin and wired to the Java code with Cucumber 7 running on the JUnit 5 platform.

- **Java:** 17
- **Build tool:** Maven
- **BDD:** Cucumber 7 (`cucumber-java`, JUnit Platform engine, picocontainer)
- **Test platform:** JUnit 5 (`junit-platform-suite`, `junit-jupiter`)

---

## How to run it

From this folder (`cart-bdd/`):

```bash
# Run every scenario
mvn test
```

Maven downloads the dependencies the first time, compiles `Cart.java`, and then runs
the Cucumber suite through the `RunCucumberTest` runner. When it finishes you should
see something like `Tests run: 19, Failures: 0, Errors: 0`.

### Running scenarios by tag

Scenarios are tagged `@smoke`, `@regression` and `@negative`. The feature itself is
tagged `@regression`, so every scenario is a regression test; the quick happy-path
checks are additionally tagged `@smoke`, and the error cases `@negative`.

```bash
# Only the smoke tests (the quick happy path)
mvn test -Dcucumber.filter.tags="@smoke"

# Only the negative / error tests
mvn test -Dcucumber.filter.tags="@negative"

# Everything except the negative tests
mvn test -Dcucumber.filter.tags="not @negative"

# Combine tags (smoke OR negative)
mvn test -Dcucumber.filter.tags="@smoke or @negative"
```

> On Windows PowerShell, keep the quotes exactly as shown, e.g.
> `mvn test "-Dcucumber.filter.tags=not @negative"`.

---

## Reports

A plain `mvn test` always produces two reports (configured in
`src/test/resources/junit-platform.properties`):

| Report | Location |
| ------ | -------- |
| HTML (self-contained, open in a browser) | `target/cucumber-report.html` |
| JSON (machine-readable) | `target/cucumber-report.json` |

A copy of the HTML and JSON report is also committed under [`reports/`](reports/) so the
result is visible in the repository without having to run the build first. Open
[`reports/cucumber-report.html`](reports/cucumber-report.html) in any browser.

---

## Project layout

```
cart-bdd/
├─ pom.xml                                  Maven build + dependencies
├─ README.md                                this file
├─ reports/                                 committed copy of the HTML/JSON report
└─ src/
   ├─ main/java/shop/
   │  └─ Cart.java                          the system under test (all business logic)
   └─ test/
      ├─ java/shop/
      │  ├─ RunCucumberTest.java            @Suite runner that launches Cucumber
      │  ├─ CartSteps.java                  step definitions (Given/When/Then)
      │  ├─ Hooks.java                      @Before / @After / @AfterStep
      │  ├─ World.java                      shared state injected by picocontainer
      │  └─ ParameterTypes.java             custom {money} parameter type
      └─ resources/
         ├─ junit-platform.properties       glue, reporting and default config
         └─ features/
            └─ cart.feature                 the Gherkin specification
```

---

## The rules the cart implements

| Area | Rule |
| ---- | ---- |
| Catalogue | Pen $2, Notebook $5, Backpack $40, Headphones $60. Max 10 of any one item. |
| Adding items | Quantity ≥ 1 (else *"Quantity must be at least 1"*). Adding an item already in the cart increases its quantity. Over 10 is refused. |
| Discount codes | `SAVE10` = 10% off any subtotal. `SAVE20` = 20% off **only** when the subtotal is $100 or more. Anything else → *"Invalid code"*. |
| Shipping | $5 flat, but **free** once the discounted subtotal reaches $50. |

---

## Where each task requirement lives

| Requirement | Where |
| ----------- | ----- |
| 1A Maven setup + `@Suite` runner | `pom.xml`, `RunCucumberTest.java` |
| 1B Feature file, ≥6 scenarios, Given/When/Then/And/But | `cart.feature` |
| 1C Step definitions, Cucumber Expressions `{int}`/`{string}`/`{double}`, 8+ reused steps | `CartSteps.java` |
| 1D Implementation, logic kept out of steps | `Cart.java` |
| 1E Three negative scenarios | `cart.feature` (`@negative`) |
| 2A Background + Scenario Outline with Examples | `cart.feature` |
| 2B Data table read with `asMaps()` | `the customer adds these items` step |
| 2C `@ParameterType` custom type (`{money}`) | `ParameterTypes.java` |
| 2D `@Before` / `@After` / `@AfterStep` hooks | `Hooks.java` |
| 2E Tags + default config | tags in `cart.feature`, defaults in `junit-platform.properties` |
| 2F HTML + JSON reporting | `junit-platform.properties`, `reports/` |
| 2G Shared `World` via picocontainer, caught exceptions, exact messages | `World.java`, `CartSteps.java` |
