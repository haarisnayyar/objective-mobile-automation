import com.example.AppiumServerManager;
import com.example.DriverFactory;
import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.ITestResult;
import org.testng.annotations.*;

import java.lang.reflect.Method;
import java.time.Duration;
import java.util.*;

public class MultiChoiceTest {

    private AndroidDriver driver;
    private WebDriverWait wait;

    // Extent reports
    private static ExtentReports extent;
    private ExtentTest test;

    // -------------------------------------------------
    // TestNG lifecycle
    // -------------------------------------------------

    @BeforeClass
    public void beforeClass() {
        AppiumServerManager.start();
        ExtentSparkReporter spark =
                new ExtentSparkReporter("target/MultiChoiceTestReport.html");
        extent = new ExtentReports();
        extent.attachReporter(spark);
    }

    @BeforeMethod
    public void setUp(Method method) {
        driver = DriverFactory.createAndroidDriver();
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        test = extent.createTest(method.getName());
        test.info("Starting test: " + method.getName());
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {
        if (result.getStatus() == ITestResult.FAILURE) {
            test.fail(result.getThrowable());
        } else if (result.getStatus() == ITestResult.SUCCESS) {
            test.pass("Test passed");
        } else if (result.getStatus() == ITestResult.SKIP) {
            test.skip("Test skipped");
        }

        if (driver != null) {
            try {
                driver.terminateApp("com.mobeta.android.demodslv");
            } catch (Exception ignored) {}
            driver.quit();
        }
    }

    @AfterClass(alwaysRun = true)
    public void afterClass() {
        AppiumServerManager.stop();
        if (extent != null) extent.flush();
    }

    // -------------------------------------------------
    // Scenario 2
    // -------------------------------------------------

    @Test
    public void scenario2_multi_choice_delete_and_launch_second_app() {
        test.info("Step 1: Open 'Multiple-choice mode'");

        WebElement choice;
        try {
            choice = wait.until(ExpectedConditions.elementToBeClickable(
                    AppiumBy.androidUIAutomator("new UiSelector().text(\"Multiple-choice mode\")")));
        } catch (Exception e) {
            choice = wait.until(ExpectedConditions.elementToBeClickable(
                    AppiumBy.androidUIAutomator("new UiSelector().text(\"Multi choice questions\")")));
        }
        choice.click();

        test.info("Step 2: Select 5 items (fixed list, shuffled)");

        List<String> items = new ArrayList<>(Arrays.asList(
                "Joe Zawinul",
                "Michael Brecker",
                "Miles Davis",
                "Chick Corea",
                "Brad Mehldau"
        ));

        // randomize, then take first 5 (all of them here)
        Collections.shuffle(items);
        List<String> selected = new ArrayList<>(items.subList(0, 5));

        for (String label : selected) {
            WebElement el = scrollTo(label);
            test.info("Selecting item: " + label);
            el.click();
            sleep(2000);   // small visual delay between selections
        }

        test.info("Step 3: Delete ONLY the selected items (by label)");

        for (String label : selected) {
            test.info("Deleting selected item: " + label);

            // make sure row is visible again
            scrollTo(label);

            // that row's delete icon
            String deleteXpath =
                    "//android.widget.CheckedTextView[@resource-id='com.mobeta.android.demodslv:id/text' " +
                            "and @text='" + label + "']" +
                            "/following-sibling::android.widget.ImageView[@resource-id='com.mobeta.android.demodslv:id/click_remove']";

            List<WebElement> deleteButtons = driver.findElements(By.xpath(deleteXpath));
            if (deleteButtons.isEmpty()) {
                test.info("Delete button not found for '" + label + "' – maybe already removed.");
                continue;
            }

            deleteButtons.get(0).click();
            sleep(2000);   // delay between deletions
        }

        test.info("Step 4: Validate all selected items are removed from the ENTIRE list");

        Set<String> allLabels = collectAllItems();
        test.info("All labels after deletion: " + allLabels);

        for (String label : selected) {
            Assert.assertFalse(
                    allLabels.contains(label),
                    "Deleted item '" + label + "' found in list"
            );
        }
        test.pass("All selected items successfully deleted.");

        test.info("Step 5: Kill first app and launch second app");

        String firstApp = "com.mobeta.android.demodslv";
        String secondApp = "io.selendroid.testapp";

        // close first app
        driver.terminateApp(firstApp);
        test.info("Terminated first app: " + firstApp);

        // bring Selendroid to foreground (must already be installed)
        driver.activateApp(secondApp);

        // wait until package actually switches
        wait.until(d -> secondApp.equals(driver.getCurrentPackage()));

        Assert.assertEquals(driver.getCurrentPackage(), secondApp,
                "Second application package should be in foreground.");
        test.pass("Application 1 closed and Application 2 opened successfully.");
    }

    // -------------------------------------------------
    // Helpers
    // -------------------------------------------------

    private WebElement scrollTo(String text) {
        return driver.findElement(AppiumBy.androidUIAutomator(
                "new UiScrollable(new UiSelector().scrollable(true))" +
                        ".scrollIntoView(new UiSelector().text(\"" + text + "\"))"
        ));
    }

    private void sleep(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException ignored) {}
    }

    private Set<String> collectAllItems() {
        Set<String> all = new LinkedHashSet<>();
        scrollToTop();
        sleep(500);

        int max = 30;
        for (int i = 0; i < max; i++) {
            List<WebElement> visible =
                    driver.findElements(By.id("com.mobeta.android.demodslv:id/text"));
            int before = all.size();

            for (WebElement el : visible) {
                String t = el.getText();
                if (t != null && !t.trim().isEmpty()) {
                    all.add(t.trim());
                }
            }

            swipeUp();
            sleep(300);

            if (all.size() == before) break; // end of list
        }
        return all;
    }

    private void scrollToTop() {
        try {
            driver.findElement(AppiumBy.androidUIAutomator(
                    "new UiScrollable(new UiSelector().scrollable(true)).scrollToBeginning(10)"
            ));
        } catch (Exception ignored) {}
    }

    private void swipeUp() {
        Dimension size = driver.manage().window().getSize();
        int startX = size.getWidth() / 2;
        int startY = (int) (size.getHeight() * 0.8);
        int endY   = (int) (size.getHeight() * 0.3);

        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence swipe = new Sequence(finger, 1);

        swipe.addAction(finger.createPointerMove(
                Duration.ZERO,
                PointerInput.Origin.viewport(),
                startX, startY
        ));
        swipe.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        swipe.addAction(finger.createPointerMove(
                Duration.ofMillis(600),
                PointerInput.Origin.viewport(),
                startX, endY
        ));
        swipe.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));

        driver.perform(Collections.singletonList(swipe));
    }
}
