package ru.paraumir.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import ru.paraumir.config.AppConfig;
import ru.paraumir.exception.AccessDeniedException;
import ru.paraumir.exception.ClickLimitReachedException;
import ru.paraumir.exception.InvalidUrlException;
import ru.paraumir.exception.LinkExpiredException;
import ru.paraumir.exception.LinkNotFoundException;
import ru.paraumir.model.ShortLink;
import ru.paraumir.model.User;
import ru.paraumir.storage.JsonLinkRepository;
import ru.paraumir.util.ShortCodeGenerator;
import ru.paraumir.util.UrlValidator;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class LinkServiceTest {

    @TempDir
    Path tempDir;

    private LinkService linkService;
    private JsonLinkRepository repository;

    private final Instant fixedTime =
            Instant.parse("2026-11-24T10:00:00Z");

    private final Clock fixedClock =
            Clock.fixed(fixedTime, ZoneOffset.UTC);

    private User firstUser;
    private User secondUser;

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

        linkService = new LinkService(
                repository,
                new ShortCodeGenerator(),
                new UrlValidator(),
                config,
                fixedClock
        );

        firstUser = User.createNew();
        secondUser = User.createNew();
    }

    @Test
    void shouldCreateLink() {
        ShortLink link = linkService.createLink(
                "https://example.com",
                firstUser
        );

        assertNotNull(link.getCode());
        assertEquals(10, link.getCode().length());
        assertEquals("https://example.com", link.getOriginalUrl());
        assertEquals(firstUser.getId(), link.getOwnerId());
        assertEquals(10, link.getClickLimit());
        assertEquals(0, link.getClickCount());
        assertTrue(repository.existsByCode(link.getCode()));
    }

    @Test
    void shouldCreateDifferentCodesForDifferentUsers() {
        ShortLink firstLink = linkService.createLink(
                "https://example.com",
                firstUser
        );

        ShortLink secondLink = linkService.createLink(
                "https://example.com",
                secondUser
        );

        assertNotEquals(firstLink.getCode(), secondLink.getCode());
        assertNotEquals(firstLink.getOwnerId(), secondLink.getOwnerId());
    }

    @Test
    void shouldSetExpirationTimeFromConfiguration() {
        ShortLink link = linkService.createLink(
                "https://example.com",
                firstUser
        );

        assertEquals(
                fixedTime.plusSeconds(24 * 3600L),
                link.getExpiresAt()
        );
    }

    @Test
    void shouldAllowCustomClickLimit() {
        ShortLink link = linkService.createLink(
                "https://example.com",
                firstUser,
                5
        );

        assertEquals(5, link.getClickLimit());
    }

    @Test
    void shouldRejectInvalidUrl() {
        assertThrows(
                InvalidUrlException.class,
                () -> linkService.createLink(
                        "not-a-url",
                        firstUser
                )
        );
    }

    @Test
    void shouldRejectNonPositiveClickLimit() {
        assertThrows(
                IllegalArgumentException.class,
                () -> linkService.createLink(
                        "https://example.com",
                        firstUser,
                        0
                )
        );
    }

    @Test
    void shouldIncrementClickCountAndReturnUrl() {
        ShortLink link = linkService.createLink(
                "https://example.com",
                firstUser
        );

        String url = linkService.registerClickAndGetUrl(
                link.getCode()
        );

        assertEquals("https://example.com", url);

        ShortLink savedLink = repository
                .findByCode(link.getCode())
                .orElseThrow();

        assertEquals(1, savedLink.getClickCount());
    }

    @Test
    void shouldRejectLinkWhenClickLimitReached() {
        ShortLink link = linkService.createLink(
                "https://example.com",
                firstUser,
                1
        );

        linkService.registerClickAndGetUrl(link.getCode());

        assertThrows(
                ClickLimitReachedException.class,
                () -> linkService.registerClickAndGetUrl(
                        link.getCode()
                )
        );
    }

    @Test
    void shouldDeleteExpiredLinkWhenAccessed() {
        ShortLink link = new ShortLink(
                "expired123",
                "https://example.com",
                firstUser.getId(),
                fixedTime.minusSeconds(7200),
                fixedTime.minusSeconds(3600),
                10,
                0
        );

        repository.save(link);

        assertThrows(
                LinkExpiredException.class,
                () -> linkService.registerClickAndGetUrl(
                        link.getCode()
                )
        );

        assertFalse(repository.existsByCode(link.getCode()));
    }

    @Test
    void shouldRejectUnknownLink() {
        assertThrows(
                LinkNotFoundException.class,
                () -> linkService.registerClickAndGetUrl(
                        "unknown123"
                )
        );
    }

    @Test
    void shouldReturnOnlyLinksOfSelectedUser() {
        linkService.createLink("https://example.com/1", firstUser);
        linkService.createLink("https://example.com/2", firstUser);
        linkService.createLink("https://example.com/3", secondUser);

        assertEquals(2, linkService.getUserLinks(
                firstUser.getId()
        ).size());

        assertEquals(1, linkService.getUserLinks(
                secondUser.getId()
        ).size());
    }

    @Test
    void shouldDeleteOwnLink() {
        ShortLink link = linkService.createLink(
                "https://example.com",
                firstUser
        );

        linkService.deleteLink(link.getCode(), firstUser.getId());

        assertFalse(repository.existsByCode(link.getCode()));
    }

    @Test
    void shouldRejectDeletingAnotherUsersLink() {
        ShortLink link = linkService.createLink(
                "https://example.com",
                firstUser
        );

        assertThrows(
                AccessDeniedException.class,
                () -> linkService.deleteLink(
                        link.getCode(),
                        secondUser.getId()
                )
        );

        assertTrue(repository.existsByCode(link.getCode()));
    }

    @Test
    void shouldUpdateClickLimitForOwner() {
        ShortLink link = linkService.createLink(
                "https://example.com",
                firstUser
        );

        linkService.updateClickLimit(
                link.getCode(),
                firstUser.getId(),
                50
        );

        ShortLink updatedLink = repository
                .findByCode(link.getCode())
                .orElseThrow();

        assertEquals(50, updatedLink.getClickLimit());
    }

    @Test
    void shouldRejectUpdatingAnotherUsersLink() {
        ShortLink link = linkService.createLink(
                "https://example.com",
                firstUser
        );

        assertThrows(
                AccessDeniedException.class,
                () -> linkService.updateClickLimit(
                        link.getCode(),
                        secondUser.getId(),
                        50
                )
        );
    }
}