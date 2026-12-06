package tests;

import base.BaseTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pages.TransactionsPage;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The transaction history table. */
public class TransactionsTest extends BaseTest {

    @BeforeEach
    public void loginFirst() {
        loginAsCustomer();
    }

    @Test
    @DisplayName("History is empty before any operation")
    public void emptyHistoryTest() {
        TransactionsPage transactions = dashboardPage.openTransactions();

        assertTrue(transactions.isEmptyMessageShown());
        assertEquals("No transactions yet", transactions.getEmptyMessage());
        assertEquals(1, transactions.getRowCount(), "Only the 'no transactions' row is shown");
    }

    @Test
    @DisplayName("A deposit is listed in the history")
    public void depositAppearsInHistoryTest() {
        dashboardPage.deposit("150");
        assertTrue(dashboardPage.waitForBalance(650.00));

        TransactionsPage transactions = dashboardPage.openTransactions();
        List<String> rows = transactions.getRows();

        assertEquals(1, rows.size());
        assertTrue(rows.get(0).contains("DEPOSIT"), "Row should say DEPOSIT: " + rows.get(0));
        assertTrue(rows.get(0).contains("150.00"), "Row should show the amount: " + rows.get(0));
    }

    @Test
    @DisplayName("A transfer is listed in the history")
    public void transferAppearsInHistoryTest() {
        dashboardPage.transfer("1002", "50");
        assertTrue(dashboardPage.waitForBalance(450.00));

        TransactionsPage transactions = dashboardPage.openTransactions();
        List<String> rows = transactions.getRows();

        assertEquals(1, rows.size());
        assertTrue(rows.get(0).contains("TRANSFER to 1002"), "Row should name the receiver: " + rows.get(0));
    }

    @Test
    @DisplayName("Every operation adds one row")
    public void multipleOperationsTest() {
        dashboardPage.deposit("100");
        assertTrue(dashboardPage.waitForBalance(600.00));
        dashboardPage.withdraw("50");
        assertTrue(dashboardPage.waitForBalance(550.00));

        TransactionsPage transactions = dashboardPage.openTransactions();

        assertEquals(2, transactions.getRowCount());
    }
}
