package com.abirami.duolingo.tests;

import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.Test;

import com.abirami.duolingo.base.BaseTest;
import com.abirami.duolingo.pages.LessonPage;

/**
 * Module 5 - Spelling and Answer Validation.
 * A wrong answer on purpose costs a heart, so use a test account.
 */
public class SpellingAnswerValidationTests extends BaseTest {

    private LessonPage openTypingExercise() {
        LessonPage lesson = loginAsTestUser().startFirstLesson();
        if (!lesson.hasTextAnswerBox()) {
            throw new SkipException("First exercise is not a typing exercise. Run the test again.");
        }
        return lesson;
    }

    @Test(groups = {"login", "validation"},
            description = "TC_DU_009 Verify wrong answer feedback")
    public void tcDu009_wrongAnswerFeedback() {
        LessonPage lesson = openTypingExercise();
        lesson.typeAnswer("zzzzzz").clickCheck();
        Assert.assertTrue(lesson.isIncorrectFeedbackShown(),
                "Expected: 'incorrect' feedback. Actual: no feedback shown.");
    }

    @Test(groups = {"login", "validation"},
            description = "TC_DU_032 Verify spelling validation shows the correct answer")
    public void tcDu032_spellingValidation() {
        LessonPage lesson = openTypingExercise();
        lesson.typeAnswer("qwertyu").clickCheck();
        Assert.assertTrue(lesson.isIncorrectFeedbackShown(), "Expected: feedback shown. Actual: none.");
        Assert.assertFalse(lesson.getFeedbackText().isEmpty(),
                "Expected: correct solution shown in the feedback. Actual: feedback was empty.");
    }
}
