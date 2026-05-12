package com.framework.utils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * ExtentReportManager — Manages ExtentReports lifecycle.
 *
 * DESIGN DECISIONS:
 *  - Single ExtentReports instance (singleton) shared across all tests
 *  - ThreadLocal<ExtentTest> — each parallel thread logs to its own test node
 *  - initReports() called once in TestListener @onStart
 *  - flushReports() called once in TestListener @onFinish
 *  - createTest() / getTest() used per test method via TestListener
 */
public class ExtentReportManager {

    private static final Logger log = LogManager.getLogger(ExtentReportManager.class);

    // Single shared ExtentReports instance
    private static ExtentReports extent;

    // ThreadLocal ExtentTest — parallel-safe, each thread logs independently
    private static final ThreadLocal<ExtentTest> threadLocalTest = new ThreadLocal<>();

    private ExtentReportManager() {
        throw new UnsupportedOperationException("Utility class");
    }

    /**
     * Initializes ExtentReports with SparkReporter.
     * Called ONCE before the entire test suite starts (TestListener onStart).
     */
    public static void initReports() {
        String reportPath = ConfigReader.get("extent.report.dir") + "ExtentReport.html";
        ExtentSparkReporter sparkReporter = new ExtentSparkReporter(reportPath);

        // Report appearance configuration
        sparkReporter.config().setTheme(Theme.DARK);
        sparkReporter.config().setDocumentTitle("Automation Test Report");
        sparkReporter.config().setReportName("Selenium Framework - Saucedemo");
        sparkReporter.config().setEncoding("UTF-8");

        extent = new ExtentReports();
        extent.attachReporter(sparkReporter);

        // System info shown in report dashboard
        extent.setSystemInfo("Application", "Saucedemo");
        extent.setSystemInfo("Base URL", ConfigReader.get("base.url"));
        extent.setSystemInfo("Browser", ConfigReader.get("browser"));
        extent.setSystemInfo("Environment", "QA");
        extent.setSystemInfo("Tester", System.getProperty("user.name"));

        log.info("ExtentReports initialized. Report will be saved at: {}", reportPath);
    }

    /**
     * Creates a new ExtentTest node for the given test name.
     * Called at the start of each test method via TestListener.
     *
     * @param testName name of the test method
     */
    public static void createTest(String testName) {
        ExtentTest test = extent.createTest(testName);
        threadLocalTest.set(test);
        log.debug("ExtentTest created for: {}", testName);
    }

    /**
     * Returns the ExtentTest node bound to the current thread.
     * Used by TestListener to log pass/fail/screenshot.
     *
     * @return ExtentTest for the current thread
     */
    public static ExtentTest getTest() {
        return threadLocalTest.get();
    }

    /**
     * Flushes all test results to the HTML report file.
     * Called ONCE after the entire test suite finishes (TestListener onFinish).
     */
    public static void flushReports() {
        if (extent != null) {
            extent.flush();
            log.info("ExtentReports flushed successfully.");
        }
    }
}
