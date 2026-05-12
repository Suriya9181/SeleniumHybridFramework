package com.framework.listeners;

import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.Status;
import com.framework.base.BaseTest;
import com.framework.utils.ExtentReportManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

/**
 * TestListener — TestNG ITestListener implementation.
 *
 * DESIGN DECISIONS:
 *  - Registered in testng.xml so it applies to ALL test classes automatically
 *  - Initializes ExtentReports once at suite start, flushes at suite end
 *  - Creates an ExtentTest node per test method
 *  - On FAILURE: captures screenshot automatically and attaches to report
 *  - On SKIP: logs skip reason to report
 *  - No test logic here — only reporting and screenshot concerns
 *
 * Register in testng.xml:
 *   <listeners>
 *     <listener class-name="com.framework.listeners.TestListener"/>
 *   </listeners>
 */
public class TestListener implements ITestListener {

    private static final Logger log = LogManager.getLogger(TestListener.class);

    // ─── Suite Level ───────────────────────────────────────────────

    @Override
    public void onStart(ITestContext context) {
        // Called ONCE before the entire suite starts
        log.info("====== TEST SUITE STARTED: {} ======", context.getName());
        ExtentReportManager.initReports();
    }

    @Override
    public void onFinish(ITestContext context) {
        // Called ONCE after the entire suite finishes — flush writes HTML file
        log.info("====== TEST SUITE FINISHED: {} ======", context.getName());
        log.info("Passed: {} | Failed: {} | Skipped: {}",
                context.getPassedTests().size(),
                context.getFailedTests().size(),
                context.getSkippedTests().size());
        ExtentReportManager.flushReports();
    }

    // ─── Test Method Level ─────────────────────────────────────────

    @Override
    public void onTestStart(ITestResult result) {
        // Called before each @Test method — create report node
        String testName = result.getMethod().getMethodName();
        log.info("------ TEST STARTED: {} ------", testName);
        ExtentReportManager.createTest(testName);
        ExtentReportManager.getTest().info("Test started: " + testName);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        // Called when @Test method passes
        String testName = result.getMethod().getMethodName();
        log.info("✅ TEST PASSED: {}", testName);
        ExtentReportManager.getTest().pass("Test PASSED: " + testName);
    }

    @Override
    public void onTestFailure(ITestResult result) {
        // Called when @Test method throws an exception / assertion fails
        String testName = result.getMethod().getMethodName();
        log.error("❌ TEST FAILED: {} | Reason: {}",
                testName, result.getThrowable().getMessage());

        // Log failure cause to report
        ExtentReportManager.getTest().fail(result.getThrowable());

        // Capture screenshot and attach to ExtentReport
        String screenshotPath = BaseTest.captureScreenshot(testName);
        if (screenshotPath != null) {
            try {
                String relativePath = "../" + screenshotPath;
                ExtentReportManager.getTest()
                        .fail("Screenshot on failure:",
                                MediaEntityBuilder.createScreenCaptureFromPath(relativePath).build());
                log.info("Screenshot attached to report for: {}", testName);
            } catch (Exception e) {
                log.warn("Could not attach screenshot to report: {}", e.getMessage());
            }
        }
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        // Called when @Test method is skipped (dependency failure, etc.)
        String testName = result.getMethod().getMethodName();
        log.warn("⚠️ TEST SKIPPED: {}", testName);
        ExtentReportManager.getTest().skip("Test SKIPPED: " + testName);
        if (result.getThrowable() != null) {
            ExtentReportManager.getTest().skip(result.getThrowable());
        }
    }
}
