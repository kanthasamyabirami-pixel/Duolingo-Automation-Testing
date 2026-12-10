package com.abirami.duolingo.tests;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.Dimension;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;

import com.abirami.duolingo.base.BaseTest;
import com.abirami.duolingo.pages.LearnPage;
import com.abirami.duolingo.pages.LessonPage;
import com.abirami.duolingo.utils.NetworkUtil;

/** Module 9 - Exit Application / Usability (logout, offline behaviour, screen size and zoom). */
public class ExitUsabilityTests extends BaseTest {

    /** Always switch the internet back on, even if a test fails halfway. */
    @AfterMethod(alwaysRun = true)
    public void restoreNetwork() {
        try {
            if (driver != null && NetworkUtil.isSupported(driver)) {
                NetworkUtil.setOffline(driver, false);
            }
        } catch (WebDriverException ignored) {
            // browser already closed
        }
    }

    @Test(groups = {"login", "exit"},
            description = "TC_DU_007 Verify logout ends the session (exit part)")
    public void tcDu007b_logoutEndsSession() {
        LearnPage learn = loginAsTestUser();
        learn.logout();
        driver.get(com.abirami.duolingo.config.ConfigReader.get("base.url") + "/learn");
        Assert.assertFalse(driver.getCurrentUrl().contains("/learn"),
                "Expected: /learn is blocked after logout. Actual: still reachable.");
    }

    @Test(groups = {"login", "usability"},
            description = "TC_DU_025 Verify behaviour when internet is lost during a lesson (Chrome/Edge only)")
    public void tcDu025_internetLostDuringLesson() throws InterruptedException {
        if (!NetworkUtil.isSupported(driver)) {
            throw new SkipException("Offline simulation needs Chrome or Edge (set browser=chrome).");
        }
        LessonPage lesson = loginAsTestUser().startFirstLesson();
        NetworkUtil.setOffline(driver, true);
        Thread.sleep(2000); // a short, deliberate pause: we WANT the page to sit offline for 2 seconds
        Assert.assertTrue(driver.findElement(By.tagName("body")).isDisplayed(), "Page crashed when internet was lost.");
        NetworkUtil.setOffline(driver, false);
        Assert.assertTrue(lesson.isLessonScreenShown(), "Expected: lesson usable after internet returns.");
    }

    @Test(groups = {"nologin", "usability"},
            description = "TC_DU_026 Verify the app opens with no internet and recovers (Chrome/Edge only)")
    public void tcDu026_openWithoutInternet() {
        if (!NetworkUtil.isSupported(driver)) {
            throw new SkipException("Offline simulation needs Chrome or Edge (set browser=chrome).");
        }
        NetworkUtil.setOffline(driver, true);
        boolean failedCleanly = false;
        try {
            driver.get(com.abirami.duolingo.config.ConfigReader.get("base.url"));
        } catch (WebDriverException e) {
            failedCleanly = e.getMessage().contains("ERR_INTERNET_DISCONNECTED");
        }
        Assert.assertTrue(failedCleanly, "Expected: browser offline page (no crash). Actual: something else happened.");
        NetworkUtil.setOffline(driver, false);
        driver.get(com.abirami.duolingo.config.ConfigReader.get("base.url"));
        Assert.assertTrue(driver.getTitle().toLowerCase().contains("duolingo"), "Site did not recover after internet returned.");
    }

    @Test(groups = {"nologin", "usability"},
            description = "TC_DU_027 Verify small / rotated screen and large text (partial: window size and zoom)")
    public void tcDu027_screenSizeAndZoom() {
        int[][] sizes = {{375, 812}, {812, 375}, {1280, 800}};   // portrait phone, landscape phone, laptop
        for (int[] size : sizes) {
            driver.manage().window().setSize(new Dimension(size[0], size[1]));
            driver.navigate().refresh();
            Assert.assertFalse(hasHorizontalOverflow(),
                    "Content is cut off or scrolls sideways at " + size[0] + "x" + size[1]);
        }
        ((JavascriptExecutor) driver).executeScript("document.body.style.zoom='200%'");
        Assert.assertFalse(hasHorizontalOverflow(), "Content overflows when text is enlarged (200% zoom).");
    }

    private boolean hasHorizontalOverflow() {
        Object result = ((JavascriptExecutor) driver).executeScript(
                "return document.documentElement.scrollWidth > window.innerWidth + 2;");
        return Boolean.TRUE.equals(result);
    }
}
