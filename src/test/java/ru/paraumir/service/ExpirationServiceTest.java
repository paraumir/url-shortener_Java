package ru.paraumir.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import ru.paraumir.config.AppConfig;
import ru.paraumir.model.ShortLink;
import ru.paraumir.storage.JsonLinkRepository;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ExpirationServiceTest {

    @TempDir
    Path tempDir;

    private JsonLinkRepository repository;
    private ExpirationService expirationService;

    private final Instant fixedTime =
            Instant.parse("2026-11-24T10:00:00Z");

    private final Clock fixedClock =
            Clock.fixed(fixedTime, ZoneOffset.UTC);

    private final UUID ownerId = UUID.randomUUID();

    @BeforeEach
    void setUp() throws Exception {
        Path configFile = tempDir.resolve("application.properties");

        Files.writeString(configFile, """
                app.link.ttl-hours=24
                app.link.default-click-limit=10
                app.link.code-length=10
                app.storage.file=data/links.json
                app.cleanup.interval-seconds=60
                """);

        AppConfig config = AppConfig.load(configFile);

        repository = new JsonLinkRepository(
                tempDir.resolve("links.json")
        );

        expirationService = new ExpirationService(
                repository,
                config,
                fixedClock
        );
    }

    private ShortLink createLink(
            String code,
            Instant expiresAt
    ) {
        return new ShortLink(
                code,
                "https://example.com",
                ownerId,
                fixedTime.minusSeconds(3600),
                expiresAt,
                10,
                0
        );
    }

    @Test
    void shouldDeleteExpiredLinks() {
        ShortLink expiredLink = createLink(
                "expired123",
                fixedTime.minusSeconds(1)
        );

        repository.save(expiredLink);

        int deletedCount =
                expirationService.cleanupExpiredLinks();

        assertEquals(1, deletedCount);
        assertFalse(repository.existsByCode("expired123"));
    }

    @Test
    void shouldKeepActiveLinks() {
        ShortLink activeLink = createLink(
                "active1234",
                fixedTime.plusSeconds(3600)
        );

        repository.save(activeLink);

        int deletedCount =
                expirationService.cleanupExpiredLinks();

        assertEquals(0, deletedCount);
        assertTrue(repository.existsByCode("active1234"));
    }

    @Test
    void shouldDeleteOnlyExpiredLinks() {
        repository.save(createLink(
                "expired123",
                fixedTime.minusSeconds(1)
        ));

        repository.save(createLink(
                "active1234",
                fixedTime.plusSeconds(3600)
        ));

        int deletedCount =
                expirationService.cleanupExpiredLinks();

        assertEquals(1, deletedCount);
        assertFalse(repository.existsByCode("expired123"));
        assertTrue(repository.existsByCode("active1234"));
    }

    @Test
    void shouldReturnZeroWhenThereAreNoExpiredLinks() {
        repository.save(createLink(
                "active1234",
                fixedTime.plusSeconds(3600)
        ));

        assertEquals(
                0,
                expirationService.cleanupExpiredLinks()
        );
    }

    @Test
    void shouldReturnZeroWhenCleanupRunsTwice() {
        repository.save(createLink(
                "expired123",
                fixedTime.minusSeconds(1)
        ));

        assertEquals(
                1,
                expirationService.cleanupExpiredLinks()
        );

        assertEquals(
                0,
                expirationService.cleanupExpiredLinks()
        );
    }

    @Test
    void shouldDeleteLinkWhenExpirationTimeEqualsCurrentTime() {
        repository.save(createLink(
                "expired123",
                fixedTime
        ));

        int deletedCount =
                expirationService.cleanupExpiredLinks();

        assertEquals(1, deletedCount);
        assertFalse(repository.existsByCode("expired123"));
    }

    @Test
    void shouldNotifyUserWhenExpiredLinksAreAutomaticallyDeleted()
            throws Exception {

        repository.save(createLink(
                "expired123",
                fixedTime.minusSeconds(1)
        ));

        java.io.ByteArrayOutputStream output =
                new java.io.ByteArrayOutputStream();

        java.io.PrintStream originalOut = System.out;

        try (java.io.PrintStream testOut =
                    new java.io.PrintStream(output)) {

            System.setOut(testOut);

            java.lang.reflect.Method method =
                    ExpirationService.class.getDeclaredMethod(
                            "runCleanupSafely"
                    );

            method.setAccessible(true);
            method.invoke(expirationService);

        } finally {
            System.setOut(originalOut);
        }

        String notification = output.toString();

        assertTrue(notification.contains("УВЕДОМЛЕНИЕ О ССЫЛКАХ"));
        assertTrue(notification.contains("Срок действия истёк у ссылок: 1"));
        assertTrue(notification.contains("Просроченные ссылки автоматически удалены."));
        assertFalse(repository.existsByCode("expired123"));
    }
}