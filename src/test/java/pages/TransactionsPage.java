package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.util.ArrayList;
import java.util.List;

/** Transaction history view (section#transactions). */
public class TransactionsPage extends BasePage {

    private static final By SECTION = By.id("transactions");
    private static final By ROWS = By.cssSelector("#txBody tr");
    private static final By EMPTY_ROW = By.cssSelector("#txBody tr td[colspan='3']");

    public TransactionsPage(WebDriver driver, WebDriverWait wait) {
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

    public boolean isEmptyMessageShown() {
        return isDisplayed(EMPTY_ROW);
    }

    public String getEmptyMessage() {
        return getText(EMPTY_ROW);
    }
}
