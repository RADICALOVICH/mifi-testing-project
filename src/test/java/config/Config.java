package config;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.Duration;
import java.util.Properties;

public final class Config {
    private static final Properties DEFAULTS = new Properties();

    static {
        try (var stream = Config.class.getResourceAsStream("/config.properties")) {
            if (stream == null) {
                throw new IllegalStateException("Отсутствует config.properties");
            }
            DEFAULTS.load(stream);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private Config() {}

    public static String get(String key) {
        String value = System.getProperty(key, DEFAULTS.getProperty(key));
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Задайте параметр " + key);
        }
        return value.trim();
    }

    public static Duration timeout(String key) {
        return Duration.ofSeconds(Long.parseLong(get(key)));
    }
}
