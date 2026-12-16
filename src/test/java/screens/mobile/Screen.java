package screens.mobile;

import config.Config;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

import static org.openqa.selenium.support.ui.ExpectedConditions.*;

abstract class Screen {
    protected final AndroidDriver driver;
    protected final WebDriverWait wait;

    Screen(AndroidDriver driver) {
        this.driver = driver;
        wait = new WebDriverWait(driver, Config.timeout("mobile.timeout"));
    }

    protected static By id(String name) {
        return AppiumBy.id(Config.get("android.package") + ":id/" + name);
    }

    // В Compose у текстовых меток нет Android resource-id.
    protected static By label(String text) {
        return By.xpath("//android.widget.TextView[@text='" + text + "']");
    }

    protected WebElement visible(By locator) {
        return wait.until(visibilityOfElementLocated(locator));
    }

    protected void tap(By locator) {
        wait.until(elementToBeClickable(locator)).click();
    }

    protected void dismissPopupBefore(By destination) {
        By close = AppiumBy.accessibilityId("Close");
        wait.until(or(visibilityOfElementLocated(close), visibilityOfElementLocated(destination)));
        if (!driver.findElements(close).isEmpty()) {
            tap(close);
        }
        visible(destination);
    }
}
