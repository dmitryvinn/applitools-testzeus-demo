package dev.dvinnik.applitools.testzeus;

import com.applitools.eyes.selenium.BrowserType;
import com.applitools.eyes.selenium.Configuration;
import com.applitools.eyes.selenium.Eyes;
import com.applitools.eyes.selenium.fluent.Target;
import com.applitools.eyes.visualgrid.services.RunnerOptions;
import com.applitools.eyes.visualgrid.services.VisualGridRunner;
import dev.dvinnik.applitools.testzeus.base.BaseTest;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

@EnabledIfEnvironmentVariable(named = "RUN_SALESFORCE", matches = "true")
@EnabledIfEnvironmentVariable(named = "RUN_VISUAL", matches = "true")
class AccountsApplitoolsTest extends BaseTest {
    @BeforeAll
    static void requireApiKey() {
        String key = System.getenv("APPLITOOLS_API_KEY");
        if (key == null || key.isBlank()) {
            throw new IllegalArgumentException("Missing environment variable: APPLITOOLS_API_KEY");
        }
    }

    @Test
    void findTestAccount() throws Exception {
        // Do not capture the login screen or send a snapshot before navigation succeeds.
        openTestAccount();
        VisualGridRunner runner = new VisualGridRunner(new RunnerOptions().testConcurrency(1));
        Configuration config = new Configuration();
        config.setApiKey(System.getenv("APPLITOOLS_API_KEY"));
        config.addBrowser(1024, 768, BrowserType.CHROME);
        Eyes eyes = new Eyes(runner);
        eyes.setConfiguration(config);
        try {
            eyes.open(driver, "TestZeus Demo", "findTestAccount()");
            eyes.check(Target.window().fully().withName("Test Account").layout());
            eyes.closeAsync();
        } finally {
            eyes.abortIfNotClosed();
            runner.getAllTestResults(true);
        }
    }
}
