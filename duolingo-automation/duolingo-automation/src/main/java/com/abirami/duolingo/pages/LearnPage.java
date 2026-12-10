package com.abirami.duolingo.pages;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import com.abirami.duolingo.base.BasePage;

/** The home screen after login (the learning path). Also used for streak, progress and courses. */
public class LearnPage extends BasePage {

    // VERIFY these with DevTools (F12) before running.
    private static final By STREAK = By.cssSelector("[data-test='streak-wrapper'], [data-test*='streak']");
    private static final By GEMS = By.cssSelector("[data-test*='gem']");
    private static final By DAILY_GOAL = By.cssSelector("[data-test*='daily-quest'], [data-test*='daily-goal'], [data-test*='xp-goal']");
    private static final By LESSON_NODE = By.cssSelector(
            "[data-test*='skill-path-level'], [data-test='skill-path'] a, [data-test='skill-path'] button, a[href*='/lesson']");
    private static final By START_BUTTON = By.cssSelector("[data-test='start-button'], a[href*='/lesson']");
    private static final By COURSE_MENU = By.cssSelector("[data-test='language-dropdown'], [data-test='courses-menu']");
    private static final By COURSE_OPTIONS = By.cssSelector("[data-test='language-dropdown'] li, [data-test='courses-menu'] li, [role='menu'] [role='menuitem']");

    public LearnPage(WebDriver driver) {
        super(driver);
    }

    public LearnPage waitUntilLoaded() {
        wait.until(d -> d.getCurrentUrl().contains("/learn"));
        return this;
    }

    public LearnPage openPage() {
        open("/learn");
        return waitUntilLoaded();
    }

    public boolean isLoaded() {
        return getCurrentUrl().contains("/learn");
    }

    // ---------- streak, gems, goal ----------

    public int getStreak() {
        return extractNumber(getText(STREAK));
    }

    public int getGems() {
        return extractNumber(getText(GEMS));
    }

    public boolean isDailyGoalDisplayed() {
        return isVisible(DAILY_GOAL, 8);
    }

    // ---------- lessons ----------

    /** Clicks the first lesson on the path and presses START. */
    public LessonPage startFirstLesson() {
        click(LESSON_NODE);
        click(START_BUTTON);
        return new LessonPage(driver).waitUntilLessonOpen();
    }

    // ---------- courses (languages) ----------

    public LearnPage openCourseMenu() {
        click(COURSE_MENU);
        return this;
    }

    public List<WebElement> getCourseOptions() {
        waitVisible(COURSE_OPTIONS);
        return driver.findElements(COURSE_OPTIONS);
    }

    // ---------- logout ----------

    /** Logs out from the Settings page (the Sign out button is at the bottom of Account). */
    public void logout() {
        open("/settings/account");
        click(byText("sign out"));
        wait.until(d -> !d.getCurrentUrl().contains("/settings"));
    }
}
