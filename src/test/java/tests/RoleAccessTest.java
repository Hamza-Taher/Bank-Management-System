package tests;

import base.BaseTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pages.AccountsPage;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The All Accounts view is for the ADMIN role only. */
public class RoleAccessTest extends BaseTest {

    @Test
    @DisplayName("Admin can open All Accounts and sees every account")
    public void adminSeesAllAccountsTest() {
        loginAsAdmin();
        assertTrue(dashboardPage.isAccountsTabVisible(), "Admin should see the tab");

        AccountsPage accounts = dashboardPage.openAccounts();
        List<String> rows = accounts.getRows();

        assertEquals(3, rows.size(), "The mock backend has three accounts");
        assertTrue(rows.get(0).contains("1000"), rows.get(0));
        assertTrue(rows.get(1).contains("1001"), rows.get(1));
        assertTrue(rows.get(2).contains("1002"), rows.get(2));
        assertTrue(rows.get(0).contains("EGP"), "Balances should be formatted in EGP");
    }

    @Test
    @DisplayName("Customer does not get the All Accounts tab")
    public void customerHasNoAccountsTabTest() {
        loginAsCustomer();

        assertFalse(dashboardPage.isAccountsTabVisible(), "Customer must not see the admin tab");
    }
}
