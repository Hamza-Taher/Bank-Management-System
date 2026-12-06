package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * The screen the user lands on after a successful login (div#appPage).
 *
 * It owns the account card, the deposit / withdraw / transfer forms, the
 * feedback message and the top navigation, because they all live on that page.
 */
public class DashboardPage extends BasePage {

    private static final By APP_SECTION = By.id("appPage");
    private static final By DASHBOARD_VIEW = By.id("dashboard");
    private static final By ACCOUNT_NUMBER = By.id("accNo");
    private static final By BALANCE = By.id("balance");
    private static final By MESSAGE = By.id("message");

    private static final By NAV_DASHBOARD = By.cssSelector("nav button[data-view='dashboard']");
    private static final By NAV_TRANSACTIONS = By.cssSelector("nav button[data-view='transactions']");
    private static final By NAV_ACCOUNTS = By.id("navAccounts");
    private static final By LOGOUT_BUTTON = By.id("logoutBtn");

    public DashboardPage(WebDriver driver, WebDriverWait wait) {
        super(driver, wait);
    }

    /** Waits until the account card has been filled by the API call. */
    public void waitUntilLoaded() {
        waitForVisible(ACCOUNT_NUMBER);
        waitForNonEmptyText(BALANCE);
    }

    public boolean isLoaded() {
        return isDisplayed(APP_SECTION) && isDisplayed(ACCOUNT_NUMBER);
    }

    public boolean isVisible() {
        return isDisplayed(DASHBOARD_VIEW);
    }

    public String getAccountNumber() {
        return getText(ACCOUNT_NUMBER);
    }

    public String getBalanceText() {
        return getText(BALANCE);
    }

    /** "500.00 EGP" -> 500.00 */
    public double getBalanceAmount() {
        String text = getBalanceText().replace("EGP", "").replace(",", "").trim();
        return Double.parseDouble(text);
    }

    public boolean waitForBalance(double expected) {
        return wait.until(d -> {
            try {
                return Math.abs(getBalanceAmount() - expected) < 0.005;
            } catch (RuntimeException e) {
                return false;
            }
        });
    }

    // ----- actions on the three forms -----

    public void deposit(String amount) {
        type(amountField("deposit"), amount);
        click(submitButton("deposit"));
    }

    public void withdraw(String amount) {
        type(amountField("withdraw"), amount);
        click(submitButton("withdraw"));
    }

    public void transfer(String toAccount, String amount) {
        type(By.cssSelector("form[data-action='transfer'] input[name='to']"), toAccount);
        type(amountField("transfer"), amount);
        click(submitButton("transfer"));
    }

    /** Presses Deposit without typing an amount (used by the validation test). */
    public void submitDepositWithoutAmount() {
        click(submitButton("deposit"));
    }

    // ----- feedback message -----

    public String getMessage() {
        return getText(MESSAGE);
    }

    public boolean isMessageVisible() {
        return isDisplayed(MESSAGE);
    }

    public boolean isMessageAnError() {
        String cssClass = attribute(MESSAGE, "class");
        return cssClass != null && cssClass.contains("bad");
    }

    public void waitForMessage(String expected) {
        waitForText(MESSAGE, expected);
    }

    // ----- navigation -----

    public void openDashboard() {
        click(NAV_DASHBOARD);
        waitUntilLoaded();
    }

    public TransactionsPage openTransactions() {
        click(NAV_TRANSACTIONS);
        TransactionsPage page = new TransactionsPage(driver, wait);
        page.waitUntilLoaded();
        return page;
    }

    public AccountsPage openAccounts() {
        click(NAV_ACCOUNTS);
        AccountsPage page = new AccountsPage(driver, wait);
        page.waitUntilLoaded();
        return page;
    }

    public boolean isAccountsTabVisible() {
        return isDisplayed(NAV_ACCOUNTS);
    }

    public LoginPage logout() {
        click(LOGOUT_BUTTON);
        LoginPage page = new LoginPage(driver, wait);
        page.waitForLoginForm();
        return page;
    }

    private By amountField(String action) {
        return By.cssSelector("form[data-action='" + action + "'] input[name='amount']");
    }

    private By submitButton(String action) {
        return By.cssSelector("form[data-action='" + action + "'] button");
    }
}
