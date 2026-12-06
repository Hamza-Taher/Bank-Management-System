package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * The plain login page served by LoginHandler
 * (src/main/resources/frontend/login.html).
 *
 * It has no styling and no page navigation: it posts the username and password
 * to the Java server and prints the JSON answer in a &lt;pre&gt; box.
 */
public class StaticLoginPage extends BasePage {

    private static final By HEADING = By.tagName("h1");
    private static final By USERNAME_FIELD = By.id("username");
    private static final By PASSWORD_FIELD = By.id("password");
    private static final By LOGIN_BUTTON = By.tagName("button");
    private static final By RESPONSE_BOX = By.id("message");
    private static final By FIELD_LABELS = By.tagName("label");

    public StaticLoginPage(WebDriver driver, WebDriverWait wait) {
        super(driver, wait);
    }

    public void open(String url) {
        driver.get(url);
        waitForVisible(USERNAME_FIELD);
    }

    public String getPageTitle() {
        return driver.getTitle();
    }

    public String getHeading() {
        return getText(HEADING);
    }

    public String getUsernameFieldType() {
        return attribute(USERNAME_FIELD, "type");
    }

    public String getPasswordFieldType() {
        return attribute(PASSWORD_FIELD, "type");
    }

    public String getLoginButtonText() {
        return getText(LOGIN_BUTTON);
    }

    public int getLabelCount() {
        return count(FIELD_LABELS);
    }

    public boolean isResponseBoxPresent() {
        return isPresent(RESPONSE_BOX);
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

    public String getResponseText() {
        return getText(RESPONSE_BOX);
    }
}
