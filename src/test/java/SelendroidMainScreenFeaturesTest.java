import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.example.AppiumServerManager;
import com.example.DriverFactory;
import com.example.ExtentReportManager;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.*;

import java.lang.reflect.Method;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

public class SelendroidMainScreenFeaturesTest {

    private AndroidDriver driver;
    private WebDriverWait wait;
    private static ExtentReports extent;
    private ExtentTest test;

    @BeforeClass
    public void beforeClass() {
        extent = ExtentReportManager.getInstance();
        AppiumServerManager.start();
    }

    @BeforeMethod
    public void setUp(Method method) {
        test = ExtentReportManager.createTest(method.getName());
        driver = DriverFactory.createAndroidDriver();
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    @AfterClass(alwaysRun = true)
    public void afterClass() {
        extent.flush();
        AppiumServerManager.stop();
    }

    @Test(priority = 1)
    public void scenario3_progress_dialog_only() {
        test.info("Scenario 3 – part 1: verify 'Show Progress Bar for a while' dialog");

        // We land on the main screen after app launch.

        // 1) Click "Show Progress Bar for a while"
        WebElement showProgressButton = wait.until(
                ExpectedConditions.elementToBeClickable(
                        AppiumBy.accessibilityId("waitingButtonTestCD")
                ));
        showProgressButton.click();
        test.info("Clicked 'Show Progress Bar for a while'.");

        // 2) Wait briefly for the dialog message "Waiting Dialog"
        By dialogMessageLocator = By.id("android:id/message");
        WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(2));

        WebElement dialogMessage = shortWait.until(
                ExpectedConditions.visibilityOfElementLocated(dialogMessageLocator)
        );

        String dialogText = dialogMessage.getText();
        test.info("Dialog message text: '" + dialogText + "'");

        Assert.assertEquals(dialogText.trim(), "Waiting Dialog",
                "Dialog message should be 'Waiting Dialog'.");
        test.pass("Verified dialog text 'Waiting Dialog'.");

        // 3) While dialog is visible, verify that at least one ProgressBar is present
        By progressBarLocator = By.className("android.widget.ProgressBar");
        List<WebElement> progressBars = driver.findElements(progressBarLocator);

        Assert.assertFalse(progressBars.isEmpty(),
                "Progress bar should be visible while waiting dialog is shown.");
        test.pass("Verified progress bar is present in the waiting dialog.");

        // 4) Wait until the dialog is automatically dismissed
        wait.until(ExpectedConditions.invisibilityOfElementLocated(dialogMessageLocator));
        test.info("Waiting dialog dismissed automatically.");

        // 5) Assert that we are now on the registration screen
        By registerHeadingLocator = By.xpath(
                "//android.widget.TextView[@text='Welcome to register a new User']"
        );
        WebElement registerHeading = wait.until(
                ExpectedConditions.visibilityOfElementLocated(registerHeadingLocator)
        );

        Assert.assertTrue(registerHeading.isDisplayed(),
                "Registration heading should be visible after dialog closes.");
        test.pass("Navigated to 'Welcome to register a new User' screen.");

        // 6) Go back to the main screen (two Back presses)
        driver.executeScript("mobile:pressKey", Map.of("keycode", 4));
        driver.executeScript("mobile:pressKey", Map.of("keycode", 4));
        test.info("Pressed Back twice to return to main screen.");

        // 7) Verify that we are back on the main screen
        WebElement showProgressButtonMain = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        AppiumBy.accessibilityId("waitingButtonTestCD")
                ));
        Assert.assertTrue(showProgressButtonMain.isDisplayed(),
                "Main screen 'Show Progress Bar for a while' button should be visible again.");
        test.pass("Back on main screen after handling progress dialog flow.");
    }

    @Test(priority = 2)
    public void scenario3_toast_display() {
        test.info("Scenario 3 (part 2): Verify toast message from main screen.");

        // Click "Displays a Toast" button
        WebElement toastButton = wait.until(
                ExpectedConditions.elementToBeClickable(
                        AppiumBy.accessibilityId("showToastButtonCD")));
        toastButton.click();
        test.info("Clicked 'Displays a Toast' button.");

        // Toast is visible only for ~3–4 seconds, use a short dedicated wait
        WebDriverWait toastWait = new WebDriverWait(driver, Duration.ofSeconds(5));

        By toastLocator = By.xpath("//android.widget.Toast[@text='Hello selendroid toast!']");

        WebElement toastElement;
        try {
            toastElement = toastWait.until(
                    ExpectedConditions.presenceOfElementLocated(toastLocator));
        } catch (Exception e) {
            throw new NoSuchElementException();
        }

        String toastText = toastElement.getText();
        test.info("Toast text captured: '" + toastText + "'");
        Assert.assertEquals(toastText.trim(), "Hello selendroid toast!",
                "Toast text should be 'Hello selendroid toast!'.");
        test.pass("Verified toast message 'Hello selendroid toast!'.");
    }

    @Test(priority = 3)
    public void scenario3_focus_on_layout() {
        test.info("Scenario 3 (part 3): Verify focus toggling with 'Display and focus on layout'.");

        By usernameFieldLocator = By.id("io.selendroid.testapp:id/my_text_field");
        By focusButtonLocator  = By.id("io.selendroid.testapp:id/topLevelElementTest");
        By focusedTextLocator  = By.id("io.selendroid.testapp:id/focusedText");

        // 1) Top text field should be focused by default
        WebElement usernameField = wait.until(
                ExpectedConditions.visibilityOfElementLocated(usernameFieldLocator));

        String initialFocused = usernameField.getAttribute("focused");
        test.info("Initial 'focused' attribute of top text field = " + initialFocused);

        Assert.assertEquals(initialFocused, "true",
                "Top text field should be focused by default when app launches.");
        test.pass("Verified top text field is initially focused.");

        // 2) Tap "Display and focus on layout" → focus is moved away, helper text appears
        WebElement focusButton = wait.until(
                ExpectedConditions.elementToBeClickable(focusButtonLocator));
        focusButton.click();
        test.info("Tapped 'Display and focus on layout' (first time).");

        // Helper label: "Should only be found once"
        WebElement helperLabel = wait.until(
                ExpectedConditions.visibilityOfElementLocated(focusedTextLocator));
        String helperText = helperLabel.getText();
        test.info("Helper label text = '" + helperText + "'");

        Assert.assertEquals(helperText.trim(), "Should only be found once",
                "Helper label text should be 'Should only be found once'.");
        test.pass("Verified helper label is displayed after first tap.");

        // Wait until the top text field loses focus
        WebDriverWait loseFocusWait = new WebDriverWait(driver, Duration.ofSeconds(3));
        Boolean lostFocus = loseFocusWait.until(d -> {
            WebElement field = d.findElement(usernameFieldLocator);
            return "false".equalsIgnoreCase(field.getAttribute("focused"));
        });

        test.info("Top text field focused AFTER first tap = " + lostFocus);
        Assert.assertTrue(lostFocus,
                "Top text field should lose focus after first tap on 'Display and focus on layout'.");

        // 3) Tap "Display and focus on layout" again → focus returns to top text field
        focusButton.click();
        test.info("Tapped 'Display and focus on layout' (second time).");

        WebDriverWait gainFocusWait = new WebDriverWait(driver, Duration.ofSeconds(3));
        Boolean gainedFocus = gainFocusWait.until(d -> {
            WebElement field = d.findElement(usernameFieldLocator);
            return "true".equalsIgnoreCase(field.getAttribute("focused"));
        });

        test.info("Top text field focused AFTER second tap = " + gainedFocus);
        Assert.assertTrue(gainedFocus,
                "Top text field should regain focus after second tap on 'Display and focus on layout'.");
        test.pass("Verified focus toggling: field lost focus then regained it.");

        // ------------------- Close app at the end of scenario -------------------
        driver.terminateApp("io.selendroid.testapp");
    }

}
