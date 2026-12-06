package utilities;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.File;
import java.nio.file.Files;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.logging.Logger;

/**
 * Saves a PNG of the browser window when a test fails (Phase 4 of the roadmap).
 * Files land in target/screenshots, which is already ignored by .gitignore.
 */
public final class ScreenshotUtil {

    private static final Logger LOG = Logger.getLogger(ScreenshotUtil.class.getName());

    private ScreenshotUtil() {
    }

    public static String capture(WebDriver driver, String testName) {
        if (driver == null) {
            LOG.warning("No browser to screenshot for " + testName);
            return null;
        }
        if (!(driver instanceof TakesScreenshot)) {
            LOG.warning("This driver cannot take screenshots: " + testName);
            return null;
        }
        try {
            File directory = new File(ConfigReader.screenshotDir());
            if (!directory.exists() && !directory.mkdirs()) {
                LOG.warning("Could not create " + directory.getAbsolutePath());
                return null;
            }
            String stamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
            File target = new File(directory, testName + "_" + stamp + ".png");
            byte[] png = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            Files.write(target.toPath(), png);
            LOG.info("Screenshot saved: " + target.getAbsolutePath());
            return target.getAbsolutePath();
        } catch (Exception e) {
            // A screenshot must never hide the real failure.
            LOG.warning("Screenshot failed for " + testName + ": " + e.getMessage());
            return null;
        }
    }
}
