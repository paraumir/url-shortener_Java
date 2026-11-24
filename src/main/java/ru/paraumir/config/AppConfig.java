package ru.paraumir.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public class AppConfig {

    private final int linkTtlHours;
    private final int defaultClickLimit;
    private final int codeLength;
    private final Path storageFile;
    private final int cleanupIntervalSeconds;
    private final Path userStorageFile;

    private AppConfig(Properties properties) {
        this.linkTtlHours = getPositiveInt(
                properties, "app.link.ttl-hours", 24
        );

        this.defaultClickLimit = getPositiveInt(
                properties, "app.link.default-click-limit", 10
        );

        this.codeLength = getPositiveInt(
                properties, "app.link.code-length", 10
        );

        this.storageFile = Path.of(
                properties.getProperty(
                        "app.storage.file", "data/links.json"
                ).trim()
        );

        this.cleanupIntervalSeconds = getPositiveInt(
                properties, "app.cleanup.interval-seconds", 60
        );

        this.userStorageFile = Path.of(
                properties.getProperty("app.user.file", "data/user.json")
        );
    }

    public static AppConfig load() {
        return load(Path.of("config/application.properties"));
    }

    public static AppConfig load(Path configPath) {
        Properties properties = new Properties();

        try (InputStream input = Files.newInputStream(configPath)) {
            properties.load(input);
        } catch (IOException e) {
            throw new IllegalStateException(
                    "Could not load configuration: " + configPath, e
            );
        }

        return new AppConfig(properties);
    }

    private static int getPositiveInt(
            Properties properties,
            String key,
            int defaultValue
    ) {
        String value = properties.getProperty(key);

        if (value == null) {
            return defaultValue;
        }

        try {
            int number = Integer.parseInt(value.trim());

            if (number <= 0) {
                throw new IllegalArgumentException(
                        key + " must be greater than zero"
                );
            }

            return number;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Invalid number in configuration: " + key, e
            );
        }
    }

    public Path getUserStorageFile() {
        return userStorageFile;
    }

    public int getLinkTtlHours() {
        return linkTtlHours;
    }

    public int getDefaultClickLimit() {
        return defaultClickLimit;
    }

    public int getCodeLength() {
        return codeLength;
    }

    public Path getStorageFile() {
        return storageFile;
    }

    public int getCleanupIntervalSeconds() {
        return cleanupIntervalSeconds;
    }
}