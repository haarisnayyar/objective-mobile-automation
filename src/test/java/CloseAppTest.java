import com.example.DriverFactory;
import com.example.AppiumServerManager;
import io.appium.java_client.android.AndroidDriver;
import org.testng.annotations.*;

public class CloseAppTest {

    private AndroidDriver driver;

    @BeforeClass
    public void startServer() {
        AppiumServerManager.start();
    }

    @BeforeMethod
    public void setUp() {
        driver = DriverFactory.createAndroidDriver();
    }

    @Test
    public void closeApplication() {
        System.out.println("Closing the application using terminateApp...");
        // This fully kills the app process
        driver.terminateApp("io.selendroid.testapp");
        // If you ever want a softer close (background), you can use:
        // driver.closeApp();
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        if (driver != null) {
            driver.quit(); // closes the driver session, emulator stays running
        }
    }

    @AfterClass(alwaysRun = true)
    public void stopServer() {
        AppiumServerManager.stop();
    }
}
