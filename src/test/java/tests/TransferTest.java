package tests;

import base.BaseTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The transfer form: positive case and the two negative cases the mock backend defines. */
public class TransferTest extends BaseTest {

    @BeforeEach
    public void loginFirst() {
        loginAsCustomer();
    }

    @Test
    @DisplayName("Transfer to an existing account succeeds")
    public void transferToExistingAccountTest() {
        dashboardPage.transfer("1002", "100");

        dashboardPage.waitForMessage("Done");
        assertTrue(dashboardPage.waitForBalance(400.00), "Sender balance should become 400.00");
    }

    @Test
    @DisplayName("Transfer to an unknown account shows an error")
    public void transferToUnknownAccountTest() {
        dashboardPage.transfer("9999", "50");

        dashboardPage.waitForMessage("Account does not exist");
        assertTrue(dashboardPage.isMessageAnError());
        assertEquals(500.00, dashboardPage.getBalanceAmount(), 0.001);
    }

    @Test
    @DisplayName("Transfer of more than the balance shows an error")
    public void transferMoreThanBalanceTest() {
        dashboardPage.transfer("1002", "100000");

        dashboardPage.waitForMessage("Insufficient balance");
        assertTrue(dashboardPage.isMessageAnError());
        assertEquals(500.00, dashboardPage.getBalanceAmount(), 0.001);
    }
}
