import com.example.AppiumServerManager;
import com.example.DriverFactory;
import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.Rectangle;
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

public class DragAndDropTest {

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
        // Start Appium service
        AppiumServerManager.start();

        // Set up Extent report (single report for this class)
        ExtentSparkReporter spark =
                new ExtentSparkReporter("target/DragAndDropTestReport.html");
        extent = new ExtentReports();
        extent.attachReporter(spark);
    }

    @BeforeMethod
    public void setUp(Method method) {
        driver = DriverFactory.createAndroidDriver();
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        // Create Extent node for each test method
        test = extent.createTest(method.getName());
        test.info("Starting test: " + method.getName());
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {
        // Basic logging of result into Extent
        if (result.getStatus() == ITestResult.FAILURE) {
            test.fail(result.getThrowable());
        } else if (result.getStatus() == ITestResult.SUCCESS) {
            test.pass("Test passed");
        } else if (result.getStatus() == ITestResult.SKIP) {
            test.skip("Test skipped");
        }

        if (driver != null) {
            try {
                // Explicitly close Task-2 app
                driver.terminateApp("com.mobeta.android.demodslv");
            } catch (Exception ignored) {
            }
            driver.quit();
        }
    }

    @AfterClass(alwaysRun = true)
    public void afterClass() {
        AppiumServerManager.stop();
        if (extent != null) {
            extent.flush(); // write report to disk
        }
    }

    // -------------------------------------------------
    // Scenario 1
    // -------------------------------------------------

    @Test
    public void scenario1_wrap_nigeria_to_top_and_remove_afghanistan() {
        test.info("Step 1: Open 'Warp' from home screen");

        WebElement warpOption = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.xpath("//android.widget.TextView[@resource-id='com.mobeta.android.demodslv:id/activity_title' and @text='Warp']")
                )
        );
        warpOption.click();

        test.info("Step 2: Drag 'Nigeria' to the top using incremental hops");
        dragLabelToTopIncremental("Nigeria", 12, 3.0);

        test.info("Step 3: Verify 'Nigeria' is now the first visible row");
        scrollToTop();
        WebElement topCountry = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("(//android.widget.ListView//android.widget.TextView)[1]")
                )
        );
        Assert.assertEquals(
                topCountry.getText().trim(),
                "Nigeria",
                "Nigeria should be at the top of the list after drag-and-drop."
        );
        test.pass("Verified 'Nigeria' is at the top after drag-and-drop.");

        test.info("Step 4: Remove 'Afghanistan' by swiping LEFT on its handle");
        try {
            swipeLeftByHandle("Afghanistan");
        } catch (org.openqa.selenium.NoSuchElementException e) {
            test.info("Afghanistan was not found after drag – assuming already gone.");
        }

        test.info("Step 5: Final assertions – Nigeria on top, Afghanistan not anywhere in the list");

        // Re-confirm Nigeria is still at the top
        scrollToTop();
        WebElement topAfterRemoval = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("(//android.widget.ListView//android.widget.TextView)[1]")
                )
        );
        Assert.assertEquals(
                topAfterRemoval.getText().trim(),
                "Nigeria",
                "Nigeria should remain at the top of the list."
        );
        test.pass("Verified 'Nigeria' is still at the top after removal.");

        // Collect all country names (scrolling down until Zimbabwe/end) and assert Afghanistan is not present
        Set<String> allCountries = collectAllCountryNames();
        test.info("All countries after removal (from top to Zimbabwe/end): " + allCountries);

        Assert.assertFalse(
                allCountries.contains("Afghanistan"),
                "Afghanistan should NOT be present anywhere in the list after removal."
        );
        test.pass("Verified 'Afghanistan' is not present anywhere in the list.");

        // Optional but nice: confirm we actually reached Zimbabwe (end of list)
        Assert.assertTrue(
                allCountries.contains("Zimbabwe"),
                "Zimbabwe should be present as the final country in the list."
        );
        test.pass("Verified that 'Zimbabwe' exists – list was scrolled until the end.");
    }

    // -------------------------------------------------
    // Helpers
    // -------------------------------------------------

    private void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Scroll the first scrollable list until the given text is visible.
     */
    private WebElement uiScrollToText(String text, boolean exact) {
        String selector = exact
                ? "new UiSelector().text(\"" + text + "\")"
                : "new UiSelector().textContains(\"" + text + "\")";

        String uiScrollable =
                "new UiScrollable(new UiSelector().scrollable(true)).scrollIntoView(" + selector + ")";
        return driver.findElement(AppiumBy.androidUIAutomator(uiScrollable));
    }

    /**
     * Scrolls the list back to the very top.
     */
    private void scrollToTop() {
        try {
            driver.findElement(
                    AppiumBy.androidUIAutomator(
                            "new UiScrollable(new UiSelector().scrollable(true)).scrollToBeginning(10)"
                    )
            );
        } catch (Exception ignored) {
        }
    }

    /**
     * Optional helper: first n visible labels under the ListView.
     */
    private List<String> getTopNLabels(int n) {
        String xpath = String.format("(//android.widget.ListView//android.widget.TextView)[position()<=%d]", n);
        List<WebElement> els = driver.findElements(AppiumBy.xpath(xpath));
        List<String> labels = new ArrayList<>();

        for (WebElement e : els) {
            String t = e.getText();
            if (t != null && !t.isEmpty()) {
                labels.add(t.trim());
            }
        }
        return labels;
    }

    /**
     * Drag the row identified by its label text upward in several short hops
     * until it becomes the first visible row.
     */
    private void dragLabelToTopIncremental(String labelText, int maxTries, double hopRows) {
        // Ensure label is visible first
        uiScrollToText(labelText, true);

        for (int i = 0; i < maxTries; i++) {
            try {
                WebElement firstCell = driver.findElement(
                        AppiumBy.xpath("(//android.widget.ListView//android.widget.TextView)[1]")
                );
                String firstText = firstCell.getText().trim();
                if (labelText.equals(firstText)) {
                    test.info("Label '" + labelText + "' reached the top after " + (i + 1) + " hops.");
                    return;
                }
            } catch (org.openqa.selenium.NoSuchElementException ignored) {
            }

            // Re-locate label and its handle each loop
            WebElement labelEl = driver.findElement(
                    AppiumBy.androidUIAutomator("new UiSelector().text(\"" + labelText + "\")")
            );
            WebElement handleEl = driver.findElement(
                    AppiumBy.xpath("//android.widget.TextView[@text='" + labelText + "']" +
                            "/following-sibling::android.widget.ImageView")
            );

            Rectangle labelRect = labelEl.getRect();
            Rectangle handleRect = handleEl.getRect();

            int rowH = labelRect.getHeight();
            int startX = handleRect.getX() + handleRect.getWidth() / 2;
            int startY = handleRect.getY() + handleRect.getHeight() / 2;
            int endY = Math.max(
                    160,
                    startY - (int) (rowH * hopRows)
            );

            Map<String, Object> params = new HashMap<>();
            params.put("startX", startX);
            params.put("startY", startY);
            params.put("endX", startX);
            params.put("endY", endY);
            params.put("speed", 1200);

            driver.executeScript("mobile: dragGesture", params);
            sleep(350);
        }

        test.warning("Label '" + labelText + "' did not reach top within maxTries; assertion will decide.");
    }

    /**
     * Swipe the row LEFT using its rectangular handle (ImageView) so the row dismisses.
     */
    private void swipeLeftByHandle(String labelText) {
        // Ensure row is in view
        uiScrollToText(labelText, true);

        driver.findElement(
                AppiumBy.androidUIAutomator("new UiSelector().text(\"" + labelText + "\")")
        );

        WebElement handleEl = driver.findElement(
                AppiumBy.xpath("//android.widget.TextView[@text='" + labelText + "']" +
                        "/following-sibling::android.widget.ImageView")
        );

        Rectangle r = handleEl.getRect();
        int startX = r.getX() + (int) (r.getWidth() * 0.9);
        int endX = r.getX() - (int) (r.getWidth() * 1.2);
        int y = r.getY() + r.getHeight() / 2;

        Map<String, Object> params = new HashMap<>();
        params.put("startX", startX);
        params.put("startY", y);
        params.put("endX", endX);
        params.put("endY", y);
        params.put("speed", 2200);

        driver.executeScript("mobile: dragGesture", params);
        sleep(250);

        String[] labels = {"Remove", "DELETE", "Delete", "OK", "Yes"};
        for (String l : labels) {
            List<WebElement> btns = driver.findElements(
                    AppiumBy.androidUIAutomator("new UiSelector().text(\"" + l + "\")")
            );
            if (!btns.isEmpty()) {
                btns.get(0).click();
                sleep(200);
                break;
            }
        }

        test.info("Swiped left on '" + labelText + "' row to delete it (if present).");
    }

    /**
     * Collects all country names by scrolling down through the list
     * from the top until Zimbabwe (or no new items) is reached.
     */
    private Set<String> collectAllCountryNames() {
        Set<String> all = new LinkedHashSet<>();

        scrollToTop();
        sleep(500);

        int maxScrolls = 40; // safety net
        for (int i = 0; i < maxScrolls; i++) {
            List<WebElement> visible = driver.findElements(
                    By.id("com.mobeta.android.demodslv:id/text")
            );

            int before = all.size();
            String lastSeen = null;

            for (WebElement e : visible) {
                String t = e.getText();
                if (t != null && !t.isEmpty()) {
                    String trimmed = t.trim();
                    all.add(trimmed);
                    lastSeen = trimmed;
                }
            }

            // If we have seen "Zimbabwe" at any point, we consider the end reached
            if (all.contains("Zimbabwe") || "Zimbabwe".equals(lastSeen)) {
                test.info("Reached 'Zimbabwe' in the list, stopping scroll.");
                break;
            }

            // Scroll down one page
            swipeUpOnePage();
            sleep(400);

            // If no new items were added, we are at the end
            if (all.size() == before) {
                test.info("No new countries detected after scroll, assuming end of list.");
                break;
            }
        }

        test.info("Total countries collected: " + all.size());
        return all;
    }

    /**
     * Generic "swipe up" on the list (center X, from ~80% to ~30% of the screen).
     */
    private void swipeUpOnePage() {
        Dimension size = driver.manage().window().getSize();
        int width = size.getWidth();
        int height = size.getHeight();

        int startX = width / 2;
        int startY = (int) (height * 0.8);
        int endY = (int) (height * 0.3);

        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger_scroll");
        Sequence swipe = new Sequence(finger, 1);

        swipe.addAction(finger.createPointerMove(
                Duration.ofMillis(0),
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
