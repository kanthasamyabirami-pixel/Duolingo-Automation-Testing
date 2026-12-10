package com.abirami.duolingo.tests;

import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import com.abirami.duolingo.base.BaseTest;
import com.abirami.duolingo.pages.SignUpPage;

/** Module 1 - Sign Up. Only invalid data is tested, so no real accounts are created. */
public class SignUpTests extends BaseTest {

    @DataProvider(name = "invalidEmails")
    public Object[][] invalidEmails() {
        return new Object[][] {{"abc@"}, {"no-at-sign.com"}};
    }

    @DataProvider(name = "weakPasswords")
    public Object[][] weakPasswords() {
        return new Object[][] {{"123"}, {"abc"}};
    }

    @Test(enabled = false, groups = {"signup"},
            description = "TC_DU_001 Verify sign-up with valid email and password (DISABLED: creates a real account)")
    public void tcDu001_validSignUp() {
        // Enable only with a disposable email you own. Left as a template on purpose.
    }

    @Test(groups = {"nologin", "signup"}, dataProvider = "invalidEmails",
            description = "TC_DU_002 Verify sign-up with invalid email")
    public void tcDu002_invalidEmail(String email) {
        SignUpPage signUp = new SignUpPage(driver).openSignUpForm();
        signUp.enterEmail(email).enterPassword("Valid@12345").clickCreateAccount();
        Assert.assertTrue(signUp.isAccountCreationBlocked(),
                "Expected: clear error and no account for email '" + email + "'. Actual: sign-up was not blocked.");
    }

    @Test(groups = {"nologin", "signup"},
            description = "TC_DU_003 Verify sign-up with empty fields")
    public void tcDu003_emptyFields() {
        SignUpPage signUp = new SignUpPage(driver).openSignUpForm();
        signUp.clickCreateAccount();
        Assert.assertTrue(signUp.isAccountCreationBlocked(),
                "Expected: required-field messages shown. Actual: sign-up was not blocked.");
    }

    @Test(groups = {"nologin", "signup"}, dataProvider = "weakPasswords",
            description = "TC_DU_004 Verify short / weak password handling")
    public void tcDu004_weakPassword(String password) {
        SignUpPage signUp = new SignUpPage(driver).openSignUpForm();
        signUp.enterEmail("automation.test@example.com").enterPassword(password).clickCreateAccount();
        Assert.assertTrue(signUp.isAccountCreationBlocked(),
                "Expected: weak password '" + password + "' rejected. Actual: sign-up was not blocked.");
    }
}
