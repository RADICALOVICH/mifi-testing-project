package screens.mobile;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.StaleElementReferenceException;

import java.util.List;

public class SearchScreen extends Screen {
    private static final By QUERY = id("search_src_text");
    private static final By RESULTS = id("fragment_search_results");
    private static final By ROW_TEXT = By.className("android.widget.TextView");

    SearchScreen(AndroidDriver driver) {
        super(driver);
    }

    public SearchScreen search(String query) {
        visible(QUERY).sendKeys(query);
        visible(RESULTS);
        return this;
    }

    private List<WebElement> rows() {
        // Строка ввода и история находятся за пределами контейнера выдачи.
        return driver.findElement(RESULTS).findElements(ROW_TEXT);
    }

    public List<String> resultTexts() {
        return wait.ignoring(StaleElementReferenceException.class).until(d -> {
            List<String> texts = rows().stream().map(WebElement::getText).toList();
            return texts.isEmpty() ? null : texts;
        });
    }

    public ArticleScreen openArticle(String title) {
        WebElement result = wait.ignoring(StaleElementReferenceException.class)
                .until(d -> rows().stream().filter(row -> title.equals(row.getText()))
                        .findFirst().orElse(null));
        result.click();
        return new ArticleScreen(driver);
    }
}
