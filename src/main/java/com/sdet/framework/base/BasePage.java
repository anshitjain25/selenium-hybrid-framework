package com.sdet.framework.base;

import com.sdet.framework.factory.DriverFactory;
import com.sdet.framework.utils.WaitUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.Select;

/**
 * BasePage - Parent class for all Page Object classes.
 *
 * Wraps Selenium actions with:
 * - Explicit waits before every interaction
 * - Logging for every action
 * - Stale element retry logic
 * - Consistent error handling
 */
public class BasePage {

    protected final Logger log = LogManager.getLogger(this.getClass());
    protected WaitUtils waitUtils;

    public BasePage() {
        this.waitUtils = new WaitUtils(DriverFactory.getDriver());
        PageFactory.initElements(DriverFactory.getDriver(), this);
    }

    protected WebDriver getDriver() {
        return DriverFactory.getDriver();
    }

    // ─── Core Actions ────────────────────────────────────────────────────────

    protected void click(WebElement element) {
        waitUtils.waitForElementClickable(element);
        log.info("Clicking element: {}", getElementDescription(element));
        try {
            element.click();
        } catch (StaleElementReferenceException e) {
            log.warn("Stale element on click, retrying...");
            element.click(); // retry once
        }
    }

    protected void type(WebElement element, String text) {
        waitUtils.waitForElementVisible(element);
        log.info("Typing '{}' into element: {}", text, getElementDescription(element));
        element.clear();
        element.sendKeys(text);
    }

    protected String getText(WebElement element) {
        waitUtils.waitForElementVisible(element);
        String text = element.getText();
        log.info("Got text: '{}' from element: {}", text, getElementDescription(element));
        return text;
    }

    protected boolean isDisplayed(WebElement element) {
        try {
            return element.isDisplayed();
        } catch (NoSuchElementException | StaleElementReferenceException e) {
            log.warn("Element not found/stale during isDisplayed check");
            return false;
        }
    }

    protected void selectByVisibleText(WebElement dropdown, String text) {
        waitUtils.waitForElementVisible(dropdown);
        log.info("Selecting '{}' from dropdown", text);
        new Select(dropdown).selectByVisibleText(text);
    }

    protected void scrollToElement(WebElement element) {
        log.info("Scrolling to element: {}", getElementDescription(element));
        ((JavascriptExecutor) getDriver()).executeScript("arguments[0].scrollIntoView(true);", element);
    }

    protected void jsClick(WebElement element) {
        log.info("JS click on element: {}", getElementDescription(element));
        ((JavascriptExecutor) getDriver()).executeScript("arguments[0].click();", element);
    }

    protected void hoverOver(WebElement element) {
        log.info("Hovering over element: {}", getElementDescription(element));
        new Actions(getDriver()).moveToElement(element).perform();
    }

    protected String getAttributeValue(WebElement element, String attribute) {
        waitUtils.waitForElementVisible(element);
        return element.getAttribute(attribute);
    }

    // ─── Helpers ─────────────────────────────────────────────────────────────

    private String getElementDescription(WebElement element) {
        try {
            return element.toString().replaceAll(".*-> ", "").replace("]", "");
        } catch (Exception e) {
            return "unknown element";
        }
    }
}
