package com.framework.base;

import com.framework.utils.ConfigReader;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.apache.commons.io.FileUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import java.io.File;
import java.io.IOException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * BaseTest — Parent class for all test classes.
 *
 * DESIGN DECISIONS:
 *  - ThreadLocal<WebDriver>: each parallel thread gets its own driver instance
 *    — no shared state, no race conditions between parallel tests
 *  - implicit.wait = 0 always: WaitUtils explicit waits are the supervisor
 *  - WebDriverManager: auto-downloads the correct ChromeDriver/GeckoDriver
 *    — no manual driver path setup needed
 *  - browser value read from config.properties → supports chrome / firefox
 *  - @BeforeMethod / @AfterMethod: driver created & destroyed per test method
 *  - Screenshots saved to logs/screenshots/ on every test failure
 *
 * Every test class MUST extend BaseTest to get driver access via getDriver()
 */
public class BaseTest {

    private static final Logger log = LogManager.getLogger(BaseTest.class);

    // ─────────────────────────────────────────────────────────────
    // ThreadLocal ensures each parallel test thread has its OWN
    // WebDriver instance — critical for parallel execution safety
    // ─────────────────────────────────────────────────────────────
    private static final ThreadLocal<WebDriver> threadLocalDriver = new ThreadLocal<>();

    /**
     * Returns the WebDriver instance bound to the current thread.
     * Used by Page classes and Test classes to interact with browser.
     *
     * @return WebDriver for the current thread
     */
    public static WebDriver getDriver() {
        return threadLocalDriver.get();
    }

    // ─────────────────────────────────────────────────────────────
    // @BeforeMethod — runs before EACH test method
    // Sets up browser, navigates to base URL
    // ─────────────────────────────────────────────────────────────
    @BeforeMethod
    public void setUp() {
        String browser = ConfigReader.get("browser").toLowerCase();
        log.info("Initializing browser: {}", browser);

        WebDriver driver = createDriver(browser);

        // Bind driver to current thread
        threadLocalDriver.set(driver);

        // implicit wait = 0 always — WaitUtils handles all timing
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(0));

        // Maximize browser window
        driver.manage().window().maximize();

        // Navigate to application URL
        String baseUrl = ConfigReader.get("base.url");
        driver.get(baseUrl);
        log.info("Navigated to: {}", baseUrl);
    }

    // ─────────────────────────────────────────────────────────────
    // @AfterMethod — runs after EACH test method
    // Quits driver and removes ThreadLocal reference to avoid leaks
    // ─────────────────────────────────────────────────────────────
    @AfterMethod
    public void tearDown() {
        WebDriver driver = getDriver();
        if (driver != null) {
            log.info("Closing browser for thread: {}", Thread.currentThread().getId());
            driver.quit();
            // Remove from ThreadLocal to prevent memory leaks in thread pools
            threadLocalDriver.remove();
        }
    }

    // ─────────────────────────────────────────────────────────────
    // Browser factory — creates the correct driver based on config
    // Supports: chrome, firefox (extend here for edge/safari)
    // ─────────────────────────────────────────────────────────────
    private WebDriver createDriver(String browser) {
        return switch (browser) {
            case "chrome" -> {
                // WebDriverManager auto-downloads matching ChromeDriver binary
                WebDriverManager.chromedriver().setup();
                ChromeOptions options = new ChromeOptions();
                // options.addArguments("--headless");  // uncomment for headless mode
                options.addArguments("--disable-notifications");
                options.addArguments("--remote-allow-origins=*");
                log.info("ChromeDriver initialized via WebDriverManager");
                yield new ChromeDriver(options);
            }
            case "firefox" -> {
                WebDriverManager.firefoxdriver().setup();
                FirefoxOptions options = new FirefoxOptions();
                log.info("FirefoxDriver initialized via WebDriverManager");
                yield new FirefoxDriver(options);
            }
            default -> {
                log.error("Unsupported browser in config.properties: '{}'", browser);
                throw new RuntimeException(
                        "Browser not supported: '" + browser +
                                "'. Use 'chrome' or 'firefox' in config.properties");
            }
        };
    }

    // ─────────────────────────────────────────────────────────────
    // Screenshot utility — called by TestListener on every failure
    // Saves PNG to logs/screenshots/ with timestamp + test name
    // ─────────────────────────────────────────────────────────────
    public static String captureScreenshot(String testName) {
        WebDriver driver = getDriver();
        if (driver == null) {
            log.warn("Screenshot skipped — driver is null for test: {}", testName);
            return null;
        }

        try {
            // Capture screenshot as File
            File srcFile = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);

            // Build destination path with timestamp to avoid overwrites
            String timestamp = LocalDateTime.now()
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss"));
            String destPath = ConfigReader.get("screenshot.dir")
                    + testName + "_" + timestamp + ".png";

            File destFile = new File(destPath);

            // Create directories if they don't exist
            destFile.getParentFile().mkdirs();
            FileUtils.copyFile(srcFile, destFile);

            log.info("Screenshot saved: {}", destPath);
            return destFile.getAbsolutePath();

        } catch (IOException e) {
            log.error("Failed to capture screenshot for test: {}", testName, e);
            return null;
        }
    }
}
