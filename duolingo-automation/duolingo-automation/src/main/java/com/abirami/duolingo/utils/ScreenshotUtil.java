package com.abirami.duolingo.utils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

/** Takes screenshots. Used automatically by the TestListener when a test fails. */
public final class ScreenshotUtil {

    private ScreenshotUtil() {
    }

    /** Saves a PNG in reports/screenshots and returns the file path. */
    public static String saveScreenshot(WebDriver driver, String testName) throws IOException {
        byte[] bytes = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
        Path folder = Paths.get(System.getProperty("user.dir"), "reports", "screenshots");
        Files.createDirectories(folder);
        String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String safeName = testName.replaceAll("[^a-zA-Z0-9_-]", "_");
        Path file = folder.resolve(safeName + "_" + time + ".png");
        Files.write(file, bytes);
        return file.toString();
    }

    /** Returns the screenshot as text so it can be embedded inside the HTML report. */
    public static String toBase64(WebDriver driver) {
        return ((TakesScreenshot) driver).getScreenshotAs(OutputType.BASE64);
    }
}
