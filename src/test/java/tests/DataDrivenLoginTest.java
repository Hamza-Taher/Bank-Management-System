package tests;

import base.BaseTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Phase 3: data-driven testing.
 * The cases live in src/test/resources/testdata/login-data.csv, so a new user
 * is a new line in a CSV file, not a new test method.
 */
public class DataDrivenLoginTest extends BaseTest {

    @ParameterizedTest(name = "login as {0}/{1} -> shouldLogin={2}")
    @DisplayName("Login behaves as the CSV row says")
    @CsvFileSource(resources = "/testdata/login-data.csv", numLinesToSkip = 1)
    public void loginFromCsvTest(String username, String password, boolean shouldLogin) {
        loginPage.open(appUrl);
        loginPage.login(username, password);

        if (shouldLogin) {
            dashboardPage.waitUntilLoaded();
            assertTrue(dashboardPage.isLoaded(), "Dashboard should open for " + username);
        } else {
            assertFalse(dashboardPage.isLoaded(), "Dashboard must stay closed for " + username);
            assertEquals("Wrong username or password", loginPage.waitForErrorMessage());
        }
    }
}
