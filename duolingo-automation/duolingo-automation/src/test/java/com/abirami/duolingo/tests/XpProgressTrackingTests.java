package com.abirami.duolingo.tests;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.abirami.duolingo.base.BaseTest;
import com.abirami.duolingo.pages.LearnPage;

/** Module 10 - XP and Progress Tracking. */
public class XpProgressTrackingTests extends BaseTest {

    @Test(groups = {"login", "progress"},
            description = "TC_DU_017 Verify streak is shown on the learn page")
    public void tcDu017_streakShown() {
        LearnPage learn = loginAsTestUser();
        Assert.assertTrue(learn.getStreak() >= 0,
                "Expected: a streak number (0 or more). Actual: no number found - check the STREAK locator.");
    }

    @Test(groups = {"login", "progress"},
            description = "TC_DU_018 Verify progress numbers match across screens (partial: streak and gems)")
    public void tcDu018_progressConsistent() {
        LearnPage learn = loginAsTestUser();
        int streakBefore = learn.getStreak();
        int gemsBefore = learn.getGems();
        driver.get(com.abirami.duolingo.config.ConfigReader.get("base.url") + "/settings/account");
        learn.openPage();
        Assert.assertEquals(learn.getStreak(), streakBefore, "Streak changed after visiting another screen.");
        Assert.assertEquals(learn.getGems(), gemsBefore, "Gems changed after visiting another screen.");
    }
}
