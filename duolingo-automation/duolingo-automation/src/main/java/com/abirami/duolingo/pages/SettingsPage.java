package com.abirami.duolingo.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import com.abirami.duolingo.base.BasePage;

/** Settings: daily goal, sound effects, dark mode and notification switches. */
public class SettingsPage extends BasePage {

    private static final By SAVE_BUTTON = byText("save changes");

    public SettingsPage(WebDriver driver) {
        super(driver);
    }

    /** Opens a settings page. Examples: "/settings/account", "/settings/notifications". */
    public SettingsPage openSettings(String path) {
        open(path);
        return this;
    }

    // ---------- switches (sound, dark mode, reminders) ----------

    public boolean isSwitchAvailable(String label) {
        return isVisible(switchNextToLabel(label), 4) || !driver.findElements(switchNextToLabel(label)).isEmpty();
    }

    public boolean isSwitchOn(String label) {
        WebElement element = waitPresent(switchNextToLabel(label));
        String aria = element.getAttribute("aria-checked");
        return aria != null ? "true".equalsIgnoreCase(aria) : element.isSelected();
    }

    /** Custom switches are often hidden inputs, so the click is done with JavaScript. */
    public SettingsPage toggleSwitch(String label) {
        jsClick(switchNextToLabel(label));
        return this;
    }

    public SettingsPage saveIfButtonExists() {
        if (isVisible(SAVE_BUTTON, 2)) {
            click(SAVE_BUTTON);
        }
        return this;
    }

    // ---------- daily goal ----------

    private static By goalControl() {
        return By.xpath("(//*[contains(normalize-space(.),'Daily goal')][not(.//*[contains(normalize-space(.),'Daily goal')])]"
                + "/following::*[self::select or @role='combobox' or self::button][1])[1]");
    }

    public SettingsPage selectDailyGoal(String optionText) {
        click(goalControl());
        click(byText(optionText.toLowerCase()));
        return this;
    }

    public String getDailyGoalText() {
        return getText(goalControl());
    }

    // ---------- look of the page ----------

    /** Adds up the red, green and blue values of the page background. Small number = dark page. */
    public int getBackgroundBrightness() {
        String rgb = (String) ((JavascriptExecutor) driver)
                .executeScript("return getComputedStyle(document.body).backgroundColor;");
        String[] parts = rgb.replaceAll("[^0-9,]", "").split(",");
        int total = 0;
        for (int i = 0; i < 3 && i < parts.length; i++) {
            total += Integer.parseInt(parts[i].trim());
        }
        return total;
    }
}
