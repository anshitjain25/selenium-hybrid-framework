package com.sdet.framework.base;

import com.sdet.framework.factory.DriverFactory;
import com.sdet.framework.listeners.ExtentReportListener;
import com.sdet.framework.utils.ConfigReader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;

import java.lang.reflect.Method;

/**
 * BaseTest - Parent class for all test classes.
 *
 * Responsibilities:
 * - Driver lifecycle management (init + quit)
 * - Config loading
 * - Extent report logging per test
 */
public class BaseTest {

    protected static final Logger log = LogManager.getLogger(BaseTest.class);

    /**
     * Runs before each test method.
     * Browser param comes from testng.xml → supports multi-browser parallel runs.
     */
    @BeforeMethod(alwaysRun = true)
    @Parameters({"browser", "headless"})
    public void setUp(@Optional("chrome") String browser,
                      @Optional("false") String headless,
                      Method method) {

        log.info("===== Starting Test: {} =====", method.getName());
        ExtentReportListener.startTest(method.getName(),
                method.getAnnotation(org.testng.annotations.Test.class) != null
                        ? method.getAnnotation(org.testng.annotations.Test.class).description()
                        : "");

        DriverFactory.initDriver(browser, Boolean.parseBoolean(headless));
        getDriver().get(ConfigReader.getProperty("base.url"));
        log.info("Navigated to: {}", ConfigReader.getProperty("base.url"));
    }

    /**
     * Runs after each test method.
     * Takes screenshot on failure, logs result, quits driver.
     */
    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {
        String testName = result.getMethod().getMethodName();

        if (result.getStatus() == ITestResult.FAILURE) {
            log.error("Test FAILED: {}", testName);
            ExtentReportListener.logFail("Test failed: " + result.getThrowable().getMessage());
        } else if (result.getStatus() == ITestResult.SUCCESS) {
            log.info("Test PASSED: {}", testName);
            ExtentReportListener.logPass("Test passed successfully");
        } else {
            log.warn("Test SKIPPED: {}", testName);
            ExtentReportListener.logSkip("Test skipped");
        }

        DriverFactory.quitDriver();
        log.info("===== Finished Test: {} =====", testName);
    }

    /**
     * Convenience method — accessible in all test classes.
     */
    protected WebDriver getDriver() {
        return DriverFactory.getDriver();
    }
}
