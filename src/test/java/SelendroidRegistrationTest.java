import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.example.AppiumServerManager;
import com.example.DriverFactory;
import com.example.ExtentReportManager;
import org.testng.Assert;
import org.testng.annotations.*;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.lang.reflect.Method;
import java.time.Duration;
import java.util.Map;

public class SelendroidRegistrationTest {

    private AndroidDriver driver;
    private WebDriverWait wait;

    // ExtentReports
    private static ExtentReports extent;
    private ExtentTest test;

    @BeforeClass
    public void setupReport() {
        // Initialize Extent HTML reporter
        extent = ExtentReportManager.getInstance();

        // Start Appium server
        AppiumServerManager.start();
    }

    @BeforeMethod
    public void setUp(Method method) {
        // Create a new test in the report
        test = ExtentReportManager.createTest(method.getName());
        test.info("Starting driver");
        // Initialize Appium Driver
        driver = DriverFactory.createAndroidDriver();
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        test.info("Driver initialized successfully");
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        if (driver != null) {
            driver.quit();
            test.info("Driver session closed");
        }
    }

    @AfterClass(alwaysRun = true)
    public void flushReport() {
        if (extent != null) {
            extent.flush();
        }
        AppiumServerManager.stop();
    }

    @Test
    public void scenario1_register_then_webview_assertions() {
        test.info("Starting Scenario 1: Registration + WebView validation");

        // ------------------- Registration screen -------------------
        WebElement startReg = wait.until(ExpectedConditions.elementToBeClickable(
                AppiumBy.accessibilityId("startUserRegistrationCD")));
        startReg.click();
        test.info("Clicked Start User Registration");

        WebElement username = wait.until(ExpectedConditions.elementToBeClickable(
                AppiumBy.id("io.selendroid.testapp:id/inputUsername")));
        username.sendKeys("M.Haaris");
        test.info("Entered username");

        WebElement email = wait.until(ExpectedConditions.elementToBeClickable(
                AppiumBy.accessibilityId("email of the customer")));
        email.sendKeys("haaris.nayyar@venturedive.com");
        test.info("Entered email");

        WebElement pwd = wait.until(ExpectedConditions.elementToBeClickable(
                AppiumBy.id("io.selendroid.testapp:id/inputPassword")));
        pwd.sendKeys("1234567890");
        test.info("Entered password");

        WebElement name = wait.until(ExpectedConditions.elementToBeClickable(
                AppiumBy.id("io.selendroid.testapp:id/inputName")));
        name.clear();
        name.sendKeys("Tester");
        test.info("Entered display name");

        // Preferred language dropdown → select Java
        WebElement langDrop = wait.until(ExpectedConditions.elementToBeClickable(
                AppiumBy.id("io.selendroid.testapp:id/input_preferedProgrammingLanguage")));
        langDrop.click();
        test.info("Opened language dropdown");

        wait.until(ExpectedConditions.elementToBeClickable(
                AppiumBy.androidUIAutomator("new UiSelector().text(\"Java\")"))).click();
        test.info("Selected Java option");

        // Dismiss picker (BACK)
        driver.executeScript("mobile: pressKey", Map.of("keycode", 4));

        // Checkbox "I accept adds"
        WebElement acceptAdds = wait.until(ExpectedConditions.elementToBeClickable(
                AppiumBy.id("io.selendroid.testapp:id/input_adds")));
        acceptAdds.click();
        test.info("Clicked Accept Adds checkbox");

        // Preview then confirm registration
        wait.until(ExpectedConditions.elementToBeClickable(
                AppiumBy.id("io.selendroid.testapp:id/btnRegisterUser"))).click();
        test.info("Clicked Preview Register button");

        wait.until(ExpectedConditions.elementToBeClickable(
                AppiumBy.id("io.selendroid.testapp:id/buttonRegisterUser"))).click();
        test.info("Clicked Final Register button");

        // ------------------- WebView screen actions -------------------
        wait.until(ExpectedConditions.elementToBeClickable(
                AppiumBy.accessibilityId("buttonStartWebviewCD"))).click();
        test.info("Navigated to WebView screen");

        WebElement webviewName = wait.until(ExpectedConditions.elementToBeClickable(
                AppiumBy.className("android.widget.EditText")));
        webviewName.clear();
        webviewName.sendKeys("Tester");
        test.info("Entered name inside WebView");

        // Select car
        wait.until(ExpectedConditions.elementToBeClickable(
                AppiumBy.androidUIAutomator("new UiSelector().text(\"Volvo\")"))).click();
        test.info("Selected Volvo");

        wait.until(ExpectedConditions.elementToBeClickable(
                AppiumBy.androidUIAutomator("new UiSelector().text(\"Mercedes\")"))).click();
        test.info("Selected Mercedes");

        // Click submit
        wait.until(ExpectedConditions.elementToBeClickable(
                AppiumBy.androidUIAutomator("new UiSelector().text(\"Send me your name!\")"))).click();
        test.info("Submitted form inside WebView");

        // ------------------- Assertions -------------------
        By resultNameXpath = By.xpath("//android.webkit.WebView[@text=\"Hello: Tester\"]/android.widget.TextView[1]");
        By resultCarXpath  = By.xpath("//android.webkit.WebView[@text=\"Hello: Tester\"]/android.widget.TextView[2]");

        String resultNameText = wait.until(ExpectedConditions.presenceOfElementLocated(resultNameXpath)).getText();
        String resultCarText  = wait.until(ExpectedConditions.presenceOfElementLocated(resultCarXpath)).getText();

        Assert.assertTrue(resultNameText.contains("Tester"),
                "Result should include the entered name. Actual: " + resultNameText);

        Assert.assertTrue(resultCarText.toLowerCase().contains("mercedes"),
                "Result should include 'Mercedes'. Actual: " + resultCarText);

        test.pass("Assertions passed — name & Mercedes successfully shown!");

        // Navigate back to home (optional)
        wait.until(ExpectedConditions.elementToBeClickable(
                AppiumBy.id("io.selendroid.testapp:id/goBack"))).click();
        test.info("Clicked Go Back");
        // ------------------- Close app at the end of scenario -------------------
        driver.terminateApp("io.selendroid.testapp");
    }
}
