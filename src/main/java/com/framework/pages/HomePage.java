package com.framework.pages;

import com.framework.utils.WaitUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * HomePage — Page Object Model class for the Saucedemo inventory/products page.
 * URL after login: https://www.saucedemo.com/inventory.html
 *
 * DESIGN DECISIONS:
 *  - Locators only — no assertions, no driver setup
 *  - WaitUtils used before every element interaction
 *  - isLoaded() verifies successful navigation to this page
 *    — called in test assertions after login
 *  - Locators and actions are kept to what is needed for LoginTest scope
 */
public class HomePage {

    private static final Logger log = LogManager.getLogger(HomePage.class);
    private final WebDriver driver;

    // ─────────────────────────────────────────────────────────────
    // Locators
    // ─────────────────────────────────────────────────────────────
    private static final By PAGE_TITLE        = By.cssSelector(".title");
    private static final By PRODUCT_CONTAINER = By.id("inventory_container");
    private static final By MENU_BUTTON       = By.id("react-burger-menu-btn");
    private static final By LOGOUT_LINK       = By.id("logout_sidebar_link");
    private static final By SHOPPING_CART     = By.cssSelector(".shopping_cart_link");

    /**
     * Constructor — receives driver from LoginPage after successful login.
     *
     * @param driver WebDriver instance from BaseTest.getDriver()
     */
    public HomePage(WebDriver driver) {
        this.driver = driver;
        log.debug("HomePage initialized");
    }

    // ─────────────────────────────────────────────────────────────
    // Page State Checks — used in test class assertions
    // ─────────────────────────────────────────────────────────────

    /**
     * Returns true if the inventory/products page has loaded correctly.
     * Checks: URL contains "inventory" AND product container is visible.
     *
     * Called in LoginTest to assert successful login navigation.
     *
     * @return true if home page is fully loaded
     */
    public boolean isLoaded() {
        try {
            boolean urlCorrect = WaitUtils.waitForUrlContains(driver, "inventory");
            boolean containerVisible = WaitUtils
                    .waitForVisibility(driver, PRODUCT_CONTAINER)
                    .isDisplayed();
            log.info("HomePage isLoaded check — URL: {} | Container: {}",
                    urlCorrect, containerVisible);
            return urlCorrect && containerVisible;
        } catch (Exception e) {
            log.error("HomePage did not load as expected: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Returns the page title text ("Products").
     * Used in test assertions to verify correct page.
     *
     * @return page title string
     */
    public String getPageTitle() {
        String title = WaitUtils.waitForVisibility(driver, PAGE_TITLE).getText();
        log.debug("HomePage title: {}", title);
        return title;
    }

    /**
     * Returns the current browser URL.
     * Used in test assertions to verify navigation.
     *
     * @return current URL string
     */
    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    // ─────────────────────────────────────────────────────────────
    // Page Actions
    // ─────────────────────────────────────────────────────────────

    /**
     * Logs out by opening the burger menu and clicking Logout.
     * Returns LoginPage after logout redirect.
     *
     * @return LoginPage instance after logout
     */
    public LoginPage logout() {
        log.info("Logging out from HomePage");
        WaitUtils.waitForClickability(driver, MENU_BUTTON).click();
        WaitUtils.waitForClickability(driver, LOGOUT_LINK).click();
        log.info("Logout successful — redirected to LoginPage");
        return new LoginPage(driver);
    }
}
