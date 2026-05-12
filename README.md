# 🧪 SeleniumHybridFramework

![Java](https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Selenium](https://img.shields.io/badge/Selenium-4.18.1-43B02A?style=for-the-badge&logo=selenium&logoColor=white)
![TestNG](https://img.shields.io/badge/TestNG-7.9.0-FF6C37?style=for-the-badge)
![Cucumber](https://img.shields.io/badge/Cucumber-7.15.0-23D96C?style=for-the-badge&logo=cucumber&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-3.x-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white)
![ExtentReports](https://img.shields.io/badge/ExtentReports-5.1.1-blue?style=for-the-badge)
![Log4j2](https://img.shields.io/badge/Log4j2-2.22.1-red?style=for-the-badge)

> A production-ready **Selenium Hybrid Automation Framework** built from scratch — combining the power of **Page Object Model**, **Cucumber BDD**, **TestNG**, and **ExtentReports** to deliver clean, scalable, and maintainable end-to-end test automation.

---

## 📌 Table of Contents

- [Project Overview](#-project-overview)
- [Application Under Test](#-application-under-test)
- [Tech Stack](#-tech-stack)
- [Framework Architecture](#-framework-architecture)
- [Folder Structure](#-folder-structure)
- [Key Design Decisions](#-key-design-decisions)
- [Test Scenarios Covered](#-test-scenarios-covered)
- [How to Run Tests](#-how-to-run-tests)
- [Test Reports](#-test-reports)
- [What I Learned Building This](#-what-i-learned-building-this)
- [Author](#-author)

---

## 📖 Project Overview

This framework is a **hybrid test automation solution** that merges two complementary testing approaches:

- **TestNG** — for unit and integration-level test execution, parallel runs, and listeners
- **Cucumber BDD** — for behavior-driven feature files that make test scenarios readable by both technical and non-technical stakeholders

The framework is designed to be **config-driven**, **thread-safe**, and **report-rich** — qualities that matter in real enterprise QA environments.

---

## 🛒 Application Under Test

| Property | Details |
|---|---|
| **Application** | SauceDemo |
| **URL** | [https://www.saucedemo.com](https://www.saucedemo.com) |
| **Type** | E-commerce web application |
| **Purpose** | Industry-standard demo app for practicing automation |
| **Modules Tested** | Login, Product Catalog, Logout |

---

## 🛠 Tech Stack

| Technology | Version | Purpose |
|---|---|---|
| **Java** | 21 | Core programming language |
| **Selenium WebDriver** | 4.18.1 | Browser automation engine |
| **TestNG** | 7.9.0 | Test execution, parallel runs, listeners |
| **Cucumber** | 7.15.0 | BDD framework — Gherkin feature files |
| **Extent Reports** | 5.1.1 | Rich HTML test execution reports |
| **Log4j2** | 2.22.1 | Structured logging to console and file |
| **Maven** | 3.x | Build tool and dependency management |
| **Git** | Latest | Version control |

---

## 🏗 Framework Architecture

```
┌─────────────────────────────────────────────────────────┐
│                     Test Layer                          │
│         (LoginTest.java / Cucumber Feature Files)       │
└────────────────────────┬────────────────────────────────┘
                         │
┌────────────────────────▼────────────────────────────────┐
│                   Page Object Layer                     │
│              (LoginPage.java / HomePage.java)           │
└────────────────────────┬────────────────────────────────┘
                         │
┌────────────────────────▼────────────────────────────────┐
│                    Base / Utility Layer                 │
│    (BaseTest → ThreadLocal WebDriver, WaitUtils,        │
│     ConfigReader, ExtentReportManager, TestListener)    │
└────────────────────────┬────────────────────────────────┘
                         │
┌────────────────────────▼────────────────────────────────┐
│                  Configuration Layer                    │
│       (config.properties, testng.xml, log4j2.xml)       │
└─────────────────────────────────────────────────────────┘
```

---

## 📁 Folder Structure

```
SeleniumFramework/
│
├── src/main/java/com/framework/
│   ├── base/
│   │   └── BaseTest.java              # ThreadLocal WebDriver setup & teardown
│   ├── pages/
│   │   ├── LoginPage.java             # Login page actions and locators
│   │   └── HomePage.java             # Home/product page actions and locators
│   ├── utils/
│   │   ├── ConfigReader.java          # Reads browser, URL, credentials from properties
│   │   ├── WaitUtils.java             # Centralized explicit wait methods
│   │   └── ExtentReportManager.java   # Initializes and manages HTML reports
│   └── listeners/
│       └── TestListener.java          # TestNG listener — auto screenshot on failure
│
├── src/test/java/
│   ├── com/tests/
│   │   └── LoginTest.java             # TestNG-based test class for login scenarios
│   ├── com/stepDefinitions/           # Cucumber step definition classes (Gherkin → Java)
│   └── com/runners/                   # Cucumber test runners with tag configuration
│
├── src/test/resources/
│   ├── config.properties              # Environment config: browser, URL, credentials
│   ├── log4j2.xml                     # Log4j2 config: console + file appenders
│   ├── testng.xml                     # TestNG suite config: parallel, groups, listeners
│   └── features/                      # Cucumber .feature files written in Gherkin
│
├── logs/                              # Auto-generated log files from test runs
├── reports/                           # Auto-generated ExtentReports HTML reports
└── screenshots/                       # Auto-captured screenshots on test failure
```

---

## 💡 Key Design Decisions

### 1. 📄 Page Object Model (POM)
**Why:** Each page of the application is represented by its own Java class that encapsulates all locators and user actions for that page.

**Benefit:** If the UI changes (e.g., a button ID changes), you update **one file**, not dozens of test methods. This is the foundation of any maintainable automation framework.

---

### 2. 🔒 ThreadLocal WebDriver
**Why:** A single static `WebDriver` instance would be shared across threads, causing tests to interfere with each other during parallel execution.

**Benefit:** `ThreadLocal<WebDriver>` gives each thread its own isolated driver instance, making **parallel test execution safe and reliable** — a must-have in CI/CD pipelines.

```java
// Each thread gets its own WebDriver — no interference
private static ThreadLocal<WebDriver> driver = new ThreadLocal<>();
```

---

### 3. ⏱ Zero Implicit Wait — Explicit Wait as Supervisor
**Why:** Mixing implicit and explicit waits in Selenium causes **unpredictable, compounding timeouts**. This is a well-known anti-pattern.

**Benefit:** Setting implicit wait to `0` and using `WebDriverWait` (explicit wait) everywhere gives **precise, deterministic control** over wait conditions — no more flaky tests due to wait conflicts.

```java
// Implicit wait intentionally set to zero
driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(0));

// Explicit wait used for all element interactions
WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
wait.until(ExpectedConditions.elementToBeClickable(loginButton));
```

---

### 4. ⚙️ Config-Driven Execution
**Why:** Hardcoding browser names, URLs, and credentials directly in test code is a maintenance nightmare and a security risk.

**Benefit:** Centralizing all environment settings in `config.properties` means you can **switch browser or environment without touching a single test class**. CI/CD pipelines can override values via command-line parameters.

```properties
# config.properties
browser=chrome
url=https://www.saucedemo.com
username=standard_user
password=secret_sauce
```

---

### 5. 📸 TestListener — Auto Screenshot on Failure
**Why:** When a test fails, you need immediate visual evidence of what went wrong. Manually adding screenshot code to every test method is tedious and error-prone.

**Benefit:** By implementing `ITestListener`, the framework **automatically captures and attaches a screenshot** to the report whenever any test fails — with zero extra code in the test class itself.

---

### 6. 📊 Extent Reports — Rich HTML Reports
**Why:** TestNG's default XML reports are not stakeholder-friendly. QA leads, managers, and clients need a clear, visual summary of test results.

**Benefit:** ExtentReports generates a **detailed, interactive HTML report** with pass/fail status, execution timeline, screenshots, and step-level logs — making reporting professional and shareable.

---

### 7. 📝 Log4j2 — Structured Logging
**Why:** `System.out.println` is not suitable for production-grade frameworks — logs are lost, unsearchable, and unstructured.

**Benefit:** Log4j2 routes logs to both the **console** (for immediate visibility during local runs) and a **log file** (for post-run analysis and CI/CD debugging). Log levels (INFO, DEBUG, ERROR) make it easy to filter noise.

---

## ✅ Test Scenarios Covered

| # | Test Scenario | Type |
|---|---|---|
| 1 | Valid login with correct credentials | Positive |
| 2 | Invalid login with wrong password | Negative |
| 3 | Login attempt with empty username and password | Edge Case |
| 4 | Product page loads correctly after login | Functional |
| 5 | Logout redirects to login page | Functional |

---

## ▶️ How to Run Tests

### Prerequisites

- Java 21 installed and `JAVA_HOME` configured
- Maven 3.x installed
- Google Chrome / Firefox installed
- ChromeDriver / GeckoDriver available (or use WebDriverManager)

---

### Run All Tests (Default Browser: Chrome)

```bash
mvn clean test
```

---

### Run Tests on a Specific Browser

Pass the browser name as a Maven property:

```bash
# Run on Firefox
mvn clean test -Dbrowser=firefox

# Run on Chrome (default)
mvn clean test -Dbrowser=chrome

# Run on Edge
mvn clean test -Dbrowser=edge
```

---

### Run Specific Cucumber Tags

Use the `cucumber.filter.tags` property to target specific scenarios:

```bash
# Run only smoke tests
mvn clean test -Dcucumber.filter.tags="@smoke"

# Run regression suite
mvn clean test -Dcucumber.filter.tags="@regression"

# Run login-specific scenarios
mvn clean test -Dcucumber.filter.tags="@login"

# Exclude a tag
mvn clean test -Dcucumber.filter.tags="not @wip"

# Combine multiple tags
mvn clean test -Dcucumber.filter.tags="@smoke and @login"
```

---

### Run Tests in Parallel

TestNG parallel execution is configured via `testng.xml`:

```bash
mvn clean test -DsuiteXmlFile=src/test/resources/testng.xml
```

---

### Run a Specific TestNG Test Class

```bash
mvn clean test -Dtest=LoginTest
```

---

## 📊 Test Reports

After every test run, an interactive HTML report is automatically generated.

### Extent Report (HTML)

**Location:**
```
reports/ExtentReport.html
```

**How to open:**
1. Navigate to the `reports/` folder in your project root
2. Open `ExtentReport.html` in any browser
3. View detailed pass/fail breakdown, step logs, and failure screenshots

**Report includes:**
- ✅ Test pass/fail status with color coding
- 📸 Automatic screenshots attached to failed tests
- 🕐 Execution time per test
- 📋 Step-by-step log for each test case
- 📈 Summary dashboard with overall pass rate

---

### Log Files

**Location:**
```
logs/automation.log
```

Log4j2 captures all INFO, DEBUG, and ERROR messages from the entire test run. Useful for debugging failures in CI/CD pipelines where the console output may not be preserved.

---

## 🎓 What I Learned Building This

Building this framework from scratch — not from a tutorial, but through deliberate design decisions — taught me things that no YouTube video could:

- **ThreadLocal is non-negotiable for parallel execution.** I learned this the hard way when flaky tests turned out to be driver instances bleeding across threads.
- **Implicit + explicit wait mixing is a trap.** Understanding *why* Selenium warns against this made me a better automation engineer than just knowing *what* to do.
- **Config-driven design separates junior from senior work.** Hardcoding URLs and credentials is easy; making a framework environment-agnostic takes deliberate architecture.
- **Listeners are underrated.** `ITestListener` opened my eyes to how much automation logic (screenshots, reporting hooks, retry logic) can be centralized outside of test classes.
- **BDD is for communication, not just syntax.** Writing Gherkin feature files forced me to think like a business analyst, not just a developer — which made the test scenarios cleaner and more meaningful.
- **Logging is not optional.** When a CI/CD pipeline fails at 2 AM, structured Log4j2 logs are the difference between a 5-minute fix and a 2-hour investigation.
- **Framework design is a skill in itself.** Writing test cases is one thing. Designing a framework that others can contribute to, extend, and maintain — that is engineering.

---

## 👤 Author

**Suriya** — QA Automation Engineer 
Passionate about building robust, scalable test automation frameworks and bridging the gap between development and quality assurance.

[![LinkedIn](https://img.shields.io/badge/LinkedIn-Connnect-0A66C2?style=for-the-badge&logo=linkedin&logoColor=white)](https://www.linkedin.com/in/suriya-qa/)
[![GitHub](https://img.shields.io/badge/GitHub-Follow-181717?style=for-the-badge&logo=github&logoColor=white)](https://github.com/Suriya9181)

---

> *"Quality is not an act, it is a habit."* — Aristotle

---

⭐ **If this framework helped you or impressed you, please give it a star!**
