
import error.banksystem.exceptions.EarlyWithdrawalException;
import error.banksystem.exceptions.InsufficientFundsException;
import error.banksystem.exceptions.InvalidAmountException;
import error.banksystem.models.CertificateOfDepositAccount;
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
public class CertificateOfDepositAccountTest {
     @Test
    public void withdrawInvalidAmountTest() {
        // Arrange
        CertificateOfDepositAccount cd = new CertificateOfDepositAccount(
                1L, "CD-101", 5000.0, null, 0.10, 12, 0.02
        );

        // Act

        // Assert
        assertThrows(InvalidAmountException.class, () -> cd.withdraw(0.0));
        assertThrows(InvalidAmountException.class, () -> cd.withdraw(-100.0));
        assertEquals(5000.0, cd.getBalance(), 0.001);
    }

    @Test
    public void withdrawEarlyWithdrawalTest() {
        // Arrange
        CertificateOfDepositAccount cd = new CertificateOfDepositAccount(
                1L, "CD-101", 5000.0, null, 0.10, 12, 0.02
        );

        // Act

        // Assert
        assertThrows(EarlyWithdrawalException.class, () -> cd.withdraw(1000.0));
        assertEquals(5000.0, cd.getBalance(), 0.001);
    }

    @Test
    public void withdrawZeroTermValidAndInsufficientTest() {
        // Arrange
        CertificateOfDepositAccount cd = new CertificateOfDepositAccount(
                1L, "CD-101", 5000.0, null, 0.10, 0, 0.02
        );

        // Act
        cd.withdraw(2000.0);

        // Assert
        assertThrows(InsufficientFundsException.class, () -> cd.withdraw(6000.0));
        assertEquals(3000.0, cd.getBalance(), 0.001);
    }

    @Test
    public void calculateMaturityAmountTest() {
        // Arrange
        CertificateOfDepositAccount cd = new CertificateOfDepositAccount(
                1L, "CD-101", 10000.0, null, 0.12, 12, 0.02
        );

        // Act
        double maturityAmount = cd.calculateMaturityAmount();

        // Assert
        // 10000 + (10000 * 0.12 * (12 / 12)) = 11200.0
        assertEquals(11200.0, maturityAmount, 0.001);
    }
}
