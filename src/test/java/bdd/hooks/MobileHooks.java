package bdd.hooks;

import com.example.DriverFactory;
import io.appium.java_client.android.AndroidDriver;
import io.cucumber.java.After;
import io.cucumber.java.Before;

public class MobileHooks {

    private static AndroidDriver driver;

    @Before
    public void beforeScenario() {
        // Reuse your existing DriverFactory (now using native-demo-app profile props)
        driver = DriverFactory.createAndroidDriver();
    }

    @After
    public void afterScenario() {
        if (driver != null) {
            driver.quit();
            driver = null;
        }
    }

    public static AndroidDriver getDriver() {
        return driver;
    }
}
