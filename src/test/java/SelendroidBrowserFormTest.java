import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.example.AppiumServerManager;
import com.example.DriverFactory;
import com.example.ExtentReportManager;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.*;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.*;

import java.lang.reflect.Method;
import java.time.Duration;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class SelendroidBrowserFormTest {

    private AndroidDriver driver;
    private WebDriverWait wait;
    private static ExtentReports extent;
    private ExtentTest test;

    // ====== GENERIC SWIPE-UNTIL-VISIBLE HELPER ======
    private WebElement swipeUntilVisible(By locator, int maxSwipes) {
        for (int i = 0; i < maxSwipes; i++) {
            List<WebElement> elements = driver.findElements(locator);
            if (!elements.isEmpty() && elements.get(0).isDisplayed()) {
                return elements.get(0);
            }

            Dimension size = driver.manage().window().getSize();
            int startX = size.width / 2;
            int startY = (int) (size.height * 0.8);
            int endY = (int) (size.height * 0.3);

            PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
            Sequence swipe = new Sequence(finger, 1);
            swipe.addAction(finger.createPointerMove(
                    Duration.ofMillis(0),
                    PointerInput.Origin.viewport(),
                    startX, startY));
            swipe.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
            swipe.addAction(finger.createPointerMove(
                    Duration.ofMillis(600),
                    PointerInput.Origin.viewport(),
                    startX, endY));
            swipe.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));

            driver.perform(Collections.singletonList(swipe));
        }

        throw new NoSuchElementException("Element not found after swiping: " + locator);
    }
    // =================================================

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

    @Test
    public void scenario2_browser_longContent_and_form() {
        test.info("Scenario 2: Browser → Long Content Page → Normal link → Form page");

        // ===== STEP 1: open browser from main screen =====
        WebElement startWebview = wait.until(
                ExpectedConditions.elementToBeClickable(
                        AppiumBy.accessibilityId("buttonStartWebviewCD")));
        startWebview.click();
        test.info("Opened Browser / WebView screen from main page.");

        // ===== STEP 2: select 'Long Content Page' from dropdown =====
        WebElement spinner = wait.until(
                ExpectedConditions.elementToBeClickable(
                        AppiumBy.id("io.selendroid.testapp:id/spinner_webdriver_test_data")));
        spinner.click();

        WebElement longContent = wait.until(
                ExpectedConditions.elementToBeClickable(
                        AppiumBy.androidUIAutomator("new UiSelector().text(\"Long Content Page\")")));
        longContent.click();
        test.info("Selected 'Long Content Page' from dropdown.");

        // ===== STEP 3: scroll to "Middle of the screen" and click 'Normal link' =====
        By middleOfScreenLocator =
                AppiumBy.xpath("//android.widget.TextView[contains(@text,'Middle of the screen')]");
        WebElement middleText = swipeUntilVisible(middleOfScreenLocator, 10);
        test.info("Reached text block: '" + middleText.getText() + "'");

        By normalLinkLocator = AppiumBy.accessibilityId("Normal link");
        WebElement normalLink = swipeUntilVisible(normalLinkLocator, 2);
        normalLink.click();
        test.info("Clicked 'Normal link' in Long Content page.");

        // Assert new page heading
        By xhtmlHeading = By.xpath("//android.view.View[@text=\"XHTML Might Be The Future\"]");
        WebElement heading = wait.until(
                ExpectedConditions.visibilityOfElementLocated(xhtmlHeading));
        Assert.assertEquals(heading.getText().trim(), "XHTML Might Be The Future",
                "Heading after clicking Normal link should be 'XHTML Might Be The Future'.");
        test.pass("Verified heading 'XHTML Might Be The Future' after Normal link click.");

        // ===== STEP 4: switch dropdown to formPage (stay on same screen) =====
        spinner = wait.until(
                ExpectedConditions.elementToBeClickable(
                        AppiumBy.id("io.selendroid.testapp:id/spinner_webdriver_test_data")));
        spinner.click();

        WebElement formPage = wait.until(
                ExpectedConditions.elementToBeClickable(
                        AppiumBy.androidUIAutomator("new UiSelector().text(\"formPage\")")));
        formPage.click();
        test.info("Switched to 'formPage' from the same WebView screen.");

        // ===== STEP 5: checkboxes, radios, multi-select, lists, etc. =====

        // Checkbox
        WebElement checky = wait.until(
                ExpectedConditions.elementToBeClickable(
                        AppiumBy.androidUIAutomator("new UiSelector().resourceId(\"checky\")")));
        checky.click();

        // Radio buttons: One, Two, One, Two
        WebElement radioOneFirst = wait.until(
                ExpectedConditions.elementToBeClickable(
                        AppiumBy.androidUIAutomator("new UiSelector().text(\"One\").instance(0)")));
        radioOneFirst.click();

        WebElement radioTwo = wait.until(
                ExpectedConditions.elementToBeClickable(
                        AppiumBy.androidUIAutomator("new UiSelector().text(\"Two\")")));
        radioTwo.click();

        // Multi-select “Ham”
        WebElement multi = wait.until(
                ExpectedConditions.elementToBeClickable(
                        AppiumBy.androidUIAutomator("new UiSelector().resourceId(\"multi\")")));
        multi.click();

        WebElement hamOption = wait.until(
                ExpectedConditions.elementToBeClickable(
                        AppiumBy.androidUIAutomator("new UiSelector().text(\"Ham\")")));
        hamOption.click();

        WebElement okBtn = wait.until(
                ExpectedConditions.elementToBeClickable(
                        AppiumBy.id("android:id/button1")));
        okBtn.click();

        // Three “0 selected” spinners → select_1
        selectFromZeroSelectedSpinner(0);
        selectFromZeroSelectedSpinner(1);
        selectFromZeroSelectedSpinner(2);

        // Radio combinations again
        WebElement radioOneAgain = wait.until(
                ExpectedConditions.elementToBeClickable(
                        AppiumBy.androidUIAutomator("new UiSelector().text(\"One\").instance(0)")));
        radioOneAgain.click();

        WebElement radioTwoAgain = wait.until(
                ExpectedConditions.elementToBeClickable(
                        AppiumBy.androidUIAutomator("new UiSelector().text(\"Two\")")));
        radioTwoAgain.click();

        WebElement radioOneLast = wait.until(
                ExpectedConditions.elementToBeClickable(
                        AppiumBy.androidUIAutomator("new UiSelector().text(\"One\")")));
        radioOneLast.click();

        WebElement radioTwoLast = wait.until(
                ExpectedConditions.elementToBeClickable(
                        AppiumBy.androidUIAutomator("new UiSelector().text(\"Two\")")));
        radioTwoLast.click();

        // Spinner (instance 10) → "nothing"
        WebElement spinner10 = wait.until(
                ExpectedConditions.elementToBeClickable(
                        AppiumBy.androidUIAutomator(
                                "new UiSelector().className(\"android.widget.Spinner\").instance(10)")));
        spinner10.click();

        WebElement nothingOption = wait.until(
                ExpectedConditions.elementToBeClickable(
                        AppiumBy.androidUIAutomator("new UiSelector().text(\"nothing\")")));
        nothingOption.click();

        // Checkbox cheese + redirect + Two (these are lower on the page, so scroll)
        By cheeseLocator = AppiumBy.androidUIAutomator("new UiSelector().resourceId(\"cheese\")");
        WebElement cheese = swipeUntilVisible(cheeseLocator, 6);
        cheese.click();

        By redirectLocator = AppiumBy.androidUIAutomator("new UiSelector().resourceId(\"redirect\")");
        WebElement redirect = swipeUntilVisible(redirectLocator, 4);
        redirect.click();

        WebElement twoAfterRedirect = wait.until(
                ExpectedConditions.elementToBeClickable(
                        AppiumBy.androidUIAutomator("new UiSelector().text(\"Two\")")));
        twoAfterRedirect.click();

        // Name + numeric fields (also down the page, scroll again)
        By nameLabelLocator =
                AppiumBy.androidUIAutomator("new UiSelector().text(\"name\").instance(0)");
        WebElement nameLabel = swipeUntilVisible(nameLabelLocator, 4);
        nameLabel.click();

        WebElement nameInput = wait.until(
                ExpectedConditions.elementToBeClickable(
                        AppiumBy.androidUIAutomator(
                                "new UiSelector().className(\"android.widget.EditText\").instance(7)")));
        nameInput.click();
        nameInput.clear();
        nameInput.sendKeys("MH");

        WebElement idName1 = wait.until(
                ExpectedConditions.elementToBeClickable(
                        AppiumBy.androidUIAutomator("new UiSelector().resourceId(\"id-name1\")")));
        idName1.click();
        idName1.clear();
        idName1.sendKeys("18");

        // Hide keyboard
        driver.executeScript("mobile:pressKey", Map.of("keycode", 4));

        // Scroll to the second Submit button and click it
        By secondSubmitLocator = By.xpath("(//android.widget.Button[@text='Submit'])[2]");
        WebElement submit = swipeUntilVisible(secondSubmitLocator, 4);
        submit.click();
        test.info("Form submitted via lower Submit button.");

        // ===== Assertions =====

        // Assertion 1: Success text visible (resource-id = greeting)
        By greetingLocator = By.xpath("//android.view.View[@resource-id=\"greeting\"]");
        WebElement greetingElement = wait.until(
                ExpectedConditions.visibilityOfElementLocated(greetingLocator));
        String greetingText = greetingElement.getText();

        test.info("Greeting text: '" + greetingText + "'");
        Assert.assertEquals(greetingText.trim(), "Success!",
                "Greeting text should be 'Success!'");
        test.pass("Assertion 1 passed: 'Success!' text is visible.");

        // Go back to main screen
        WebElement goBack = wait.until(
                ExpectedConditions.elementToBeClickable(
                        AppiumBy.id("io.selendroid.testapp:id/goBack")));
        goBack.click();

        // Assertion 2: Title text = selendroid-test-app
        By titleLocator = By.id("android:id/title");
        WebElement titleElement = wait.until(
                ExpectedConditions.visibilityOfElementLocated(titleLocator));
        String titleText = titleElement.getText();

        test.info("Main screen title: '" + titleText + "'");
        Assert.assertEquals(titleText.trim(), "selendroid-test-app",
                "Main screen title should be 'selendroid-test-app'.");
        test.pass("Assertion 2 passed: navigated back to main screen with correct title.");

        // ------------------- Close app at the end of scenario -------------------
        driver.terminateApp("io.selendroid.testapp");
    }

    // Helper for the three "0 selected" spinners
    private void selectFromZeroSelectedSpinner(int instanceIndex) {
        WebElement zeroSelected = wait.until(
                ExpectedConditions.elementToBeClickable(
                        AppiumBy.androidUIAutomator(
                                "new UiSelector().text(\"0 selected\").instance(" + instanceIndex + ")")));
        zeroSelected.click();

        WebElement select1 = wait.until(
                ExpectedConditions.elementToBeClickable(
                        AppiumBy.androidUIAutomator("new UiSelector().text(\"select_1\")")));
        select1.click();

        WebElement okBtn = wait.until(
                ExpectedConditions.elementToBeClickable(
                        AppiumBy.id("android:id/button1")));
        okBtn.click();
    }

}
