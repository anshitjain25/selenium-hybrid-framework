package com.sdet.tests;

import com.sdet.framework.base.BaseTest;
import com.sdet.framework.pages.DashboardPage;
import com.sdet.framework.pages.LoginPage;
import com.sdet.framework.utils.ConfigReader;
import com.sdet.framework.utils.ExcelUtils;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.List;
import java.util.Map;

/**
 * LoginTest - Test class for Login functionality.
 *
 * Demonstrates:
 * - Positive and negative test cases
 * - Data-driven testing with @DataProvider
 * - Page chaining pattern
 * - TestNG grouping
 */
public class LoginTest extends BaseTest {

    // ─── Positive Tests ───────────────────────────────────────────────────────

    @Test(description = "Valid credentials should redirect to dashboard",
          groups = {"smoke", "regression"})
    public void testValidLogin() {
        LoginPage loginPage = new LoginPage();

        DashboardPage dashboardPage = loginPage.login(
                ConfigReader.getProperty("valid.username"),
                ConfigReader.getProperty("valid.password")
        );

        Assert.assertTrue(dashboardPage.isDashboardDisplayed(),
                "Dashboard should be displayed after valid login");

        log.info("Valid login test passed");
    }

    // ─── Negative Tests ───────────────────────────────────────────────────────

    @Test(description = "Invalid credentials should show error message",
          groups = {"regression"})
    public void testInvalidLogin() {
        LoginPage loginPage = new LoginPage();
        loginPage.enterUsername("invalid@test.com")
                 .enterPassword("wrongpassword")
                 .clickLoginExpectingFailure();

        Assert.assertTrue(loginPage.isErrorDisplayed(),
                "Error message should be displayed for invalid credentials");
        Assert.assertEquals(loginPage.getErrorMessage(), "Invalid username or password",
                "Error message text mismatch");
    }

    @Test(description = "Empty credentials should show validation error",
          groups = {"regression"})
    public void testEmptyCredentials() {
        LoginPage loginPage = new LoginPage();
        loginPage.clickLoginExpectingFailure();

        Assert.assertTrue(loginPage.isErrorDisplayed(),
                "Error should appear for empty credentials");
    }

    // ─── Data-Driven Tests ────────────────────────────────────────────────────

    @Test(description = "Multiple invalid credentials from Excel",
          dataProvider = "invalidLoginData",
          groups = {"regression"})
    public void testInvalidLoginDataDriven(String username, String password, String expectedError) {
        LoginPage loginPage = new LoginPage();
        loginPage.enterUsername(username)
                 .enterPassword(password)
                 .clickLoginExpectingFailure();

        Assert.assertTrue(loginPage.isErrorDisplayed(),
                "Error should appear for: " + username);
        log.info("Data-driven login test passed for user: {}", username);
    }

    @DataProvider(name = "invalidLoginData", parallel = true)
    public Object[][] getInvalidLoginData() {
        List<Map<String, String>> data = ExcelUtils.getTestData(
                "testdata/login_test_data.xlsx", "InvalidLogins");

        return data.stream()
                .map(row -> new Object[]{
                        row.get("username"),
                        row.get("password"),
                        row.get("expectedError")
                })
                .toArray(Object[][]::new);
    }
}
