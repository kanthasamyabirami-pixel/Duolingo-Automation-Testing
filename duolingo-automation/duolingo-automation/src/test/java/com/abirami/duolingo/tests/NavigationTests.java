package com.abirami.duolingo.tests;

import java.util.Set;

import org.openqa.selenium.WindowType;
import org.testng.Assert;
import org.testng.annotations.Test;

import com.abirami.duolingo.base.BaseTest;
import com.abirami.duolingo.pages.LessonPage;

/** Module 8 - Navigation. */
public class NavigationTests extends BaseTest {

    @Test(groups = {"login", "navigation"},
            description = "TC_DU_030 Verify back navigation during practice")
    public void tcDu030_backNavigation() {
        LessonPage lesson = loginAsTestUser().startFirstLesson();
        Assert.assertTrue(lesson.isLessonScreenShown(), "Lesson did not open.");
        driver.navigate().back();
        String bodyText = driver.findElement(org.openqa.selenium.By.tagName("body")).getText();
        Assert.assertFalse(bodyText.trim().isEmpty(), "Expected: a normal page after Back. Actual: blank page.");
    }

    @Test(groups = {"login", "navigation"},
            description = "TC_DU_029 Verify switching away and back keeps the lesson (browser tab = home button)")
    public void tcDu029_switchTabAndReturn() {
        LessonPage lesson = loginAsTestUser().startFirstLesson();
        String lessonTab = driver.getWindowHandle();
        driver.switchTo().newWindow(WindowType.TAB);
        driver.get("https://www.example.com");
        driver.close();
        Set<String> handles = driver.getWindowHandles();
        Assert.assertTrue(handles.contains(lessonTab), "Original tab was lost.");
        driver.switchTo().window(lessonTab);
        Assert.assertTrue(lesson.isLessonScreenShown(), "Expected: lesson still open. Actual: lesson lost.");
    }
}
