package ru.paraumir.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class AppConfigTest {

    @TempDir
    Path tempDir;

    @Test
    void shouldLoadConfiguration() throws Exception {
        Path file = tempDir.resolve("application.properties");

        Files.writeString(file, """
                app.link.ttl-hours=48
                app.link.default-click-limit=20
                app.link.code-length=12
                app.storage.file=data/test.json
                app.cleanup.interval-seconds=30
                """);

        AppConfig config = AppConfig.load(file);

        assertEquals(48, config.getLinkTtlHours());
        assertEquals(20, config.getDefaultClickLimit());
        assertEquals(12, config.getCodeLength());
        assertEquals(
                Path.of("data/test.json"),
                config.getStorageFile()
        );
        assertEquals(30, config.getCleanupIntervalSeconds());
    }

    @Test
    void shouldUseDefaultValuesWhenPropertiesAreMissing()
            throws Exception {
        Path file = tempDir.resolve("empty.properties");
        Files.writeString(file, "");

        AppConfig config = AppConfig.load(file);

        assertEquals(24, config.getLinkTtlHours());
        assertEquals(10, config.getDefaultClickLimit());
        assertEquals(10, config.getCodeLength());
        assertEquals(
                Path.of("data/links.json"),
                config.getStorageFile()
        );
        assertEquals(60, config.getCleanupIntervalSeconds());
    }

    @Test
    void shouldRejectZeroTtl() throws Exception {
        Path file = tempDir.resolve("invalid.properties");
        Files.writeString(file, "app.link.ttl-hours=0");

        assertThrows(
                IllegalArgumentException.class,
                () -> AppConfig.load(file)
        );
    }

    @Test
    void shouldRejectNegativeClickLimit() throws Exception {
        Path file = tempDir.resolve("invalid-clicks.properties");
        Files.writeString(
                file,
                "app.link.default-click-limit=-5"
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> AppConfig.load(file)
        );
    }

    @Test
    void shouldFailWhenConfigurationFileDoesNotExist() {
        Path file = tempDir.resolve("missing.properties");

        assertThrows(
                IllegalStateException.class,
                () -> AppConfig.load(file)
        );
    }
}