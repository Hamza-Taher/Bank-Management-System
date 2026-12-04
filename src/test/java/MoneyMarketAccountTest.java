
import error.banksystem.models.MoneyMarketAccount;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;
import error.banksystem.exceptions.InvalidAmountException;
import error.banksystem.exceptions.BelowMinimumBalanceException;
/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author Infotech
 */
public class MoneyMarketAccountTest {
        @Test
    public void withdrawValidAmountTest() {
        // Arrange
        MoneyMarketAccount acc = new MoneyMarketAccount(1L, "MMA-101", 2000.0, null, 500.0);

        // Act
        acc.withdraw(700.0);

        // Assert
        assertEquals(1300.0, acc.getBalance(), 0.001);
    }

    @Test
    public void withdrawLeavingExactMinimumBalanceTest() {
        // Arrange
        MoneyMarketAccount acc = new MoneyMarketAccount(1L, "MMA-101", 2000.0, null, 500.0);

        // Act
        acc.withdraw(1500.0);

        // Assert
        assertEquals(500.0, acc.getBalance(), 0.001);
    }

    @Test
    public void withdrawNegativeOrZeroTest() {
        // Arrange
        MoneyMarketAccount acc = new MoneyMarketAccount(1L, "MMA-101", 2000.0, null, 500.0);

        // Act

        // Assert
        assertThrows(InvalidAmountException.class, () -> acc.withdraw(0.0));
        assertThrows(InvalidAmountException.class, () -> acc.withdraw(-100.0));
        assertEquals(2000.0, acc.getBalance(), 0.001);
    }

    @Test
    public void withdrawBelowMinimumBalanceTest() {
        // Arrange
        MoneyMarketAccount acc = new MoneyMarketAccount(1L, "MMA-101", 2000.0, null, 500.0);

        // Act

        // Assert
        assertThrows(BelowMinimumBalanceException.class, () -> acc.withdraw(1501.0));
        assertEquals(2000.0, acc.getBalance(), 0.001);
    }
}
