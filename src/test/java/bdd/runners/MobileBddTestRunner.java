package bdd.runners;
import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;

@CucumberOptions(
        features = "src/test/resources/features",
        glue = {"bdd.steps", "bdd.hooks"},
        plugin = {
                "pretty",
                "html:target/cucumber-report.html",
                "summary"
        }
)

public class MobileBddTestRunner extends AbstractTestNGCucumberTests {
    // no code needed – TestNG + Cucumber handle everything
}
