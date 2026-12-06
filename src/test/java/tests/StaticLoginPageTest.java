package tests;

import base.BaseTest;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pages.StaticLoginPage;
import utilities.ConfigReader;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The second front end in the repo: src/main/resources/frontend/login.html,
 * the page LoginHandler returns for GET /login.
 *
 * Only its structure can be tested today: the page posts to the Java server
 * (http://localhost:8080/login), which needs MySQL and the Flyway migrations
 * before it can answer.
 */
public class StaticLoginPageTest extends BaseTest {

    private StaticLoginPage openStaticPage() {
        StaticLoginPage page = new StaticLoginPage(driver, wait);
        page.open(ConfigReader.resourceUrl("frontend/login.html"));
        return page;
    }

    @Test
    @DisplayName("The server login page renders its form")
    public void staticLoginPageStructureTest() {
        StaticLoginPage page = openStaticPage();

        assertEquals("Bank Login", page.getPageTitle());
        assertEquals("Bank Management System", page.getHeading());
        assertEquals("text", page.getUsernameFieldType());
        assertEquals("password", page.getPasswordFieldType());
        assertEquals("Login", page.getLoginButtonText());
        assertEquals(2, page.getLabelCount(), "Username and Password labels");
        assertTrue(page.isResponseBoxPresent(), "The page should have the JSON response box");
    }

    @Test
    @Disabled("Needs MySQL + Flyway migrations + LoginServer on :8080, and the server does not "
            + "expose /js/login.js yet, so the Login button has no handler when the page comes "
            + "from the server.")
    @DisplayName("Full login against the running Java server (not runnable yet)")
    public void loginThroughRunningServerTest() {
        StaticLoginPage page = new StaticLoginPage(driver, wait);
        page.open("http://localhost:8080/login");

        page.enterUsername("ammar");
        page.enterPassword("1234");
        page.clickLogin();

        assertTrue(page.getResponseText().contains("success"),
                "The server should answer with the login JSON");
    }
}
