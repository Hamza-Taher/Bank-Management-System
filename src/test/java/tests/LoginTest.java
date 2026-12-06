package tests;

import base.BaseTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Phase 3: positive and negative login testing.
 * Demo users come from frontend-Bank/api.js (mock backend).
 */
public class LoginTest extends BaseTest {

    @Test
    @DisplayName("Customer logs in and sees his own account and balance")
    public void customerLoginTest() {
        loginPage.open(appUrl);
        loginPage.login(customerUser, customerPass);

        dashboardPage.waitUntilLoaded();

        assertTrue(dashboardPage.isLoaded(), "Dashboard should be visible after login");
        assertFalse(loginPage.isVisible(), "Login form should be hidden after login");
        assertEquals("1001", dashboardPage.getAccountNumber());
        assertEquals(500.00, dashboardPage.getBalanceAmount(), 0.001);
        assertTrue(dashboardPage.getBalanceText().contains("EGP"));
    }

    @Test
    @DisplayName("Admin logs in and gets the All Accounts tab")
    public void adminLoginTest() {
        loginPage.open(appUrl);
        loginPage.login(adminUser, adminPass);

        dashboardPage.waitUntilLoaded();

        assertEquals("1000", dashboardPage.getAccountNumber());
        assertEquals(0.00, dashboardPage.getBalanceAmount(), 0.001);
        assertTrue(dashboardPage.isAccountsTabVisible(), "Admin should see the All Accounts tab");
    }

    @Test
    @DisplayName("Wrong password shows an error and keeps the user on the login page")
    public void wrongPasswordTest() {
        loginPage.open(appUrl);
        loginPage.login(customerUser, "0000");

        assertEquals("Wrong username or password", loginPage.waitForErrorMessage());
        assertFalse(dashboardPage.isLoaded(), "Dashboard must not open with a wrong password");
        assertTrue(loginPage.isVisible());
    }

    @Test
    @DisplayName("Unknown username shows the same error message")
    public void unknownUserTest() {
        loginPage.open(appUrl);
        loginPage.login("nobody", customerPass);

        assertEquals("Wrong username or password", loginPage.waitForErrorMessage());
        assertFalse(dashboardPage.isLoaded());
    }

    @Test
    @DisplayName("Empty username and password are blocked by the form itself")
    public void emptyCredentialsTest() {
        loginPage.open(appUrl);
        loginPage.clickLogin();

        assertTrue(loginPage.isFormVisible(), "Login form should stay visible");
        assertEquals("", loginPage.getErrorMessage(), "No error text: the browser blocks the submit");
        assertFalse(dashboardPage.isLoaded());
    }

    @Test
    @DisplayName("Login form is built correctly (required fields, masked password, demo hint)")
    public void loginFormStructureTest() {
        loginPage.open(appUrl);

        assertTrue(loginPage.areFieldsRequired(), "Username and password should be required");
        assertEquals("password", loginPage.getPasswordFieldType(), "Password must be masked");
        assertTrue(loginPage.getDemoHint().contains("ammar"), "Demo credentials hint should be shown");
    }
}
