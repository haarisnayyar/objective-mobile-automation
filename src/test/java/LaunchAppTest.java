import com.example.AppiumServerManager;
import com.example.DriverFactory;
import io.appium.java_client.android.AndroidDriver;
import org.testng.Assert;
import org.testng.annotations.*;

public class LaunchAppTest {
    private AndroidDriver driver;

    @BeforeClass
    public void startServer() { AppiumServerManager.start(); }

    @AfterClass(alwaysRun = true)
    public void stopServer() { AppiumServerManager.stop(); }

    @BeforeMethod
    public void setUp() { driver = DriverFactory.createAndroidDriver(); }

    @AfterMethod(alwaysRun = true)
    public void tearDown() { if (driver != null) driver.quit(); }

    @Test
    public void appLaunches() {
        Assert.assertNotNull(driver.getSessionId(), "Session should be active.");
    }
}
