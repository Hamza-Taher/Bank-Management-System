package tests;

import base.BaseTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Phase 3: data-driven testing of the money operations.
 * Amounts and expected results live in src/test/resources/testdata/transaction-data.csv.
 */
public class DataDrivenTransactionTest extends BaseTest {

    @BeforeEach
    public void loginFirst() {
        loginAsCustomer();
    }

    @ParameterizedTest(name = "{0} {1} -> balance {2} ({3})")
    @DisplayName("Balance after the operation matches the CSV row")
    @CsvFileSource(resources = "/testdata/transaction-data.csv", numLinesToSkip = 1)
    public void balanceAfterOperationTest(String action, String amount,
                                          double expectedBalance, String expectedMessage) {
        if ("deposit".equalsIgnoreCase(action)) {
            dashboardPage.deposit(amount);
        } else {
            dashboardPage.withdraw(amount);
        }

        dashboardPage.waitForMessage(expectedMessage);
        assertTrue(dashboardPage.waitForBalance(expectedBalance),
                "Expected balance " + expectedBalance + " but was " + dashboardPage.getBalanceText());
        assertEquals(expectedBalance, dashboardPage.getBalanceAmount(), 0.005);
    }
}
