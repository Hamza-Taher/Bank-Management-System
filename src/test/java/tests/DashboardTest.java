package tests;

import base.BaseTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The account card and the deposit / withdraw forms.
 * Every test starts from a fresh page load, so the mock data starts at 500.00 EGP again.
 */
public class DashboardTest extends BaseTest {

    @BeforeEach
    public void loginFirst() {
        loginAsCustomer();
    }

    @Test
    @DisplayName("Account card shows the account number and the balance in EGP")
    public void accountCardTest() {
        assertEquals("1001", dashboardPage.getAccountNumber());
        assertEquals("500.00 EGP", dashboardPage.getBalanceText());
    }

    @Test
    @DisplayName("Deposit increases the balance and shows a success message")
    public void depositTest() {
        dashboardPage.deposit("250");

        dashboardPage.waitForMessage("Done");
        assertTrue(dashboardPage.waitForBalance(750.00), "Balance should become 750.00");
        assertEquals(750.00, dashboardPage.getBalanceAmount(), 0.001);
        assertFalse(dashboardPage.isMessageAnError(), "Success message should not be styled as an error");
    }

    @Test
    @DisplayName("Withdraw decreases the balance")
    public void withdrawTest() {
        dashboardPage.withdraw("100");

        dashboardPage.waitForMessage("Done");
        assertTrue(dashboardPage.waitForBalance(400.00), "Balance should become 400.00");
    }

    @Test
    @DisplayName("Withdrawing more than the balance shows an error and keeps the balance")
    public void withdrawMoreThanBalanceTest() {
        dashboardPage.withdraw("5000");

        dashboardPage.waitForMessage("Insufficient balance");
        assertTrue(dashboardPage.isMessageAnError(), "Message should be styled as an error");
        assertEquals(500.00, dashboardPage.getBalanceAmount(), 0.001);
    }

    @Test
    @DisplayName("Deposit below the minimum amount is blocked by the form")
    public void depositBelowMinimumTest() {
        dashboardPage.deposit("0.5");

        assertFalse(dashboardPage.isMessageVisible(), "The browser blocks a value below min=1");
        assertEquals(500.00, dashboardPage.getBalanceAmount(), 0.001);
    }

    @Test
    @DisplayName("Deposit without an amount is blocked by the form")
    public void depositWithoutAmountTest() {
        dashboardPage.submitDepositWithoutAmount();

        assertFalse(dashboardPage.isMessageVisible(), "Nothing should be sent to the API");
        assertEquals(500.00, dashboardPage.getBalanceAmount(), 0.001);
    }
}
