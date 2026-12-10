package com.abirami.duolingo.listeners;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.openqa.selenium.WebDriver;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import com.abirami.duolingo.base.DriverManager;
import com.abirami.duolingo.utils.ExtentManager;
import com.abirami.duolingo.utils.ScreenshotUtil;
import com.aventstack.extentreports.ExtentTest;

/**
 * TestNG calls this class automatically at every test event (start, pass, fail, skip).
 * It (1) writes the HTML report, (2) takes a screenshot when a test fails and
 * (3) writes reports/automation-results.csv so results can be copied into the Excel files.
 */
public class TestListener implements ITestListener {

    private static final Pattern TC_ID = Pattern.compile("TC_DU_\\d{3}");
    private static final List<String[]> ROWS = Collections.synchronizedList(new ArrayList<>());

    @Override
    public void onStart(ITestContext context) {
        ExtentManager.getInstance();
    }

    @Override
    public void onTestStart(ITestResult result) {
        String name = testName(result);
        ExtentTest test = ExtentManager.getInstance().createTest(name);
        for (String group : result.getMethod().getGroups()) {
            test.assignCategory(group);
        }
        ExtentManager.setTest(test);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        ExtentManager.getTest().pass("Actual result matched the expected result.");
        addRow(result, "PASS", "", "");
    }

    @Override
    public void onTestFailure(ITestResult result) {
        String screenshotPath = "";
        ExtentTest test = ExtentManager.getTest();
        test.fail(result.getThrowable());
        WebDriver driver = DriverManager.getDriver();
        if (driver != null) {
            try {
                screenshotPath = ScreenshotUtil.saveScreenshot(driver, result.getMethod().getMethodName());
                test.addScreenCaptureFromBase64String(ScreenshotUtil.toBase64(driver), "Screenshot at failure");
            } catch (IOException | RuntimeException e) {
                test.warning("Screenshot could not be taken: " + e.getMessage());
            }
        }
        addRow(result, "FAIL", shortMessage(result.getThrowable()), screenshotPath);
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        ExtentManager.getTest().skip(result.getThrowable() == null ? "Skipped" : result.getThrowable().getMessage());
        addRow(result, "SKIP", shortMessage(result.getThrowable()), "");
    }

    @Override
    public void onFinish(ITestContext context) {
        ExtentManager.flush();
        writeCsv();
    }

    // ---------- helpers ----------

    private String testName(ITestResult result) {
        String description = result.getMethod().getDescription();
        String name = (description == null || description.isEmpty()) ? result.getMethod().getMethodName() : description;
        Object[] params = result.getParameters();
        return params.length == 0 ? name : name + " " + Arrays.toString(params);
    }

    private void addRow(ITestResult result, String status, String message, String screenshot) {
        Matcher matcher = TC_ID.matcher(testName(result));
        String tcId = matcher.find() ? matcher.group() : "";
        long duration = result.getEndMillis() - result.getStartMillis();
        ROWS.add(new String[] {tcId, result.getMethod().getMethodName(), status,
                String.valueOf(duration), message, screenshot});
    }

    private String shortMessage(Throwable t) {
        if (t == null || t.getMessage() == null) {
            return "";
        }
        String text = t.getMessage().replace("\r", " ").replace("\n", " ");
        return text.length() > 250 ? text.substring(0, 250) + "..." : text;
    }

    private void writeCsv() {
        Path file = Paths.get(System.getProperty("user.dir"), "reports", "automation-results.csv");
        List<String> lines = new ArrayList<>();
        lines.add("Run time,Manual TC ID,Test method,Status,Duration (ms),Failure message,Screenshot file");
        String now = LocalDateTime.now().withNano(0).toString();
        synchronized (ROWS) {
            for (String[] row : ROWS) {
                StringBuilder line = new StringBuilder(now);
                for (String cell : row) {
                    line.append(",\"").append(cell.replace("\"", "'")).append("\"");
                }
                lines.add(line.toString());
            }
        }
        try {
            Files.createDirectories(file.getParent());
            Files.write(file, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.err.println("Could not write CSV: " + e.getMessage());
        }
    }
}
