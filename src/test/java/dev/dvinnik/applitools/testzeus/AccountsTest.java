package dev.dvinnik.applitools.testzeus;

import dev.dvinnik.applitools.testzeus.base.BaseTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

import static org.junit.jupiter.api.Assertions.assertTrue;

@EnabledIfEnvironmentVariable(named = "RUN_SALESFORCE", matches = "true")
class AccountsTest extends BaseTest {
    @Test
    void findTestAccount() throws Exception {
        assertTrue(openTestAccount().isDisplayed(), "The account owner label should be visible");
    }
}
