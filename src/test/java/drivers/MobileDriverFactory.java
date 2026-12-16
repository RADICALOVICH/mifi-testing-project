package drivers;

import config.Config;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import org.openqa.selenium.SessionNotCreatedException;

import java.net.MalformedURLException;
import java.net.URI;

public final class MobileDriverFactory {
    private MobileDriverFactory() {}

    public static AndroidDriver create() {
        String server = Config.get("appium.url");
        String device = Config.get("android.udid");
        String app = Config.get("android.package");

        // На тестовом эмуляторе каждый сценарий начинается с чистого состояния Wikipedia.
        UiAutomator2Options options = new UiAutomator2Options()
                .setUdid(device)
                .setDeviceName(device)
                .setAppPackage(app)
                .setAppActivity(Config.get("android.activity"))
                .setAppWaitActivity(app + ".*")
                .setNoReset(false)
                .setLanguage("en")
                .setLocale("US");
        try {
            return new AndroidDriver(URI.create(server).toURL(), options);
        } catch (MalformedURLException e) {
            throw new IllegalArgumentException("Проверьте appium.url — " + server, e);
        } catch (SessionNotCreatedException e) {
            throw new IllegalStateException("Нет сессии Appium. Проверьте сервер " + server
                    + ", драйвер UiAutomator2, устройство " + device + " и установку " + app, e);
        }
    }
}
