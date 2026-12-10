package com.abirami.duolingo.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import com.abirami.duolingo.base.BasePage;

/** The lesson / practice screen: exercises, Check button, feedback and quit. */
public class LessonPage extends BasePage {

    // VERIFY these with DevTools (F12) before running.
    private static final By CHALLENGE = By.cssSelector("[data-test*='challenge']");
    private static final By PROGRESS_BAR = By.cssSelector("[role='progressbar'], [data-test*='progress']");
    private static final By TEXT_ANSWER = By.cssSelector("[data-test='challenge-text-input'], textarea[data-test*='challenge'], input[data-test*='challenge'][type='text']");
    private static final By CHECK_BUTTON = By.cssSelector("[data-test='player-next']");
    private static final By INCORRECT_FEEDBACK = By.cssSelector("[data-test*='blame-incorrect'], [data-test*='incorrect']");
    private static final By FEEDBACK_PANEL = By.cssSelector("[data-test*='blame']");
    private static final By QUIT_BUTTON = By.cssSelector("[data-test='quit-button'], button[aria-label*='Close' i], button[aria-label*='Quit' i]");

    public LessonPage(WebDriver driver) {
        super(driver);
    }

    public LessonPage waitUntilLessonOpen() {
        wait.until(d -> d.getCurrentUrl().contains("/lesson") || !d.findElements(CHALLENGE).isEmpty());
        return this;
    }

    public boolean isLessonScreenShown() {
        return getCurrentUrl().contains("/lesson") || isVisible(CHALLENGE, 8);
    }

    public boolean isProgressBarShown() {
        return isVisible(PROGRESS_BAR, 8);
    }

    /** Returns text such as "challenge challenge-translate" so the report shows the exercise type. */
    public String getExerciseType() {
        WebElement element = waitVisible(CHALLENGE);
        String value = element.getAttribute("data-test");
        return value == null ? "" : value;
    }

    public boolean hasTextAnswerBox() {
        return isVisible(TEXT_ANSWER, 4);
    }

    public LessonPage typeAnswer(String answer) {
        type(TEXT_ANSWER, answer);
        return this;
    }

    public LessonPage clickCheck() {
        click(CHECK_BUTTON);
        return this;
    }

    public boolean isIncorrectFeedbackShown() {
        return isVisible(INCORRECT_FEEDBACK, 8);
    }

    public String getFeedbackText() {
        return getText(FEEDBACK_PANEL);
    }

    /** Presses the X button and confirms "End session" if the pop-up appears. */
    public void quitLesson() {
        click(QUIT_BUTTON);
        if (isVisible(byText("end session"), 3)) {
            click(byText("end session"));
        } else if (isVisible(byText("quit"), 2)) {
            click(byText("quit"));
        }
    }
}
