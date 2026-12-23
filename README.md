# Testing Salesforce accounts with TestZeus and Applitools

Compare two checks on the same Salesforce account. A functional test asks **“Can I see the account owner?”** A visual test asks **“Has the layout changed?”** Both use the same navigation code, so you can compare the assertions directly.

[Original walkthrough](https://dvinnik.dev/articles/2023/lightning-fast-testing-for-salesforce-with-applitools-and-testzeus/) · [Functional test](src/test/java/dev/dvinnik/applitools/testzeus/AccountsTest.java) · [Visual test](src/test/java/dev/dvinnik/applitools/testzeus/AccountsApplitoolsTest.java)

## Start without a Salesforce account

Use JDK 17 and Maven 3.9. From the repository root, with the integration flags unset:

```sh
mvn clean test
```

The first run downloads dependencies. Maven compiles both browser examples and runs [configuration tests](src/test/java/dev/dvinnik/applitools/testzeus/base/SandboxConfigTest.java) using synthetic values. **Two skipped tests are expected.** This path does not launch Chrome, log in, or send screenshots. A green build does not establish that your Salesforce UI matches the historical selectors.

## Optional: run in a disposable sandbox

This is a companion to a 2023 tutorial, not a production authentication template. The original TestZeus SDK uses a legacy OAuth username/password flow and interactive browser login. If your policies disallow either, keep the integration tests disabled. Do not turn off MFA or relax org policy to run a demo.

1. Use a dedicated, approved test org with Chrome installed. Create a synthetic account named `Test Account` and make it visible in the English-language Accounts list. Do not use customer records.
2. Supply these environment variables to the local test process through your secret manager or private IDE run configuration. The old `config.properties` file is no longer read. Do not commit credentials, screenshots, or test logs.

| Variable | Purpose |
| --- | --- |
| `SF_HOME_URL` | Sandbox origin, e.g. `https://demo--qa.sandbox.my.salesforce.com` (no login path) |
| `SF_USERNAME`, `SF_PASSWORD` | Dedicated sandbox user |
| `SF_SECURITY_TOKEN` | Sandbox user’s Salesforce security token |
| `SF_CONSUMER_KEY`, `SF_CONSUMER_SECRET` | Approved test connected app |
| `APPLITOOLS_API_KEY` | Only for the optional visual test |

3. Run the functional check first. The examples use POSIX shell syntax; in an IDE set the same flags for that test only.

```sh
RUN_SALESFORCE=true mvn -Dtest=AccountsTest test
```

4. Only if approved to transmit the sandbox page to Applitools, run the visual check. It can consume cloud credits. Review the first baseline before relying on comparisons.

```sh
RUN_SALESFORCE=true RUN_VISUAL=true mvn -Dtest=AccountsApplitoolsTest test
```

## Reading the results

- **Missing variable or invalid URL:** [SandboxConfig](src/test/java/dev/dvinnik/applitools/testzeus/base/SandboxConfig.java) checks the configuration before starting a session. Production domains and non-HTTPS URLs are rejected.
- **Account not found:** check the list view, record name, locale, and your sandbox permissions. The shared [navigation helper](src/test/java/dev/dvinnik/applitools/testzeus/base/BaseTest.java) is the one place to update selectors if the UI changes.
- **Layout mismatch:** inspect the Applitools result. The example uses layout matching, not a guarantee that field values are correct. Keep functional assertions for data that matters.
