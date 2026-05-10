package com.sdet.framework.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * WaitUtils - Centralized explicit wait strategies.
 *
 * WHY explicit waits over implicit:
 * - Implicit waits apply globally and can cause unpredictable timeouts
 * - Explicit waits are condition-specific and more reliable
 * - Mixing implicit + explicit waits causes double-waiting bugs
 *
 * Used across all Page classes via BasePage.
 */
public class WaitUtils {

    private static final Logger log = LogManager.getLogger(WaitUtils.class);
    private static final int DEFAULT_TIMEOUT = 15;
    private static final int SHORT_TIMEOUT = 5;

    private final WebDriverWait wait;
    private final WebDriverWait shortWait;

    public WaitUtils(WebDriver driver) {
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(DEFAULT_TIMEOUT));
        this.shortWait = new WebDriverWait(driver, Duration.ofSeconds(SHORT_TIMEOUT));
    }

    public WebElement waitForElementVisible(WebElement element) {
        log.debug("Waiting for element to be visible...");
        return wait.until(ExpectedConditions.visibilityOf(element));
    }

    public WebElement waitForElementClickable(WebElement element) {
        log.debug("Waiting for element to be clickable...");
        return wait.until(ExpectedConditions.elementToBeClickable(element));
    }

    public boolean waitForElementInvisible(WebElement element) {
        log.debug("Waiting for element to disappear...");
        return wait.until(ExpectedConditions.invisibilityOf(element));
    }

    public boolean waitForTextInElement(WebElement element, String text) {
        log.debug("Waiting for text '{}' in element...", text);
        return wait.until(ExpectedConditions.textToBePresentInElement(element, text));
    }

    public boolean waitForUrlContains(String urlFragment) {
        log.debug("Waiting for URL to contain '{}'...", urlFragment);
        return wait.until(ExpectedConditions.urlContains(urlFragment));
    }

    public boolean isElementPresentQuickly(WebElement element) {
        try {
            shortWait.until(ExpectedConditions.visibilityOf(element));
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
