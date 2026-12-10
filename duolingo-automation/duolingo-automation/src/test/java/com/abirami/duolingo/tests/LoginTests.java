package com.abirami.duolingo.tests;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.abirami.duolingo.base.BaseTest;
import com.abirami.duolingo.pages.LearnPage;
import com.abirami.duolingo.pages.LoginPage;

/** Module 2 - Login. */
public class LoginTests extends BaseTest {

    @Test(groups = {"nologin", "login"},
            description = "TC_DU_005 Verify login with wrong password")
    public void tcDu005_wrongPassword() {
        LoginPage login = new LoginPage(driver).openLoginForm();
        login.login("automation.test.user@example.com", "WrongPass@123");
        Assert.assertTrue(login.isErrorDisplayed(), "Expected: an error message. Actual: no error shown.");
        Assert.assertFalse(login.isOnLearnPage(), "Expected: user stays logged out. Actual: reached the learn page.");
    }

    @Test(groups = {"nologin", "login"},
            description = "TC_DU_031 Verify mandatory field validation on the sign-in page")
    public void tcDu031_mandatoryFields() {
        LoginPage login = new LoginPage(driver).openLoginForm();
        if (login.isLoginButtonEnabled()) {
            login.clickLogin();
            Assert.assertTrue(login.isErrorDisplayed(), "Expected: required-field message. Actual: none shown.");
        }
        Assert.assertFalse(login.isOnLearnPage(), "Expected: blank login is rejected. Actual: reached the learn page.");
    }

    @Test(groups = {"nologin", "login"},
            description = "TC_DU_006 Verify Forgot Password flow (opens the form only - no email is sent)")
    public void tcDu006_forgotPasswordForm() {
        LoginPage login = new LoginPage(driver).openLoginForm();
        login.clickForgotPassword();
        Assert.assertTrue(login.isResetFormDisplayed(), "Expected: password reset form. Actual: form not shown.");
    }

    @Test(groups = {"login"},
            description = "TC_DU_007 Verify progress is kept after logout and login")
    public void tcDu007_progressKeptAfterRelogin() {
        LearnPage learn = loginAsTestUser();
        int streakBefore = learn.getStreak();
        int gemsBefore = learn.getGems();
        learn.logout();
        loginAsTestUser();
        LearnPage learnAgain = new LearnPage(driver);
        Assert.assertEquals(learnAgain.getStreak(), streakBefore, "Streak changed after logout and login.");
        Assert.assertEquals(learnAgain.getGems(), gemsBefore, "Gems changed after logout and login.");
    }
}
