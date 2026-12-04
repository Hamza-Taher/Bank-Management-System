
import error.banksystem.exceptions.InvalidAmountException;
import error.banksystem.exceptions.OverdraftLimitExceededException;
import error.banksystem.models.CheckingAccount;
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
public class CheckingAccountTest {
     @Test
    public void withdrawValidAmountTest() {
        // Arrange
        CheckingAccount acc = new CheckingAccount(1L, "CHK-101", 1000.0, null, 200.0);

        // Act
        acc.withdraw(400.0);

        // Assert
        assertEquals(600.0, acc.getBalance(), 0.001);
    }

    @Test
    public void withdrawNegativeAmountTest() {
        // Arrange
        CheckingAccount acc = new CheckingAccount(1L, "CHK-101", 1000.0, null, 300.0);

        // Act

        // Assert
        assertThrows(InvalidAmountException.class, () -> acc.withdraw(-50.0));
        assertEquals(1000.0, acc.getBalance(), 0.001);
    }

    @Test
    public void withdrawMoreThanBalanceTest() {
        // Arrange
        CheckingAccount acc = new CheckingAccount(1L, "CHK-101", 300.0, null, 100.0);

        // Act

        // Assert
        assertThrows(OverdraftLimitExceededException.class, () -> acc.withdraw(500.0));
        assertEquals(300.0, acc.getBalance(), 0.001);
    }
}
