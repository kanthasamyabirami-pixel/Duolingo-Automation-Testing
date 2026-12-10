package com.abirami.duolingo.tests;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.abirami.duolingo.base.BaseTest;
import com.abirami.duolingo.pages.LearnPage;

/** Module 3 - Language Selection. */
public class LanguageSelectionTests extends BaseTest {

    @Test(groups = {"login", "language"},
            description = "TC_DU_028 Verify multiple language selection")
    public void tcDu028_switchCourse() {
        LearnPage learn = loginAsTestUser();
        learn.openCourseMenu();
        int options = learn.getCourseOptions().size();
        Assert.assertTrue(options > 0, "Expected: course list shown. Actual: no courses in the menu.");
        if (options > 1) {
            learn.getCourseOptions().get(1).click();
            Assert.assertTrue(new LearnPage(driver).waitUntilLoaded().isLoaded(),
                    "Expected: learn page for the second course. Actual: page did not load.");
        }
    }
}
