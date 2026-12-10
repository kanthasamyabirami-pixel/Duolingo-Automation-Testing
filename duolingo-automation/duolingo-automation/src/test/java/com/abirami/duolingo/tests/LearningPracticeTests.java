package com.abirami.duolingo.tests;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.abirami.duolingo.base.BaseTest;
import com.abirami.duolingo.pages.LearnPage;
import com.abirami.duolingo.pages.LessonPage;

/** Module 4 - Learning / Practice. Finishing a whole lesson stays a manual test. */
public class LearningPracticeTests extends BaseTest {

    @Test(groups = {"login", "learning"},
            description = "TC_DU_008 Verify a lesson starts (partial: full completion is manual)")
    public void tcDu008_lessonStarts() {
        LessonPage lesson = loginAsTestUser().startFirstLesson();
        Assert.assertTrue(lesson.isLessonScreenShown(), "Expected: lesson screen. Actual: not shown.");
        Assert.assertTrue(lesson.isProgressBarShown(), "Expected: progress bar visible. Actual: not found.");
    }

    @Test(groups = {"login", "learning"},
            description = "TC_DU_011 Verify exercise type is shown (partial: first exercise only)")
    public void tcDu011_exerciseTypeShown() {
        LessonPage lesson = loginAsTestUser().startFirstLesson();
        String type = lesson.getExerciseType();
        System.out.println("First exercise type: " + type);
        Assert.assertFalse(type.isEmpty(), "Expected: an exercise on screen. Actual: no exercise found.");
    }

    @Test(groups = {"login", "learning"},
            description = "TC_DU_012 Verify progress when leaving a lesson midway")
    public void tcDu012_quitLessonMidway() {
        LessonPage lesson = loginAsTestUser().startFirstLesson();
        lesson.quitLesson();
        Assert.assertTrue(new LearnPage(driver).waitUntilLoaded().isLoaded(),
                "Expected: back on the learn page after quitting. Actual: not on the learn page.");
    }
}
