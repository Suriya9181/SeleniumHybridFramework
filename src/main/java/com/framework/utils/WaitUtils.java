package com.framework.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * WaitUtils — Centralized explicit wait utility.
 *
 * DESIGN DECISIONS:
 *  - implicit.wait = 0 always (set in BaseTest) — explicit wait is the supervisor
 *  - All waits use timeout from config.properties → "explicit.wait"
 *  - Every Page class uses WaitUtils before interacting with any element
 *  - ThreadLocal<WebDriver> is passed in per call — parallel-execution safe
 *
 * Usage:
 *   WaitUtils.waitForVisibility(driver, locator);
 *   WaitUtils.waitForClickability(driver, locator);
 */
public class WaitUtils {

    private static final Logger log = LogManager.getLogger(WaitUtils.class);

    // Read explicit wait timeout once from config
    private static final int TIMEOUT = ConfigReader.getInt("explicit.wait");

    // ─────────────────────────────────────────────────────────────
    // Private constructor — static utility class, no instantiation
    // ─────────────────────────────────────────────────────────────
    private WaitUtils() {
        throw new UnsupportedOperationException(
                "WaitUtils is a static utility class and cannot be instantiated.");
    }

    // ─────────────────────────────────────────────────────────────
    // Helper: builds a fresh WebDriverWait with the config timeout
    // ─────────────────────────────────────────────────────────────
    private static WebDriverWait getWait(WebDriver driver) {
        return new WebDriverWait(driver, Duration.ofSeconds(TIMEOUT));
    }

    /**
     * Waits until the element located by the given By locator is VISIBLE
     * (present in DOM and displayed on screen).
     *
     * Use before: reading text, asserting content, taking screenshots.
     *
     * @param driver   current WebDriver instance
     * @param locator  By locator for the target element
     * @return         the visible WebElement
     */
    public static WebElement waitForVisibility(WebDriver driver, By locator) {
        log.debug("Waiting for VISIBILITY of element: {}", locator);
        WebElement element = getWait(driver)
                .until(ExpectedConditions.visibilityOfElementLocated(locator));
        log.debug("Element is now VISIBLE: {}", locator);
        return element;
    }

    /**
     * Waits until the element located by the given By locator is CLICKABLE
     * (visible AND enabled — not disabled/covered by overlay).
     *
     * Use before: click(), any button/link interaction.
     *
     * @param driver   current WebDriver instance
     * @param locator  By locator for the target element
     * @return         the clickable WebElement
     */
    public static WebElement waitForClickability(WebDriver driver, By locator) {
        log.debug("Waiting for CLICKABILITY of element: {}", locator);
        WebElement element = getWait(driver)
                .until(ExpectedConditions.elementToBeClickable(locator));
        log.debug("Element is now CLICKABLE: {}", locator);
        return element;
    }

    /**
     * Waits until the element located by the given By locator is PRESENT
     * in the DOM (does NOT need to be visible or displayed).
     *
     * Use before: hidden inputs, elements present but not visible.
     *
     * @param driver   current WebDriver instance
     * @param locator  By locator for the target element
     * @return         the present WebElement
     */
    public static WebElement waitForPresence(WebDriver driver, By locator) {
        log.debug("Waiting for DOM PRESENCE of element: {}", locator);
        WebElement element = getWait(driver)
                .until(ExpectedConditions.presenceOfElementLocated(locator));
        log.debug("Element is PRESENT in DOM: {}", locator);
        return element;
    }

    /**
     * Waits until the element located by the given By locator is INVISIBLE
     * or removed from the DOM.
     *
     * Use after: form submission, loader/spinner disappearance.
     *
     * @param driver   current WebDriver instance
     * @param locator  By locator for the target element
     * @return         true when element is invisible/gone
     */
    public static boolean waitForInvisibility(WebDriver driver, By locator) {
        log.debug("Waiting for INVISIBILITY of element: {}", locator);
        boolean invisible = getWait(driver)
                .until(ExpectedConditions.invisibilityOfElementLocated(locator));
        log.debug("Element is now INVISIBLE/GONE: {}", locator);
        return invisible;
    }

    /**
     * Waits until the page title CONTAINS the given partial text.
     *
     * Use after: navigation, login redirect, page transitions.
     *
     * @param driver        current WebDriver instance
     * @param partialTitle  partial text expected in the page title
     * @return              true when title contains the expected text
     */
    public static boolean waitForTitleContains(WebDriver driver, String partialTitle) {
        log.debug("Waiting for page title to contain: '{}'", partialTitle);
        boolean result = getWait(driver)
                .until(ExpectedConditions.titleContains(partialTitle));
        log.debug("Page title now contains: '{}'", partialTitle);
        return result;
    }

    /**
     * Waits until the URL CONTAINS the given partial URL string.
     *
     * Use after: redirects, login success navigation.
     *
     * @param driver     current WebDriver instance
     * @param partialUrl partial URL expected after navigation
     * @return           true when URL contains the expected string
     */
    public static boolean waitForUrlContains(WebDriver driver, String partialUrl) {
        log.debug("Waiting for URL to contain: '{}'", partialUrl);
        boolean result = getWait(driver)
                .until(ExpectedConditions.urlContains(partialUrl));
        log.debug("URL now contains: '{}'", partialUrl);
        return result;
    }
}
