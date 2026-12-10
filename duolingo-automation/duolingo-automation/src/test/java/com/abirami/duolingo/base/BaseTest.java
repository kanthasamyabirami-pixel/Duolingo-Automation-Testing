package com.abirami.duolingo.base;

import org.openqa.selenium.WebDriver;
import org.testng.SkipException;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import com.abirami.duolingo.config.ConfigReader;
import com.abirami.duolingo.pages.LearnPage;
import com.abirami.duolingo.pages.LoginPage;

/**
 * Parent of every test class.
 * @BeforeMethod opens a fresh browser before EACH test, @AfterMethod closes it,
 * so one failing test can never break the next one.
 */
public class BaseTest {

    protected WebDriver driver;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        String browser = ConfigReader.get("browser", "firefox");
        DriverManager.initDriver(browser, ConfigReader.getBoolean("headless"));
        driver = DriverManager.getDriver();
        driver.get(ConfigReader.get("base.url"));
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        DriverManager.quitDriver();
    }

    /** Logs in with the test account. The test is SKIPPED (not failed) when no account is given. */
    protected LearnPage loginAsTestUser() {
        String email = ConfigReader.get("test.email");
        String password = ConfigReader.get("test.password");
        if (email.isEmpty() || password.isEmpty()) {
            throw new SkipException("No test account. Run with -Dtest.email=... -Dtest.password=...");
        }
        new LoginPage(driver).openLoginForm().login(email, password);
        return new LearnPage(driver).waitUntilLoaded();
    }
}
