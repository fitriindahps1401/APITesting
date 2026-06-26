package cucumber.runner;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;
import org.testng.annotations.DataProvider;

@CucumberOptions(
        // 1. Menyambungkan ke SPECIFIC file fitur (Paling Aman)
        features = "src/test/java/cucumber/features/WEBBibit.feature",

        // ATAU menyambungkan ke seluruh FOLDER fitur:
        // features = "src/test/resources/features",

        // 2. Menyambungkan ke folder langkah/step definitions kamu
        glue = "cucumber.steps",

        plugin = {
                "pretty",
                "html:target/cucumber-reports/web-report.html"
        },
        monochrome = true
)
public class CucumberRunnerWeb extends AbstractTestNGCucumberTests {

}
