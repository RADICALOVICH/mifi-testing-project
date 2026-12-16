package tests.support;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.testng.ITestResult;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class Session {
    private Session() {}

    public static void finish(WebDriver driver, ITestResult result) {
        if (driver == null) {
            return;
        }
        try {
            if (!result.isSuccess() && driver instanceof TakesScreenshot camera) {
                Path folder = Files.createDirectories(Path.of("target", "screenshots"));
                Path file = folder.resolve(result.getName() + "-" + result.getStartMillis() + ".png");
                Files.write(file, camera.getScreenshotAs(OutputType.BYTES));
                System.err.println("Снимок при ошибке — " + file);
            }
        } catch (IOException | WebDriverException e) {
            System.err.println("Не удалось сохранить снимок. " + e.getMessage());
        } finally {
            driver.quit();
        }
    }
}
