package bdd.steps;

import bdd.hooks.MobileHooks;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;
import org.openqa.selenium.Point;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;

import java.time.Duration;
import java.util.Arrays;

public class SwipeAndDragSteps {

    // ----------------- Helpers -----------------

    private AndroidDriver driver() {
        return MobileHooks.getDriver();
    }

    // Centralized explicit wait (10s – adjust if needed)
    private WebDriverWait appwait() {
        return new WebDriverWait(driver(), Duration.ofSeconds(10));
    }

    private void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    // Generic swipe / drag helper using W3C actions
    private void performSwipe(PointerInput finger, Point start, Point end, int sequenceId) {
        Sequence swipe = new Sequence(finger, sequenceId);
        swipe.addAction(finger.createPointerMove(
                Duration.ofMillis(0),
                PointerInput.Origin.viewport(),
                start.getX(), start.getY()
        ));
        swipe.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        swipe.addAction(finger.createPointerMove(
                Duration.ofMillis(1000),
                PointerInput.Origin.viewport(),
                end.getX(), end.getY()
        ));
        swipe.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));

        driver().perform(Arrays.asList(swipe));
    }

    // For readability, drag uses same mechanics as swipe
    private void performDrag(PointerInput finger, Point start, Point end, int sequenceId) {
        performSwipe(finger, start, end, sequenceId);
    }

    // ============================================================
    // Scenario 1: Swipe left and right
    // ============================================================

    @Given("Go to the main screen.")
    public void go_to_the_main_screen() {
        WebElement homeTab = appwait().until(
                ExpectedConditions.visibilityOfElementLocated(
                        AppiumBy.accessibilityId("Home")
                )
        );
        Assert.assertTrue(homeTab.isDisplayed(), "Home tab should be visible on main screen.");
    }

    @When("Click on the Swipe option present at the bottom.")
    public void click_on_the_swipe_option_present_at_the_bottom() {
        WebElement swipeTab = appwait().until(
                ExpectedConditions.elementToBeClickable(
                        AppiumBy.accessibilityId("Swipe")
                )
        );
        swipeTab.click();
        sleep(2000);
    }

    @When("Perform swipe left")
    public void perform_swipe_left() {
        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");

        // Use one pair of coordinates, repeat 6 times with 2s gap
        Point start = new Point(779, 1339);
        Point end   = new Point(230, 1339);

        for (int i = 1; i <= 5; i++) {
            performSwipe(finger, start, end, i);
            sleep(2000); // 2-second gap
        }
    }

    @When("Perform swipe right")
    public void perform_swipe_right() {
        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");

        // Use one pair of coordinates, repeat 6 times with 2s gap
        Point start = new Point(263, 1331);
        Point end   = new Point(815, 1336);

        for (int i = 6; i <= 10; i++) {
            performSwipe(finger, start, end, i);
            sleep(2000); // 2-second gap
        }
    }

    @Then("Users should be able to swipe left and swipe right on the application.")
    public void users_should_be_able_to_swipe_left_and_swipe_right_on_the_application() {
        WebElement homeTab = appwait().until(
                ExpectedConditions.visibilityOfElementLocated(
                        AppiumBy.accessibilityId("Home")
                )
        );
        Assert.assertTrue(homeTab.isDisplayed(),
                "Home tab should be visible after swipe interactions.");
        homeTab.click(); // go back to Home

        // Terminate Native Demo app at end of Scenario 1
        driver().terminateApp("com.wdiodemoapp");
    }

    // ============================================================
    // Scenario 2: Drag-and-drop puzzle
    // ============================================================

    @When("Click on the Drag option present at the bottom.")
    public void click_on_the_drag_option_present_at_the_bottom() {
        WebElement dragTab = appwait().until(
                ExpectedConditions.elementToBeClickable(
                        AppiumBy.accessibilityId("Drag")
                )
        );
        dragTab.click();
        sleep(2000);
    }

    @When("Complete the picture by dragging and dropping the parts.")
    public void complete_the_picture_by_dragging_and_dropping_the_parts() {

        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");

        // Top row pieces
        performDrag(finger, new Point(193, 1586), new Point(297, 846), 1);
        sleep(1000);
        performDrag(finger, new Point(387, 1586), new Point(723, 1056), 2);
        sleep(1000);
        performDrag(finger, new Point(527, 1563), new Point(742, 614), 3);
        sleep(1000);
        performDrag(finger, new Point(698, 1580), new Point(563, 616), 4);
        sleep(1000);
        performDrag(finger, new Point(891, 1577), new Point(569, 1051), 5);
        sleep(1000);

        // Bottom row pieces
        performDrag(finger, new Point(283, 1729), new Point(754, 826), 6);
        sleep(1000);
        performDrag(finger, new Point(445, 1779), new Point(515, 829), 7);
        sleep(1000);
        performDrag(finger, new Point(644, 1751), new Point(367, 625), 8);
        sleep(1000);
        performDrag(finger, new Point(838, 1748), new Point(336, 1087), 9);
        sleep(1500); // small extra wait before assertions
    }

    @Then("The picture should be completed successfully.")
    public void the_picture_should_be_completed_successfully() {

        // Verify "Congratulations"
        WebElement congratsTitle = appwait().until(
                ExpectedConditions.visibilityOfElementLocated(
                        AppiumBy.xpath("//android.widget.TextView[@text='Congratulations']")
                )
        );
        Assert.assertEquals(congratsTitle.getText().trim(), "Congratulations");

        // Verify detailed message
        WebElement congratsBody = appwait().until(
                ExpectedConditions.visibilityOfElementLocated(
                        AppiumBy.xpath("//android.widget.TextView[@text='You made it, click retry if you want to try it again.']")
                )
        );
        Assert.assertEquals(
                congratsBody.getText().trim(),
                "You made it, click retry if you want to try it again."
        );

        // Terminate app at end of Scenario 2 as well
        driver().terminateApp("com.wdiodemoapp");
    }
}
