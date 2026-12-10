package com.abirami.duolingo.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import com.abirami.duolingo.base.BasePage;

/** Sign Up module. The tests only check that BAD data is blocked - they never create accounts. */
public class SignUpPage extends BasePage {

    // VERIFY these with DevTools (F12) before running.
    private static final By GET_STARTED = By.cssSelector("[data-test='get-started-button']");
    private static final By EMAIL = By.cssSelector("input[data-test='email-input'], input[type='email'], input[name='email']");
    private static final By PASSWORD = By.cssSelector("input[data-test='password-input'], input[type='password']");
    private static final By CREATE_BUTTON = By.cssSelector("button[data-test='register-button'], button[type='submit']");
    private static final By VALIDATION_MESSAGE = By.cssSelector("[data-test='invalid-form-field'], [role='alert']");

    /** Buttons clicked, in this order of preference, while moving through the onboarding screens. */
    private static final String[] NEXT_BUTTONS = {"continue", "skip", "no thanks", "not now", "maybe later"};

    public SignUpPage(WebDriver driver) {
        super(driver);
    }

    /**
     * Starts sign-up and moves through the onboarding screens until the email field appears.
     * The loop is limited to 12 steps so a changed page can never make the test run forever.
     */
    public SignUpPage openSignUpForm() {
        open("/");
        if (isVisible(GET_STARTED, 5)) {
            click(GET_STARTED);
        } else {
            click(byText("get started"));
        }
        for (int step = 0; step < 12 && !isVisible(EMAIL, 2); step++) {
            for (String label : NEXT_BUTTONS) {
                if (isVisible(byText(label), 1)) {
                    click(byText(label));
                    break;
                }
            }
        }
        waitVisible(EMAIL);
        return this;
    }

    public SignUpPage enterEmail(String email) {
        type(EMAIL, email);
        return this;
    }

    public SignUpPage enterPassword(String password) {
        type(PASSWORD, password);
        return this;
    }

    public SignUpPage clickCreateAccount() {
        if (isEnabled(CREATE_BUTTON)) {
            click(CREATE_BUTTON);
        }
        return this;
    }

    /** Sign-up is "blocked" when the button is disabled or an error is shown, and we are still on the form. */
    public boolean isAccountCreationBlocked() {
        boolean buttonDisabled = !isEnabled(CREATE_BUTTON);
        boolean messageShown = isVisible(VALIDATION_MESSAGE, 3);
        boolean stillOnForm = isVisible(EMAIL, 3) && !getCurrentUrl().contains("/learn");
        return (buttonDisabled || messageShown) && stillOnForm;
    }
}
