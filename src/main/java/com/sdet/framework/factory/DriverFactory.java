package com.sdet.framework.factory;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.firefox.FirefoxDriver;

import java.time.Duration;

/**
 * DriverFactory - Manages WebDriver instances using ThreadLocal for parallel execution.
 *
 * KEY DESIGN DECISIONS (commonly asked in interviews):
 * - ThreadLocal ensures each thread gets its own WebDriver instance → no cross-thread conflicts
 * - Static methods allow access without instantiation → cleaner test code
 * - WebDriverManager eliminates manual driver binary management
 */
public class DriverFactory {

    private static final Logger log = LogManager.getLogger(DriverFactory.class);

    // ThreadLocal ensures thread-safe WebDriver instances during parallel execution
    private static final ThreadLocal<WebDriver> driverThreadLocal = new ThreadLocal<>();

    private DriverFactory() {
        // Utility class — prevent instantiation
    }

    /**
     * Initializes WebDriver based on browser config.
     * Called once per thread (test class) in @BeforeMethod.
     */
    public static void initDriver(String browser, boolean headless) {
        WebDriver driver;
        log.info("Initializing {} driver | Thread: {}", browser, Thread.currentThread().getId());

        switch (browser.toLowerCase().trim()) {
            case "chrome":
                WebDriverManager.chromedriver().setup();
                ChromeOptions chromeOptions = new ChromeOptions();
                if (headless) chromeOptions.addArguments("--headless=new");
                chromeOptions.addArguments("--no-sandbox", "--disable-dev-shm-usage",
                        "--disable-gpu", "--window-size=1920,1080");
                driver = new ChromeDriver(chromeOptions);
                break;

            case "firefox":
                WebDriverManager.firefoxdriver().setup();
                driver = new FirefoxDriver();
                break;

            case "edge":
                WebDriverManager.edgedriver().setup();
                driver = new EdgeDriver();
                break;

            default:
                throw new IllegalArgumentException("Unsupported browser: " + browser);
        }

        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));
        driver.manage().window().maximize();

        driverThreadLocal.set(driver);
        log.info("Driver initialized successfully for thread: {}", Thread.currentThread().getId());
    }

    /**
     * Returns WebDriver for current thread.
     * Use this in all Page classes and tests.
     */
    public static WebDriver getDriver() {
        WebDriver driver = driverThreadLocal.get();
        if (driver == null) {
            throw new IllegalStateException("Driver not initialized for thread: "
                    + Thread.currentThread().getId() + ". Call initDriver() first.");
        }
        return driver;
    }

    /**
     * Quits driver and removes from ThreadLocal to prevent memory leaks.
     * CRITICAL: Always call in @AfterMethod.
     */
    public static void quitDriver() {
        WebDriver driver = driverThreadLocal.get();
        if (driver != null) {
            log.info("Quitting driver for thread: {}", Thread.currentThread().getId());
            driver.quit();
            driverThreadLocal.remove(); // Prevent memory leak
        }
    }
}
