package screens.mobile;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import static org.openqa.selenium.support.ui.ExpectedConditions.*;

public class ArticleScreen extends Screen {
    private static final By ARTICLE = id("page_fragment");
    private static final By WEB_VIEW = By.className("android.webkit.WebView");
    private static final By LANGUAGE = id("page_language");
    private static final By FIND = id("page_find_in_article");
    private static final By QUERY = id("search_src_text");
    private static final By COUNTER = id("find_in_page_match");

    ArticleScreen(AndroidDriver driver) {
        super(driver);
        // В декабре перед статьёй может появиться экран Year in Review.
        dismissPopupBefore(ARTICLE);
    }

    public String title() {
        return wait.until(d -> loadedTitle());
    }

    private String loadedTitle() {
        return driver.findElements(WEB_VIEW).stream()
                .map(WebElement::getText)
                .filter(text -> !text.isBlank())
                .findFirst().orElse(null);
    }

    public boolean hasVisibleText(String fragment) {
        By text = By.xpath("//android.webkit.WebView//android.widget.TextView[contains(@text,'"
                + fragment + "')]");
        return visible(text).isDisplayed();
    }

    public void startFind(String word) {
        tap(FIND);
        visible(QUERY).sendKeys(word);
        wait.until(textToBe(QUERY, word));
    }

    public void appendToQuery(String suffix) {
        WebElement input = visible(QUERY);
        String updatedQuery = input.getText() + suffix;
        // В этом поле UiAutomator2 заменяет текст целиком.
        input.sendKeys(updatedQuery);
        wait.until(textToBe(QUERY, updatedQuery));
    }

    public String matchCounter() {
        return visible(COUNTER).getText();
    }

    public void waitForCounter(String expected) {
        wait.until(textToBe(COUNTER, expected));
    }

    public ArticleScreen switchLanguage(String language) {
        String oldTitle = title();
        tap(LANGUAGE);
        tap(AppiumBy.accessibilityId("Search"));
        visible(By.className("android.widget.EditText")).sendKeys(language);
        tap(label(language));
        ArticleScreen translated = new ArticleScreen(driver);
        wait.until(d -> {
            String current = translated.loadedTitle();
            return current != null && !current.equals(oldTitle);
        });
        return translated;
    }
}
