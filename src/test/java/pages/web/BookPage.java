package pages.web;

import config.Config;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

import static org.openqa.selenium.support.ui.ExpectedConditions.*;

public class BookPage {
    private static final By TITLE = By.cssSelector(".product_main h1");
    private static final By PRICE = By.cssSelector(".product_main .price_color");
    private static final By AVAILABILITY = By.cssSelector(".product_main .availability");
    private static final By CATEGORY = By.cssSelector(".breadcrumb li:nth-last-child(2) a");

    private final WebDriver driver;
    private final WebDriverWait wait;

    public BookPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Config.timeout("web.timeout"));
        wait.until(visibilityOfElementLocated(TITLE));
    }

    public String title() {
        return driver.findElement(TITLE).getText();
    }

    public String price() {
        return driver.findElement(PRICE).getText();
    }

    public String availability() {
        return driver.findElement(AVAILABILITY).getText().strip();
    }

    public String url() {
        return driver.getCurrentUrl();
    }

    public CatalogPage openCategory() {
        wait.until(elementToBeClickable(CATEGORY)).click();
        return new CatalogPage(driver);
    }
}
