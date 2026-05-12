package com.framework.pages;

import com.framework.utils.WaitUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * LoginPage — Page Object Model class for https://www.saucedemo.com login page.
 *
 * DESIGN DECISIONS:
 *  - Locators are private static final By — defined once, reused everywhere
 *  - NO WebDriverManager / driver setup here — driver passed via constructor
 *  - WaitUtils used before EVERY interaction — no raw findElement() calls
 *  - Methods return types support fluent chaining:
 *      login() returns HomePage (valid login)
 *      loginExpectingFailure() returns LoginPage (stay on page)
 *  - NO assertions here — assertions belong in test classes only
 *  - One class per page — this file handles ONLY login page interactions
 */
public class LoginPage {

    private static final Logger log = LogManager.getLogger(LoginPage.class);
    private final WebDriver driver;

    // ─────────────────────────────────────────────────────────────
    // Locators — private, static, final By objects
    // Defined here once — if UI changes, update only this section
    // ─────────────────────────────────────────────────────────────
    private static final By USERNAME_FIELD    = By.id("user-name");
    private static final By PASSWORD_FIELD    = By.id("password");
    private static final By LOGIN_BUTTON      = By.id("login-button");
    private static final By ERROR_MESSAGE     = By.cssSelector("[data-test='error']");
    private static final By ERROR_CLOSE_BTN   = By.cssSelector(".error-button");

    /**
     * Constructor — receives driver from test class.
     * Page Object does NOT create its own driver.
     *
     * @param driver WebDriver instance from BaseTest.getDriver()
     */
    public LoginPage(WebDriver driver) {
        this.driver = driver;
        log.debug("LoginPage initialized");
    }

    // ─────────────────────────────────────────────────────────────
    // Page Actions — each method performs ONE logical user action
    // ─────────────────────────────────────────────────────────────

    /**
     * Enters the given username into the username field.
     * Clears any existing value before typing.
     *
     * @param username value to enter
     * @return this LoginPage for fluent chaining
     */
    public LoginPage enterUsername(String username) {
        log.debug("Entering username: {}", username);
        WaitUtils.waitForVisibility(driver, USERNAME_FIELD).clear();
        WaitUtils.waitForClickability(driver, USERNAME_FIELD).sendKeys(username);
        return this;
    }

    /**
     * Enters the given password into the password field.
     * Clears any existing value before typing.
     *
     * @param password value to enter
     * @return this LoginPage for fluent chaining
     */
    public LoginPage enterPassword(String password) {
        log.debug("Entering password");
        WaitUtils.waitForVisibility(driver, PASSWORD_FIELD).clear();
        WaitUtils.waitForClickability(driver, PASSWORD_FIELD).sendKeys(password);
        return this;
    }

    /**
     * Clicks the Login button.
     * Returns HomePage — use this for VALID login scenarios.
     *
     * @return new HomePage instance after successful login
     */
    public HomePage clickLogin() {
        log.info("Clicking Login button");
        WaitUtils.waitForClickability(driver, LOGIN_BUTTON).click();
        return new HomePage(driver);
    }

    /**
     * Full login flow for VALID credentials.
     * Fluent: enterUsername → enterPassword → clickLogin → HomePage
     *
     * @param username valid username
     * @param password valid password
     * @return HomePage after successful login
     */
    public HomePage login(String username, String password) {
        log.info("Performing login with username: {}", username);
        return enterUsername(username)
                .enterPassword(password)
                .clickLogin();
    }

    /**
     * Full login flow for INVALID credentials.
     * Stays on LoginPage — returns this for assertion chaining.
     *
     * @param username invalid username
     * @param password invalid password
     * @return this LoginPage (error message visible)
     */
    public LoginPage loginExpectingFailure(String username, String password) {
        log.info("Performing login expecting failure with username: {}", username);
        enterUsername(username);
        enterPassword(password);
        WaitUtils.waitForClickability(driver, LOGIN_BUTTON).click();
        return this;
    }

    // ─────────────────────────────────────────────────────────────
    // Getters — return page state for assertions in test classes
    // ─────────────────────────────────────────────────────────────

    /**
     * Returns the error message text shown after invalid login.
     * Used in test class assertions only.
     *
     * @return error message string
     */
    public String getErrorMessage() {
        String error = WaitUtils.waitForVisibility(driver, ERROR_MESSAGE).getText();
        log.debug("Error message found: {}", error);
        return error;
    }

    /**
     * Returns true if the error message container is displayed.
     *
     * @return true if error is visible
     */
    public boolean isErrorDisplayed() {
        try {
            return WaitUtils.waitForVisibility(driver, ERROR_MESSAGE).isDisplayed();
        } catch (Exception e) {
            log.debug("Error message not displayed");
            return false;
        }
    }
}
