package tests;

import base.BaseTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pages.LoginPage;
import pages.TransactionsPage;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Moving between the views and leaving the application. */
public class NavigationTest extends BaseTest {

    @Test
    @DisplayName("Switching between the dashboard and the history keeps the session")
    public void switchViewsTest() {
        loginAsCustomer();

        TransactionsPage transactions = dashboardPage.openTransactions();
        assertTrue(transactions.isVisible(), "History view should be visible");
        assertFalse(dashboardPage.isVisible(), "Dashboard should be hidden");

        dashboardPage.openDashboard();
        assertTrue(dashboardPage.isVisible(), "Dashboard should be visible again");
        assertTrue(dashboardPage.getBalanceText().contains("EGP"));
    }

    @Test
    @DisplayName("Logout returns to the login page")
    public void logoutTest() {
        loginAsCustomer();

        LoginPage back = dashboardPage.logout();

        assertTrue(back.isVisible(), "Login form should be visible after logout");
        assertFalse(dashboardPage.isLoaded(), "Dashboard must be closed after logout");
    }

    @Test
    @DisplayName("After logout the next user starts from the initial data")
    public void logoutResetsTheSessionTest() {
        loginAsCustomer();
        dashboardPage.deposit("250");
        assertTrue(dashboardPage.waitForBalance(750.00));

        dashboardPage.logout();
        loginAsCustomer();

        assertTrue(dashboardPage.waitForBalance(500.00),
                "A reload restarts the mock data, so the balance is 500.00 again");
    }
}
