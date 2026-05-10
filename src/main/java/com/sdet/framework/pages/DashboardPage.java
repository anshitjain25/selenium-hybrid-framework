package com.sdet.framework.pages;

import com.sdet.framework.base.BasePage;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

/**
 * DashboardPage - Page Object for the post-login Dashboard.
 */
public class DashboardPage extends BasePage {

    @FindBy(css = ".welcome-message")
    private WebElement welcomeMessage;

    @FindBy(id = "user-menu")
    private WebElement userMenu;

    @FindBy(linkText = "Logout")
    private WebElement logoutLink;

    @FindBy(css = ".dashboard-title")
    private WebElement dashboardTitle;

    public boolean isDashboardDisplayed() {
        return isDisplayed(dashboardTitle);
    }

    public String getWelcomeMessage() {
        return getText(welcomeMessage);
    }

    public LoginPage logout() {
        log.info("Logging out");
        click(userMenu);
        click(logoutLink);
        return new LoginPage();
    }
}
