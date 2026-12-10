package com.abirami.duolingo.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import com.abirami.duolingo.base.BasePage;

/** Login module. Locators use data-test first, then fall back to type/name/text. */
public class LoginPage extends BasePage {

    // VERIFY these with DevTools (F12) before running - see the guide, Section 6.
    private static final By HAVE_ACCOUNT = By.cssSelector("[data-test='have-account'], [data-test='sign-in-button']");
    private static final By EMAIL = By.cssSelector("input[data-test='email-input'], input[type='email'], input[name='email']");
    private static final By PASSWORD = By.cssSelector("input[data-test='password-input'], input[type='password']");
    private static final By LOGIN_BUTTON = By.cssSelector("button[data-test='register-button'], button[type='submit']");
    private static final By ERROR_MESSAGE = By.cssSelector("[data-test='invalid-form-field'], [role='alert']");
    private static final By FORGOT_LINK = byText("forgot");
    private static final By RESET_TEXT = By.xpath("//*[contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'reset')]");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    /** Opens the home page and the login form. */
    public LoginPage openLoginForm() {
        open("/");
        if (!isVisible(EMAIL, 2)) {
            click(HAVE_ACCOUNT);
        }
        waitVisible(EMAIL);
        return this;
    }

    public LoginPage enterEmail(String email) {
        type(EMAIL, email);
        return this;
    }

    public LoginPage enterPassword(String password) {
        type(PASSWORD, password);
        return this;
    }

    public LoginPage clickLogin() {
        click(LOGIN_BUTTON);
        return this;
    }

    public void login(String email, String password) {
        enterEmail(email);
        enterPassword(password);
        clickLogin();
    }

    public boolean isLoginButtonEnabled() {
        return isEnabled(LOGIN_BUTTON);
    }

    public boolean isErrorDisplayed() {
        return isVisible(ERROR_MESSAGE, 8);
    }

    public boolean isOnLearnPage() {
        return getCurrentUrl().contains("/learn");
    }

    public LoginPage clickForgotPassword() {
        click(FORGOT_LINK);
        return this;
    }

    public boolean isResetFormDisplayed() {
        return isVisible(RESET_TEXT, 8) && isVisible(EMAIL, 8);
    }
}
