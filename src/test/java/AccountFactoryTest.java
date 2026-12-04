
import error.banksystem.models.Account;
import error.banksystem.models.AccountFactory;
import error.banksystem.models.CheckingAccount;
import error.banksystem.models.MoneyMarketAccount;
import error.banksystem.models.SavingsAccount;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author Infotech
 */
public class AccountFactoryTest {
      @Test
    public void createCheckingAccountTest() {
        // Arrange
        Long id = 1L;
        String accountNumber = "CHK-101";
        double balance = 1000.0;
        double overdraftLimit = 250.0;

        // Act
        Account acc = AccountFactory.createCheckingAccount(id, accountNumber, balance, null, overdraftLimit);

        // Assert
        assertNotNull(acc);
        assertTrue(acc instanceof CheckingAccount);
        assertEquals(balance, acc.getBalance(), 0.001);
        assertEquals(overdraftLimit, ((CheckingAccount) acc).getOverdraftLimit(), 0.001);
    }

    @Test
    public void createMoneyMarketAccountTest() {
        // Arrange
        Long id = 2L;
        String accountNumber = "MMA-101";
        double balance = 2000.0;
        double minimumBalance = 500.0;

        // Act
        Account acc = AccountFactory.createMoneyMarketAccount(id, accountNumber, balance, null, minimumBalance);

        // Assert
        assertNotNull(acc);
        assertTrue(acc instanceof MoneyMarketAccount);
        assertEquals(balance, acc.getBalance(), 0.001);
        assertEquals(minimumBalance, ((MoneyMarketAccount) acc).getMinimumBalance(), 0.001);
    }

    @Test
    public void createSavingsAccountTest() {
        // Arrange
        Long id = 3L;
        String accountNumber = "SAV-101";
        double balance = 1500.0;
        double interestRate = 0.05;
        int withdrawalLimit = 4;

        // Act
        Account acc = AccountFactory.createSavingsAccount(id, accountNumber, balance, null, interestRate, withdrawalLimit);

        // Assert
        assertNotNull(acc);
        assertTrue(acc instanceof SavingsAccount);
        assertEquals(balance, acc.getBalance(), 0.001);
        SavingsAccount sav = (SavingsAccount) acc;
        assertEquals(interestRate, sav.getInterestRate(), 0.001);
        assertEquals(withdrawalLimit, sav.getWithdrawalLimitPerMonth());
    }
}
