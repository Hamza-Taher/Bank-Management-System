
import error.banksystem.exceptions.InvalidAmountException;
import error.banksystem.models.Account;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author Infotech
 */
public class AccountTest {
     @Test
    public void depositValidAmountTest() {
        // Arrange
        Account acc = new Account(1L, "ACC-101", 500.0, null) {
            @Override
            public void withdraw(double amount) {
            }
        };

        // Act
        acc.deposit(250.0);

        // Assert
        assertEquals(750.0, acc.getBalance(), 0.001);
    }

    @Test
    public void depositNegativeTest() {
        // Arrange
        Account acc = new Account(1L, "ACC-101", 500.0, null) {
            @Override
            public void withdraw(double amount) {
            }
        };

        // Act & Assert
        assertThrows(InvalidAmountException.class, () -> acc.deposit(-100.0));
        assertEquals(500.0, acc.getBalance(), 0.001);
    }

    @Test
    public void depositZeroTest() {
        // Arrange
        Account acc = new Account(1L, "ACC-101", 500.0, null) {
            @Override
            public void withdraw(double amount) {
            }
        };

        // Act & Assert
        assertThrows(InvalidAmountException.class, () -> acc.deposit(0.0));
        assertEquals(500.0, acc.getBalance(), 0.001);
    }

    @Test
    public void multipleDepositsTest() {
        // Arrange
        Account acc = new Account(1L, "ACC-101", 200.0, null) {
            @Override
            public void withdraw(double amount) {
            }
        };

        // Act
        acc.deposit(100.5);
        acc.deposit(49.5);

        // Assert
        assertEquals(350.0, acc.getBalance(), 0.001);
    }
}
