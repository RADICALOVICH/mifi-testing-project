package tests.web;

import config.Config;
import drivers.WebDriverFactory;
import org.openqa.selenium.WebDriver;
import org.testng.ITestResult;
import org.testng.annotations.*;
import pages.web.BookPage;
import pages.web.CatalogPage;
import tests.support.Session;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;

import static org.testng.Assert.*;

public class CatalogTest {
    private WebDriver driver;
    private CatalogPage catalog;

    @BeforeMethod(groups = "web")
    public void openCatalog() {
        driver = WebDriverFactory.create();
        catalog = new CatalogPage(driver).open();
    }

    @AfterMethod(alwaysRun = true)
    public void closeBrowser(ITestResult result) {
        Session.finish(driver, result);
        driver = null;
    }

    @Test(groups = "web", description = "W01. Диапазон выдачи и данные карточек")
    public void catalogShowsCompleteBookCards() {
        assertEquals(catalog.heading(), "All products");
        List<CatalogPage.Book> books = catalog.books();
        assertFalse(books.isEmpty(), "Каталог пуст");
        assertEquals(books.size(), catalog.displayedRangeSize(), "Число карточек отличается от диапазона");
        for (var book : books) {
            assertFalse(book.visibleTitle().isBlank(), "Название книги не видно в каталоге — " + book.url());
            assertTrue(book.title() != null && !book.title().isBlank(), "Пустое название в " + book);
            assertTrue(book.url() != null && book.url().startsWith(Config.get("web.url") + "catalogue/"),
                    "Неверная ссылка в " + book);
            assertTrue(book.price().matches("£[0-9]+\\.[0-9]{2}"), "Неверный формат цены в " + book);
        }
    }

    @DataProvider
    public Object[][] categories() {
        return new Object[][] {
                {"Travel", "It's Only the Himalayas"},
                {"Poetry", "Olio"}
        };
    }

    @Test(groups = "web", dataProvider = "categories", description = "W02. Выбор категории в меню")
    public void categoryContainsExpectedBook(String category, String expectedTitle) {
        catalog.chooseCategory(category);
        assertEquals(catalog.heading(), category);
        assertTrue(catalog.books().stream().anyMatch(book -> expectedTitle.equals(book.title())),
                "В разделе " + category + " нет книги «" + expectedTitle + "»");
    }

    @Test(groups = "web", description = "W03. Последняя страница Mystery и возврат назад")
    public void paginationPreservesCategoryAndOrder() {
        catalog.chooseCategory("Mystery");
        assertEquals(catalog.pageIndicator(), "Page 1 of 2");
        List<String> first = catalog.bookUrls();
        assertEquals(first.size(), catalog.displayedRangeSize());
        assertUniqueBooks(first, 1);

        catalog.next();
        assertEquals(catalog.heading(), "Mystery");
        assertEquals(catalog.pageIndicator(), "Page 2 of 2");
        assertFalse(catalog.hasNext(), "На последней странице есть ссылка вперёд");
        List<String> second = catalog.bookUrls();
        assertEquals(second.size(), catalog.displayedRangeSize());
        assertUniqueBooks(second, 2);
        assertTrue(Collections.disjoint(first, second), "На разных страницах повторяются книги");

        catalog.previous();
        assertEquals(catalog.pageIndicator(), "Page 1 of 2");
        assertEquals(catalog.bookUrls(), first, "После возврата изменился порядок книг");
    }

    private static void assertUniqueBooks(List<String> urls, int page) {
        var seen = new HashSet<String>();
        for (String url : urls) {
            assertTrue(seen.add(url), "Повтор книги на странице " + page + " — " + url);
        }
    }

    @Test(groups = "web", description = "W04. Название, цена и наличие книги")
    public void detailsMatchCatalog() {
        var selected = catalog.books().getFirst();
        BookPage details = catalog.openBook(selected.title());
        assertEquals(details.title(), selected.title());
        assertEquals(details.price(), selected.price());
        assertTrue(details.availability().contains("In stock"), "Нет отметки о наличии книги");
    }

    @Test(groups = "web", description = "W05. Возврат в Poetry по навигационной цепочке")
    public void breadcrumbOpensCategoryContainingTheBook() {
        BookPage details = catalog.openBook("A Light in the Attic");
        String url = details.url();
        CatalogPage poetry = details.openCategory();
        assertEquals(poetry.heading(), "Poetry");
        assertTrue(poetry.bookUrls().contains(url), "Книга отсутствует в своей категории");
    }
}
