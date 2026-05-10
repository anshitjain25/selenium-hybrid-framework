package com.sdet.framework.listeners;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * ExtentReportListener - Generates HTML test reports via TestNG listener.
 *
 * Registered in testng.xml as a listener.
 * Uses ThreadLocal<ExtentTest> to support parallel test reporting.
 */
public class ExtentReportListener implements ITestListener {

    private static final Logger log = LogManager.getLogger(ExtentReportListener.class);
    private static ExtentReports extentReports;
    private static final ThreadLocal<ExtentTest> extentTest = new ThreadLocal<>();

    private static final String REPORT_PATH = "reports/ExtentReport_"
            + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss"))
            + ".html";

    // ─── Setup & Teardown ─────────────────────────────────────────────────────

    @Override
    public void onStart(ITestContext context) {
        ExtentSparkReporter spark = new ExtentSparkReporter(REPORT_PATH);
        spark.config().setTheme(Theme.DARK);
        spark.config().setDocumentTitle("Automation Test Report");
        spark.config().setReportName(context.getName());

        extentReports = new ExtentReports();
        extentReports.attachReporter(spark);
        extentReports.setSystemInfo("Framework", "Selenium Hybrid");
        extentReports.setSystemInfo("Environment", System.getProperty("env", "QA"));
        extentReports.setSystemInfo("Author", "Anshit Jain");

        log.info("Extent report initialized: {}", REPORT_PATH);
    }

    @Override
    public void onFinish(ITestContext context) {
        if (extentReports != null) {
            extentReports.flush();
            log.info("Extent report saved: {}", REPORT_PATH);
        }
    }

    // ─── Test Events ──────────────────────────────────────────────────────────

    @Override
    public void onTestStart(ITestResult result) {
        ExtentTest test = extentReports.createTest(result.getMethod().getMethodName(),
                result.getMethod().getDescription());
        extentTest.set(test);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        getTest().log(Status.PASS, "Test passed");
    }

    @Override
    public void onTestFailure(ITestResult result) {
        getTest().log(Status.FAIL, result.getThrowable());
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        getTest().log(Status.SKIP, "Test skipped: " + result.getThrowable());
    }

    // ─── Static API (used from BaseTest) ─────────────────────────────────────

    public static void startTest(String testName, String description) {
        if (extentReports != null) {
            ExtentTest test = extentReports.createTest(testName, description);
            extentTest.set(test);
        }
    }

    public static void logPass(String message) {
        if (getTest() != null) getTest().log(Status.PASS, message);
    }

    public static void logFail(String message) {
        if (getTest() != null) getTest().log(Status.FAIL, message);
    }

    public static void logInfo(String message) {
        if (getTest() != null) getTest().log(Status.INFO, message);
    }

    public static void logSkip(String message) {
        if (getTest() != null) getTest().log(Status.SKIP, message);
    }

    private static ExtentTest getTest() {
        return extentTest.get();
    }
}
