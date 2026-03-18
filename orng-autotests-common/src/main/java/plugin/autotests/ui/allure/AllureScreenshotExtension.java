package plugin.autotests.ui.allure;

import org.junit.jupiter.api.extension.*;

import org.openqa.selenium.WebDriver;

public class AllureScreenshotExtension implements TestWatcher {

    private static final ThreadLocal<WebDriver> DRIVER_HOLDER = new ThreadLocal<>();

    public static void setDriver(WebDriver driver) {
        DRIVER_HOLDER.set(driver);
    }

    public static void removeDriver() {
        DRIVER_HOLDER.remove();
    }

    @Override
    public void testFailed(ExtensionContext context, Throwable cause) {
        WebDriver driver = DRIVER_HOLDER.get();
        if (driver == null) {
            return;
        }

        AllureAttachmentHelper.screenshot("Failure screenshot", driver);
        AllureAttachmentHelper.pageSource(driver);
    }

}
