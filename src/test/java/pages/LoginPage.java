package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * The login screen of frontend-Bank/index.html (section#loginPage).
 */
public class LoginPage extends BasePage {

    private static final By LOGIN_SECTION = By.id("loginPage");
    private static final By LOGIN_FORM = By.id("loginForm");
    private static final By USERNAME_FIELD = By.id("username");
    private static final By PASSWORD_FIELD = By.id("password");
    private static final By LOGIN_BUTTON = By.cssSelector("#loginForm button");
    private static final By ERROR_MESSAGE = By.id("loginError");
    private static final By DEMO_HINT = By.cssSelector("#loginForm .hint");

    public LoginPage(WebDriver driver, WebDriverWait wait) {
        super(driver, wait);
    }

    public void open(String url) {
        driver.get(url);
        waitForLoginForm();
    }

    public void waitForLoginForm() {
        wait.until(d -> {
            try {
                return d.findElement(USERNAME_FIELD).isDisplayed();
            } catch (WebDriverException e) {
                // The page may still be reloading (logout does a full reload).
                return false;
            }
        });
    }

    public void enterUsername(String username) {
        type(USERNAME_FIELD, username);
    }

    public void enterPassword(String password) {
        type(PASSWORD_FIELD, password);
    }

    public void clickLogin() {
        click(LOGIN_BUTTON);
    }

    /** High-level step: one line in a test instead of three. */
    public void login(String username, String password) {
        enterUsername(username);
        enterPassword(password);
        clickLogin();
    }

    public String getErrorMessage() {
        // The error paragraph is always in the DOM, but an empty <p> has no size,
        // so it is read by presence instead of visibility.
        return wait.until(ExpectedConditions.presenceOfElementLocated(ERROR_MESSAGE)).getText().trim();
    }

    /** Waits for the error text to be filled by the API call, then returns it. */
    public String waitForErrorMessage() {
        waitForNonEmptyText(ERROR_MESSAGE);
        return getErrorMessage();
    }

    public boolean isVisible() {
        return isDisplayed(LOGIN_SECTION);
    }

    public boolean isFormVisible() {
        return isDisplayed(LOGIN_FORM) && isDisplayed(USERNAME_FIELD) && isDisplayed(PASSWORD_FIELD);
    }

    public String getDemoHint() {
        return getText(DEMO_HINT);
    }

    public String getUsernameFieldType() {
        return attribute(USERNAME_FIELD, "type");
    }

    public String getPasswordFieldType() {
        return attribute(PASSWORD_FIELD, "type");
    }

    public boolean areFieldsRequired() {
        return "true".equals(attribute(USERNAME_FIELD, "required"))
                && "true".equals(attribute(PASSWORD_FIELD, "required"));
    }
}
