package com.abirami.duolingo.base;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.abirami.duolingo.config.ConfigReader;

/**
 * Parent of every page class. All "click", "type" and "wait" code lives here once,
 * so the page classes stay short and tests never repeat waits.
 * Only EXPLICIT waits are used (no Thread.sleep, no implicit wait).
 */
public abstract class BasePage {

    private static final String UPPER = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String LOWER = "abcdefghijklmnopqrstuvwxyz";

    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(ConfigReader.getInt("explicit.wait.seconds", 20)));
    }

    // ---------- locator helpers ----------

    /** Finds a button or link by its visible text, ignoring capital letters. */
    protected static By byText(String text) {
        return By.xpath("//*[self::button or self::a or @role='button'][contains(translate(normalize-space(.),'"
                + UPPER + "','" + LOWER + "'),'" + text.toLowerCase() + "')]");
    }

    /** Finds a switch / checkbox that sits next to a label text. */
    protected static By switchNextToLabel(String label) {
        String has = "contains(translate(normalize-space(.),'" + UPPER + "','" + LOWER + "'),'" + label.toLowerCase() + "')";
        return By.xpath("(//*[" + has + "][not(.//*[" + has + "])]/ancestor-or-self::*"
                + "[.//input[@type='checkbox'] or .//*[@role='switch']][1]"
                + "//*[self::input[@type='checkbox'] or @role='switch'])[1]");
    }

    // ---------- actions ----------

    protected WebElement waitVisible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected WebElement waitPresent(By locator) {
        return wait.until(ExpectedConditions.presenceOfElementLocated(locator));
    }

    protected void click(By locator) {
        wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
    }

    protected void jsClick(By locator) {
        WebElement element = waitPresent(locator);
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
    }

    protected void type(By locator, String text) {
        WebElement element = waitVisible(locator);
        element.clear();
        element.sendKeys(text);
    }

    protected String getText(By locator) {
        return waitVisible(locator).getText().trim();
    }

    /** True if the element becomes visible within the given seconds. Never throws. */
    protected boolean isVisible(By locator, int seconds) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(seconds))
                    .until(ExpectedConditions.visibilityOfElementLocated(locator));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    protected boolean isVisible(By locator) {
        return isVisible(locator, 5);
    }

    protected boolean isEnabled(By locator) {
        return waitVisible(locator).isEnabled();
    }

    /** Turns "Streak 12" into 12. Returns -1 when there is no number. */
    protected static int extractNumber(String text) {
        String digits = text == null ? "" : text.replaceAll("[^0-9]", "");
        return digits.isEmpty() ? -1 : Integer.parseInt(digits);
    }

    // ---------- page information ----------

    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    public String getPageTitle() {
        return driver.getTitle();
    }

    public void open(String path) {
        driver.get(ConfigReader.get("base.url") + path);
    }
}
