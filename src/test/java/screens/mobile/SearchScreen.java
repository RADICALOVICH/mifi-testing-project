package screens.mobile;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebElement;

import java.util.List;

public class SearchScreen extends Screen {
    private static final By QUERY = id("search_src_text");
    private static final By RESULTS = id("fragment_search_results");
    // В выдаче Compose у заголовка индекс 0 внутри строки, у описания — 1.
    private static final By RESULT_TITLE = By.xpath(
            ".//android.view.View[@clickable='true']/android.widget.TextView[@index='0']");

    SearchScreen(AndroidDriver driver) {
        super(driver);
    }

    public SearchScreen search(String query) {
        visible(QUERY).sendKeys(query);
        visible(RESULTS);
        return this;
    }

    private List<WebElement> titleElements() {
        return driver.findElement(RESULTS).findElements(RESULT_TITLE);
    }

    public List<String> resultTitles() {
        return wait.ignoring(StaleElementReferenceException.class).until(d -> {
            List<String> titles = titleElements().stream().map(WebElement::getText).toList();
            return titles.isEmpty() ? null : titles;
        });
    }

    public ArticleScreen openArticle(String title) {
        WebElement result = wait.ignoring(StaleElementReferenceException.class)
                .until(d -> titleElements().stream().filter(element -> title.equals(element.getText()))
                        .findFirst().orElse(null));
        result.click();
        return new ArticleScreen(driver);
    }
}
