package com.abirami.duolingo.utils;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chromium.ChromiumDriver;
import org.openqa.selenium.chromium.ChromiumNetworkConditions;

/** Switches the browser offline / online. Works in Chrome and Edge only. */
public final class NetworkUtil {

    private NetworkUtil() {
    }

    public static boolean isSupported(WebDriver driver) {
        return driver instanceof ChromiumDriver;
    }

    public static void setOffline(WebDriver driver, boolean offline) {
        ChromiumNetworkConditions conditions = new ChromiumNetworkConditions();
        conditions.setOffline(offline);
        ((ChromiumDriver) driver).setNetworkConditions(conditions);
    }
}
