package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.util.ArrayList;
import java.util.List;

/** "All Accounts" view, visible to the ADMIN role only (section#accounts). */
public class AccountsPage extends BasePage {

    private static final By SECTION = By.id("accounts");
    private static final By ROWS = By.cssSelector("#accBody tr");

    public AccountsPage(WebDriver driver, WebDriverWait wait) {
        super(driver, wait);
    }

    public void waitUntilLoaded() {
        waitForVisible(SECTION);
        wait.until(d -> !d.findElements(ROWS).isEmpty());
    }

    public boolean isVisible() {
        return isDisplayed(SECTION);
    }

    public int getRowCount() {
        return count(ROWS);
    }

    public List<String> getRows() {
        List<String> rows = new ArrayList<>();
        for (WebElement row : driver.findElements(ROWS)) {
            rows.add(row.getText().trim());
        }
        return rows;
    }
}
