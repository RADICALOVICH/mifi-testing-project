package tests.mobile;

import drivers.MobileDriverFactory;
import io.appium.java_client.android.AndroidDriver;
import org.testng.ITestResult;
import org.testng.annotations.*;
import screens.mobile.ArticleScreen;
import screens.mobile.HomeScreen;
import screens.mobile.SearchScreen;
import tests.support.Session;

import static org.testng.Assert.*;

public class WikipediaTest {
    private AndroidDriver driver;
    private SearchScreen search;

    @BeforeMethod(groups = "mobile")
    public void openWikipediaSearch() {
        driver = MobileDriverFactory.create();
        search = new HomeScreen(driver).openSearch();
    }

    @AfterMethod(alwaysRun = true)
    public void closeApp(ITestResult result) {
        Session.finish(driver, result);
        driver = null;
    }

    @Test(groups = "mobile", description = "M01. Точный результат среди подсказок")
    public void searchReturnsEarth() {
        var results = search.search("Earth").resultTexts();
        assertTrue(results.contains("Earth"), "Нет точного совпадения Earth в выдаче " + results);
    }

    @Test(groups = "mobile", description = "M02. Заголовок и текст открытой статьи Moon")
    public void moonArticleHasTitleAndText() {
        ArticleScreen moon = search.search("Moon").openArticle("Moon");
        assertEquals(moon.title(), "Moon");
        assertTrue(moon.hasVisibleText("natural satellite"), "Не видно текста статьи о спутнике");
    }

    @Test(groups = "mobile", description = "M03. Поиск существующего и отсутствующего текста в статье")
    public void findInPageUpdatesMatchCount() {
        ArticleScreen earth = search.search("Earth").openArticle("Earth");
        assertEquals(earth.title(), "Earth");
        earth.startFind("planet");
        String counter = earth.matchCounter();
        assertTrue(counter.matches("[1-9][0-9]*/[1-9][0-9]*"), "Нет совпадений для planet — " + counter);

        earth.appendToQuery("qxzv723913");
        earth.waitForCounterChange(counter);
        assertEquals(earth.matchCounter(), "0/0", "Для вымышленного слова найдены совпадения");
    }

    @Test(groups = "mobile", description = "M04. Переход на русскую версию статьи Moon")
    public void switchMoonToRussian() {
        ArticleScreen moon = search.search("Moon").openArticle("Moon");
        assertEquals(moon.title(), "Moon");
        ArticleScreen russian = moon.switchLanguage("Russian");
        assertEquals(russian.title(), "Луна");
    }
}
