package dev.dvinnik.applitools.testzeus.base;

import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.*;

class SandboxConfigTest {
    private static final String ORIGIN = "https://demo--qa.sandbox.my.salesforce.com";
    private final Map<String, String> env = new HashMap<>(Map.of(
            "SF_HOME_URL", ORIGIN + "/", "SF_USERNAME", "example", "SF_PASSWORD", "dummy",
            "SF_SECURITY_TOKEN", "token", "SF_CONSUMER_KEY", "key", "SF_CONSUMER_SECRET", "secret"));

    @Test
    void normalizesTrailingSlashWithoutNeedingEyes() {
        assertEquals(ORIGIN, new SandboxConfig(env).origin);
    }

    @ParameterizedTest
    @ValueSource(strings = {"SF_HOME_URL", "SF_USERNAME", "SF_PASSWORD", "SF_SECURITY_TOKEN",
            "SF_CONSUMER_KEY", "SF_CONSUMER_SECRET"})
    void namesMissingVariableWithoutPrintingCredentials(String key) {
        env.put(key, " ");
        var error = assertThrows(IllegalArgumentException.class, () -> new SandboxConfig(env));
        assertEquals("Missing environment variable: " + key, error.getMessage());
        env.remove(key);
        assertThrows(IllegalArgumentException.class, () -> new SandboxConfig(env));
    }

    @ParameterizedTest
    @ValueSource(strings = {"http://demo--qa.sandbox.my.salesforce.com", "https://demo.my.salesforce.com",
            ORIGIN + ".example.org", ORIGIN + "/login", ORIGIN + "?query", ORIGIN + ":8443",
            "https://user@demo--qa.sandbox.my.salesforce.com", "not a URL"})
    void rejectsAnythingButAnHttpsSandboxOrigin(String url) {
        env.put("SF_HOME_URL", url);
        assertThrows(IllegalArgumentException.class, () -> new SandboxConfig(env));
    }
}
