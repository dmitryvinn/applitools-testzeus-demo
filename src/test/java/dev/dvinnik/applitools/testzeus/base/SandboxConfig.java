package dev.dvinnik.applitools.testzeus.base;

import java.net.URI;
import java.util.Map;

/** Validate the destination before starting Chrome or sending credentials. */
final class SandboxConfig {
    final String origin;
    private final Map<String, String> values;

    SandboxConfig(Map<String, String> env) {
        values = env;
        origin = validateOrigin(required("SF_HOME_URL"));
        for (String key : new String[]{"SF_USERNAME", "SF_PASSWORD", "SF_SECURITY_TOKEN",
                "SF_CONSUMER_KEY", "SF_CONSUMER_SECRET"}) {
            required(key);
        }
    }

    String required(String key) {
        String value = values.get(key);
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Missing environment variable: " + key);
        }
        return value;
    }

    private static String validateOrigin(String value) {
        URI uri;
        try {
            uri = URI.create(value);
        } catch (IllegalArgumentException ignored) {
            throw invalidOrigin();
        }
        String host = uri.getHost();
        if (host == null || !host.endsWith(".sandbox.my.salesforce.com") ||
                !(value.equals("https://" + host) || value.equals("https://" + host + "/"))) {
            throw invalidOrigin();
        }
        return "https://" + host;
    }

    private static IllegalArgumentException invalidOrigin() {
        return new IllegalArgumentException("SF_HOME_URL must be an HTTPS Salesforce sandbox My Domain origin");
    }
}
