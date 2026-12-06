package base;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestInfo;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.api.extension.TestWatcher;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.support.ui.WebDriverWait;
import pages.AccountsPage;
import pages.DashboardPage;
import pages.LoginPage;
import pages.TransactionsPage;
import utilities.ConfigReader;
import utilities.ScreenshotUtil;

import java.time.Duration;
import java.util.logging.Logger;

/**
 * Driver layer: the only place where a browser is created or closed.
 *
 * Every test class extends this class, so no test ever builds its own driver
 * (see the roadmap, Phase 4: BaseTest and reusable methods).
 */
public class BaseTest {

    private static final Logger LOG = Logger.getLogger(BaseTest.class.getName());

    protected WebDriver driver;
    protected WebDriverWait wait;

    protected LoginPage loginPage;
    protected DashboardPage dashboardPage;
    protected TransactionsPage transactionsPage;
    protected AccountsPage accountsPage;

    protected String appUrl;
    protected String customerUser;
    protected String customerPass;
    protected String adminUser;
    protected String adminPass;

    /**
     * Screenshot on failure, then always close the browser.
     * The driver is closed here instead of in @AfterEach so the screenshot is
     * taken while the failed page is still open.
     */
    @RegisterExtension
    protected final TestWatcher screenshotAndQuit = new TestWatcher() {
        @Override
        public void testSuccessful(ExtensionContext context) {
            quitDriver();
        }

        @Override
        public void testFailed(ExtensionContext context, Throwable cause) {
            ScreenshotUtil.capture(driver, context.getRequiredTestMethod().getName());
            quitDriver();
        }

        @Override
        public void testAborted(ExtensionContext context, Throwable cause) {
            quitDriver();
        }
    };

    @BeforeEach
    public void setUp(TestInfo testInfo) {
        appUrl = ConfigReader.appUrl();
        customerUser = ConfigReader.get("demo.user", "ammar");
        customerPass = ConfigReader.get("demo.pass", "1234");
        adminUser = ConfigReader.get("admin.user", "admin");
        adminPass = ConfigReader.get("admin.pass", "admin");

        LOG.info("=== " + testInfo.getDisplayName() + " on " + appUrl);

        driver = createDriver();
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(ConfigReader.timeoutSeconds()));

        // Inject the same driver into every page object (Dependency Inversion).
        loginPage = new LoginPage(driver, wait);
        dashboardPage = new DashboardPage(driver, wait);
        transactionsPage = new TransactionsPage(driver, wait);
        accountsPage = new AccountsPage(driver, wait);
    }

    /** Opens the login page and signs in with the customer demo account. */
    protected void loginAsCustomer() {
        loginPage.open(appUrl);
        loginPage.login(customerUser, customerPass);
        dashboardPage.waitUntilLoaded();
    }

    /** Opens the login page and signs in with the admin demo account. */
    protected void loginAsAdmin() {
        loginPage.open(appUrl);
        loginPage.login(adminUser, adminPass);
        dashboardPage.waitUntilLoaded();
    }

    private WebDriver createDriver() {
        String browser = ConfigReader.browser();
        boolean headless = ConfigReader.headless();
        LOG.info("Starting " + browser + " (headless=" + headless + ")");

        switch (browser) {
            case "firefox": {
                setupWithManager("firefox");
                FirefoxOptions options = new FirefoxOptions();
                if (headless) {
                    options.addArguments("-headless");
                }
                return new FirefoxDriver(options);
            }
            case "edge": {
                setupWithManager("edge");
                EdgeOptions options = new EdgeOptions();
                if (headless) {
                    options.addArguments("--headless=new");
                }
                return new EdgeDriver(options);
            }
            case "chrome":
            default: {
                setupWithManager("chrome");
                ChromeOptions options = new ChromeOptions();
                if (headless) {
                    options.addArguments("--headless=new");
                }
                options.addArguments("--window-size=1400,900");
                options.addArguments("--disable-gpu");
                return new ChromeDriver(options);
            }
        }
    }

    /**
     * WebDriverManager downloads the driver that matches the installed browser.
     * If it cannot, Selenium Manager (built into Selenium 4) gets a turn, so the
     * suite still runs on a machine with a very new browser.
     */
    private void setupWithManager(String browser) {
        try {
            if ("firefox".equals(browser)) {
                WebDriverManager.firefoxdriver().setup();
            } else if ("edge".equals(browser)) {
                WebDriverManager.edgedriver().setup();
            } else {
                WebDriverManager.chromedriver().setup();
            }
        } catch (Exception e) {
            LOG.warning("WebDriverManager could not prepare the " + browser
                    + " driver (" + e.getMessage() + "). Falling back to Selenium Manager.");
        }
    }

    private void quitDriver() {
        if (driver != null) {
            try {
                driver.quit();
            } catch (Exception e) {
                LOG.warning("Browser did not close cleanly: " + e.getMessage());
            } finally {
                driver = null;
            }
        }
    }
}
