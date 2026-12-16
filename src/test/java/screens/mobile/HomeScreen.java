package screens.mobile;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;

import static org.openqa.selenium.support.ui.ExpectedConditions.*;

public class HomeScreen extends Screen {
    private static final By FORWARD = AppiumBy.accessibilityId("Forward");
    private static final By NAVIGATION = id("main_nav_bar");
    private static final By SEARCH_CARD = id("search_card");

    public HomeScreen(AndroidDriver driver) {
        super(driver);
    }

    public SearchScreen openSearch() {
        wait.until(or(visibilityOfElementLocated(FORWARD), visibilityOfElementLocated(NAVIGATION)));
        if (!driver.findElements(FORWARD).isEmpty()) {
            tap(FORWARD);
            visible(label("Data & Privacy"));
            tap(FORWARD);
            visible(label("Add or edit your languages"));
            tap(FORWARD);
            tap(label("Skip"));
        }
        visible(NAVIGATION);
        tap(label("Search"));
        // При первом открытии приложение может предложить установить виджет.
        dismissPopupBefore(SEARCH_CARD);
        tap(SEARCH_CARD);
        return new SearchScreen(driver);
    }
}
