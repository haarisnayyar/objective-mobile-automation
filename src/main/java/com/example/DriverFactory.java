package com.example;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.remote.DesiredCapabilities;

import java.net.MalformedURLException;
import java.net.URI;

public class DriverFactory {

    public static AndroidDriver createAndroidDriver() {
        String deviceName      = System.getProperty("deviceName", "Android Emulator");
        String udid            = System.getProperty("udid", "");
        String avd             = System.getProperty("avd", "");
        String platformVersion = System.getProperty("platformVersion", "11");

        String appPackage  = System.getProperty("appPackage", "");
        String appActivity = System.getProperty("appActivity", "");
        String appPath     = System.getProperty("app", "");

        DesiredCapabilities caps = new DesiredCapabilities();
        caps.setCapability("platformName", "Android");
        caps.setCapability("appium:automationName", "UiAutomator2");
        caps.setCapability("appium:deviceName", deviceName);
        caps.setCapability("appium:platformVersion", platformVersion);

        if (!udid.isEmpty()) {
            caps.setCapability("appium:udid", udid);
        }
        if (!avd.isEmpty())  {
            caps.setCapability("appium:avd", avd);
        }

        caps.setCapability("appium:newCommandTimeout", 300);
        caps.setCapability("appium:autoGrantPermissions", true);
        caps.setCapability("appium:noReset", true);

        // --------- APP / PACKAGE / ACTIVITY HANDLING ---------
        if (!appPath.isEmpty()) {
            // NativeDemo (and also works for Selendroid if you pass -Dapp)
            caps.setCapability("appium:app", appPath);

            // If package/activity are provided via profile, use them as well
            if (!appPackage.isEmpty()) {
                caps.setCapability("appium:appPackage", appPackage);
            }
            if (!appActivity.isEmpty()) {
                caps.setCapability("appium:appActivity", appActivity);
            }

            // Fix for WDIO demo app: don't get stuck waiting on SplashActivity
            caps.setCapability("appium:appWaitActivity", "*");
            caps.setCapability("appium:appWaitForLaunch", false);

        } else if (!appPackage.isEmpty() && !appActivity.isEmpty()) {
            // Selendroid profile without explicit app path
            caps.setCapability("appium:appPackage", appPackage);
            caps.setCapability("appium:appActivity", appActivity);
            caps.setCapability("appium:appWaitActivity", "*");
            caps.setCapability("appium:appWaitForLaunch", false);

        } else {
            throw new IllegalArgumentException(
                    "Provide either -Dapp=/path/app.apk OR -DappPackage + -DappActivity.");
        }
        // -----------------------------------------------------

        try {
            String serverUrl = AppiumServerManager.getServiceUrl();
            return new AndroidDriver(URI.create(serverUrl).toURL(), caps);
        } catch (MalformedURLException e) {
            throw new RuntimeException(e);
        }
    }
}
