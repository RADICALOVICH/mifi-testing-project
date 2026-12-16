package pages.web;

import config.Config;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.util.List;

import static org.openqa.selenium.support.ui.ExpectedConditions.*;

public class CatalogPage {
    private static final By HEADING = By.cssSelector(".page-header h1");
    private static final By CARDS = By.cssSelector("article.product_pod");
    private static final By BOOK_LINK = By.cssSelector("h3 a");
    private static final By PRICE = By.cssSelector(".price_color");
    private static final By RANGE = By.cssSelector("form.form-horizontal strong");
    private static final By CURRENT = By.cssSelector(".pager .current");
    private static final By NEXT = By.cssSelector(".pager .next a");
    private static final By PREVIOUS = By.cssSelector(".pager .previous a");

    private final WebDriver driver;
    private final WebDriverWait wait;

    // В списке длинные названия сокращены. Для сверки с карточкой нужно полное название.
    public record Book(String title, String visibleTitle, String url, String price) {}

    public CatalogPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Config.timeout("web.timeout"));
    }

    public CatalogPage open() {
        driver.get(Config.get("web.url"));
        wait.until(visibilityOfElementLocated(HEADING));
        return this;
    }

    public String heading() {
        return wait.until(visibilityOfElementLocated(HEADING)).getText();
    }

    public int displayedRangeSize() {
        // В каталоге указаны общее число книг, начало и конец диапазона.
        var range = wait.until(numberOfElementsToBe(RANGE, 3));
        return Integer.parseInt(range.get(2).getText()) - Integer.parseInt(range.get(1).getText()) + 1;
    }

    public List<Book> books() {
        return wait.until(visibilityOfAllElementsLocatedBy(CARDS)).stream()
                .map(card -> {
                    WebElement link = card.findElement(BOOK_LINK);
                    return new Book(link.getDomAttribute("title"), link.getText(),
                            link.getDomProperty("href"), card.findElement(PRICE).getText());
                })
                .toList();
    }

    public List<String> bookUrls() {
        return wait.until(presenceOfAllElementsLocatedBy(By.cssSelector("article.product_pod h3 a")))
                .stream().map(link -> link.getDomProperty("href")).toList();
    }

    public void chooseCategory(String category) {
        WebElement menu = wait.until(visibilityOfElementLocated(By.cssSelector(".side_categories")));
        menu.findElement(By.linkText(category)).click();
        wait.until(textToBe(HEADING, category));
    }

    public BookPage openBook(String title) {
        for (WebElement card : wait.until(visibilityOfAllElementsLocatedBy(CARDS))) {
            WebElement link = card.findElement(BOOK_LINK);
            if (title.equals(link.getDomAttribute("title"))) {
                link.click();
                return new BookPage(driver);
            }
        }
        throw new AssertionError("В каталоге нет книги «" + title + "»");
    }

    public String pageIndicator() {
        return wait.until(visibilityOfElementLocated(CURRENT)).getText().strip();
    }

    public boolean hasNext() {
        return !driver.findElements(NEXT).isEmpty();
    }

    public void next() {
        changePage(NEXT);
    }

    public void previous() {
        changePage(PREVIOUS);
    }

    private void changePage(By link) {
        WebElement oldPage = wait.until(visibilityOfElementLocated(CURRENT));
        wait.until(elementToBeClickable(link)).click();
        wait.until(stalenessOf(oldPage));
        wait.until(visibilityOfElementLocated(CURRENT));
    }
}
