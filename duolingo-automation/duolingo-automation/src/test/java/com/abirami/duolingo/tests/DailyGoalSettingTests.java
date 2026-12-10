package com.abirami.duolingo.tests;

import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.Test;

import com.abirami.duolingo.base.BaseTest;
import com.abirami.duolingo.config.ConfigReader;
import com.abirami.duolingo.pages.LearnPage;
import com.abirami.duolingo.pages.SettingsPage;

/** Module 6 - Daily Goal Setting (and the other Settings preferences). */
public class DailyGoalSettingTests extends BaseTest {

    @Test(groups = {"login", "goal"},
            description = "TC_DU_019 Verify daily goal progress is shown (partial)")
    public void tcDu019_goalProgressShown() {
        LearnPage learn = loginAsTestUser();
        Assert.assertTrue(learn.isDailyGoalDisplayed(), "Expected: daily goal / quest progress. Actual: not found.");
    }

    @Test(groups = {"login", "goal"},
            description = "TC_DU_020 Verify changing daily goal persists")
    public void tcDu020_dailyGoalPersists() {
        loginAsTestUser();
        String wanted = ConfigReader.get("daily.goal.option", "Regular");
        SettingsPage settings = new SettingsPage(driver).openSettings("/settings/account");
        settings.selectDailyGoal(wanted).saveIfButtonExists();
        driver.navigate().refresh();
        Assert.assertTrue(settings.getDailyGoalText().toLowerCase().contains(wanted.toLowerCase()),
                "Expected goal '" + wanted + "' after refresh. Actual: " + settings.getDailyGoalText());
    }

    @Test(groups = {"login", "goal"},
            description = "TC_DU_021 Verify sound effects toggle")
    public void tcDu021_soundEffectsToggle() {
        loginAsTestUser();
        SettingsPage settings = new SettingsPage(driver).openSettings("/settings/account");
        boolean before = settings.isSwitchOn("sound effects");
        settings.toggleSwitch("sound effects").saveIfButtonExists();
        driver.navigate().refresh();
        boolean after = settings.isSwitchOn("sound effects");
        Assert.assertTrue(after != before, "Expected: sound effects switch changed and kept. Actual: unchanged.");
        settings.toggleSwitch("sound effects").saveIfButtonExists(); // put it back
    }

    @Test(groups = {"login", "goal"},
            description = "TC_DU_022 Verify dark mode / theme display")
    public void tcDu022_darkMode() {
        loginAsTestUser();
        SettingsPage settings = new SettingsPage(driver).openSettings("/settings/account");
        if (!settings.isSwitchAvailable("dark mode")) {
            throw new SkipException("No 'Dark mode' switch on this account's settings page.");
        }
        int lightBrightness = settings.getBackgroundBrightness();
        settings.toggleSwitch("dark mode").saveIfButtonExists();
        driver.navigate().refresh();
        Assert.assertTrue(settings.getBackgroundBrightness() != lightBrightness,
                "Expected: page colours change after the theme switch. Actual: same colours.");
        settings.toggleSwitch("dark mode").saveIfButtonExists(); // put it back
    }
}
