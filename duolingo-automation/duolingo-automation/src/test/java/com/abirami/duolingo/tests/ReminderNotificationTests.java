package com.abirami.duolingo.tests;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.abirami.duolingo.base.BaseTest;
import com.abirami.duolingo.pages.SettingsPage;

/**
 * Module 7 - Reminder / Notification.
 * Selenium can test the SETTINGS only. Whether a reminder really arrives on time stays manual.
 */
public class ReminderNotificationTests extends BaseTest {

    private static final String REMINDER_LABEL = "practice reminder";

    @Test(groups = {"login", "reminder"},
            description = "TC_DU_023 Verify practice reminder setting is available (partial: delivery is manual)")
    public void tcDu023_reminderSettingAvailable() {
        loginAsTestUser();
        SettingsPage settings = new SettingsPage(driver).openSettings("/settings/notifications");
        Assert.assertTrue(settings.isSwitchAvailable(REMINDER_LABEL),
                "Expected: a practice reminder switch. Actual: not found on the notifications page.");
    }

    @Test(groups = {"login", "reminder"},
            description = "TC_DU_024 Verify reminders stop when switched off")
    public void tcDu024_remindersOff() {
        loginAsTestUser();
        SettingsPage settings = new SettingsPage(driver).openSettings("/settings/notifications");
        if (!settings.isSwitchOn(REMINDER_LABEL)) {
            settings.toggleSwitch(REMINDER_LABEL).saveIfButtonExists();   // make sure it starts ON
        }
        settings.toggleSwitch(REMINDER_LABEL).saveIfButtonExists();       // switch OFF
        driver.navigate().refresh();
        Assert.assertFalse(settings.isSwitchOn(REMINDER_LABEL),
                "Expected: reminder stays OFF after refresh. Actual: it is ON again.");
    }
}
