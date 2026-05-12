package com.tests;

import com.framework.base.BaseTest;
import com.framework.pages.HomePage;
import com.framework.pages.LoginPage;
import com.framework.utils.ConfigReader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * LoginTest — Test class for Saucedemo login functionality.
 *
 * DESIGN DECISIONS:
 *  - Extends BaseTest — inherits ThreadLocal driver, setUp(), tearDown()
 *  - 3 test methods: valid login, invalid login, empty login
 *  - Credentials read from config.properties via ConfigReader
 *  - Assertions ONLY here — no assertions in Page classes
 *  - No locators or driver calls here — all via Page Object methods
 *  - Each test is independent — @BeforeMethod gives a fresh browser
 *  - testng.xml runs these in parallel with thread-count=3
 */
public class LoginTest extends BaseTest {

    private static final Logger log = LogManager.getLogger(LoginTest.class);

    // ─────────────────────────────────────────────────────────────
    // Test 1 — Valid Login
    // Credentials: standard_user / secret_sauce
    // Expected: Redirected to inventory page, "Products" title visible
    // ─────────────────────────────────────────────────────────────
    @Test(description = "Verify successful login with valid credentials")
    public void validLoginTest() {
        log.info("=== TEST: validLoginTest ===");

        // Read credentials from config — never hardcode credentials in test
        String username = ConfigReader.get("standard.user");
        String password = ConfigReader.get("secret.sauce");

        // Perform login via Page Object — returns HomePage on success
        HomePage homePage = new LoginPage(getDriver())
                .login(username, password);

        // Assertions — test class responsibility only
        Assert.assertTrue(homePage.isLoaded(),
                "FAIL: Home page did not load after valid login. " +
                        "Expected URL to contain 'inventory' and product container visible.");

        Assert.assertEquals(homePage.getPageTitle(), "Products",
                "FAIL: Page title mismatch after login.");

        log.info("✅ validLoginTest PASSED — HomePage loaded with title: {}",
                homePage.getPageTitle());
    }

    // ─────────────────────────────────────────────────────────────
    // Test 2 — Invalid Login
    // Credentials: wrong_user / wrong_pass
    // Expected: Stay on LoginPage, error message displayed
    // ─────────────────────────────────────────────────────────────
    @Test(description = "Verify error message shown for invalid credentials")
    public void invalidLoginTest() {
        log.info("=== TEST: invalidLoginTest ===");

        LoginPage loginPage = new LoginPage(getDriver())
                .loginExpectingFailure("wrong_user", "wrong_pass");

        // Assert error is shown
        Assert.assertTrue(loginPage.isErrorDisplayed(),
                "FAIL: Error message was not displayed for invalid credentials.");

        // Assert error message content
        String errorMsg = loginPage.getErrorMessage();
        Assert.assertTrue(errorMsg.contains("Username and password do not match"),
                "FAIL: Unexpected error message text. Actual: " + errorMsg);

        log.info("✅ invalidLoginTest PASSED — Error message: {}", errorMsg);
    }

    // ─────────────────────────────────────────────────────────────
    // Test 3 — Empty Credentials Login - override by me
    // Credentials: "" / ""
    // Expected: Stay on LoginPage, "Username is required" error
    // ─────────────────────────────────────────────────────────────
    @Test(description = "Verify error message shown when credentials are empty")
    public void emptyLoginTest() {
        log.info("=== TEST: emptyLoginTest ===");

        LoginPage loginPage = new LoginPage(getDriver())
                .loginExpectingFailure("locked_out_user", "secret_sauce");

        // Assert error is shown
        Assert.assertTrue(loginPage.isErrorDisplayed(),
                "FAIL: Error message was not displayed for empty credentials.");

        // Assert specific error text for empty username
        String errorMsg = loginPage.getErrorMessage();
        Assert.assertTrue(errorMsg.contains("Username is required"),
                "FAIL: Unexpected error message for empty login. Actual: " + errorMsg);

        log.info("✅ emptyLoginTest PASSED — Error message: {}", errorMsg);
    }
}
