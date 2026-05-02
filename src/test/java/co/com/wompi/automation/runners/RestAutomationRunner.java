package co.com.wompi.automation.runners;

import io.cucumber.junit.CucumberOptions;
import net.serenitybdd.cucumber.CucumberWithSerenity;
import org.junit.runner.RunWith;

@RunWith(CucumberWithSerenity.class)
@CucumberOptions(
    features = "src/test/resources/features",
    glue = "co.com.wompi.automation.steps",
    snippets = CucumberOptions.SnippetType.CAMELCASE,
    tags = "@HappyPath and @PSE",
    plugin = {"pretty"}
)
public class RestAutomationRunner {
}
