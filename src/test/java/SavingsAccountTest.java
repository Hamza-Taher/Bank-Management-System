
import error.banksystem.models.SavingsAccount;
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;
import error.banksystem.exceptions.InvalidAmountException;
import static org.junit.jupiter.api.Assertions.assertThrows;
import error.banksystem.exceptions.InsufficientFundsException;
/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author Infotech
 */
public class SavingsAccountTest {
    
    @Test
    public void withdrawValidAmountTest() {
        // Arrange
        SavingsAccount acc = new SavingsAccount(1L, "SAV-101", 1500.0, null, 0.05, 3);

        // Act
        acc.withdraw(500.0);

        // Assert
        assertEquals(1000.0, acc.getBalance(), 0.001);
    }

    @Test
    public void withdrawFullBalanceTest() {
        // Arrange
        SavingsAccount acc = new SavingsAccount(1L, "SAV-101", 1500.0, null, 0.05, 3);

        // Act
        acc.withdraw(1500.0);

        // Assert
        assertEquals(0.0, acc.getBalance(), 0.001);
    }

    @Test
    public void withdrawNegativeOrZeroTest() {
        // Arrange
        SavingsAccount acc = new SavingsAccount(1L, "SAV-101", 1500.0, null, 0.05, 3);

        // Act

        // Assert
        assertThrows(InvalidAmountException.class, () -> acc.withdraw(0.0));
        assertThrows(InvalidAmountException.class, () -> acc.withdraw(-200.0));
        assertEquals(1500.0, acc.getBalance(), 0.001);
    }

    @Test
    public void withdrawMoreThanBalanceTest() {
        // Arrange
        SavingsAccount acc = new SavingsAccount(1L, "SAV-101", 1500.0, null, 0.05, 3);

        // Act

        // Assert
        assertThrows(InsufficientFundsException.class, () -> acc.withdraw(1600.0));
        assertEquals(1500.0, acc.getBalance(), 0.001);
    }
}
