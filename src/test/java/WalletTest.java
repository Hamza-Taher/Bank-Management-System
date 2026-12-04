
import error.banksystem.exceptions.InsufficientFundsException;
import error.banksystem.exceptions.InvalidAmountException;
import error.banksystem.models.Wallet;
import error.banksystem.models.WalletStatus;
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
public class WalletTest {
    @Test
    public void initialStatusIsActiveTest() {
        // Arrange
        Wallet wallet = new Wallet(1L, null, 500.0);

        // Act

        // Assert
        assertEquals(WalletStatus.ACTIVE, wallet.getStatus());
        assertEquals(500.0, wallet.getBalance(), 0.001);
    }

    @Test
    public void depositValidAmountTest() {
        // Arrange
        Wallet wallet = new Wallet(1L, null, 500.0);

        // Act
        wallet.deposit(250.0);

        // Assert
        assertEquals(750.0, wallet.getBalance(), 0.001);
    }

    @Test
    public void depositInvalidAmountTest() {
        // Arrange
        Wallet wallet = new Wallet(1L, null, 500.0);

        // Act

        // Assert
        assertThrows(InvalidAmountException.class, () -> wallet.deposit(0.0));
        assertThrows(InvalidAmountException.class, () -> wallet.deposit(-50.0));
        assertEquals(500.0, wallet.getBalance(), 0.001);
    }

    @Test
    public void withdrawValidAmountTest() {
        // Arrange
        Wallet wallet = new Wallet(1L, null, 500.0);

        // Act
        wallet.withdraw(200.0);

        // Assert
        assertEquals(300.0, wallet.getBalance(), 0.001);
    }

    @Test
    public void withdrawInvalidOrInsufficientTest() {
        // Arrange
        Wallet wallet = new Wallet(1L, null, 500.0);

        // Act

        // Assert
        assertThrows(InvalidAmountException.class, () -> wallet.withdraw(-10.0));
        assertThrows(InsufficientFundsException.class, () -> wallet.withdraw(600.0));
        assertEquals(500.0, wallet.getBalance(), 0.001);
    }

    @Test
    public void freezeAndActivateWalletTest() {
        // Arrange
        Wallet wallet = new Wallet(1L, null, 500.0);

        // Act
        wallet.freezeWallet();
        WalletStatus frozenStatus = wallet.getStatus();
        wallet.activateWallet();
        WalletStatus activeStatus = wallet.getStatus();

        // Assert
        assertEquals(WalletStatus.FROZEN, frozenStatus);
        assertEquals(WalletStatus.ACTIVE, activeStatus);
    }
}
