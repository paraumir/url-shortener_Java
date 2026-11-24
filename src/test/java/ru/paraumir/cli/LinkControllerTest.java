
package ru.paraumir.cli;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import ru.paraumir.config.AppConfig;
import ru.paraumir.model.ShortLink;
import ru.paraumir.model.User;
import ru.paraumir.service.BrowserService;
import ru.paraumir.service.LinkService;
import ru.paraumir.service.UserService;
import ru.paraumir.storage.JsonLinkRepository;
import ru.paraumir.storage.JsonUserRepository;
import ru.paraumir.util.ShortCodeGenerator;
import ru.paraumir.util.UrlValidator;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

class LinkControllerTest {

    @TempDir
    Path tempDir;

    private JsonLinkRepository repository;
    private LinkService linkService;
    private UserService userService;
    private Path userStoragePath;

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

        userStoragePath = tempDir.resolve("user.json");

        JsonUserRepository userRepository =
                new JsonUserRepository(userStoragePath);

        userService = new UserService(userRepository);

        linkService = new LinkService(
                repository,
                new ShortCodeGenerator(),
                new UrlValidator(),
                config,
                Clock.fixed(
                        Instant.parse("2026-11-24T10:00:00Z"),
                        ZoneOffset.UTC
                )
        );
    }

    private LinkController createController(String input) {
        ConsoleIO console = new ConsoleIO(
                new Scanner(input)
        );

        return new LinkController(
                console,
                linkService,
                new BrowserService(),
                userService
        );
    }

    @Test
    void shouldNotCreateUserBeforeFirstLinkCreation() {
        LinkController controller = createController("");

        assertFalse(Files.exists(userStoragePath));
    }

    @Test
    void shouldCreateLinkThroughController() {
        LinkController controller = createController(
                "https://example.com\n\n"
        );

        controller.handleChoice(1);

        assertEquals(1, repository.findAll().size());

        User currentUser = userService.getCurrentUser();

        ShortLink link = repository.findAll().get(0);

        assertEquals("https://example.com", link.getOriginalUrl());
        assertEquals(currentUser.getId(), link.getOwnerId());
        assertEquals(10, link.getClickLimit());
        assertTrue(Files.exists(userStoragePath));
    }

    @Test
    void shouldCreateLinkWithCustomClickLimit() {
        LinkController controller = createController(
                "https://example.com\n5\n"
        );

        controller.handleChoice(1);

        ShortLink link = repository.findAll().get(0);

        assertEquals(5, link.getClickLimit());
    }

    @Test
    void shouldUpdateClickLimitThroughController() {
        User currentUser = userService.getCurrentUser();

        ShortLink link = linkService.createLink(
                "https://example.com",
                currentUser
        );

        LinkController controller = createController(
                link.getCode() + "\n25\n"
        );

        controller.handleChoice(4);

        ShortLink updatedLink = repository
                .findByCode(link.getCode())
                .orElseThrow();

        assertEquals(25, updatedLink.getClickLimit());
    }

    @Test
    void shouldDeleteLinkThroughController() {
        User currentUser = userService.getCurrentUser();

        ShortLink link = linkService.createLink(
                "https://example.com",
                currentUser
        );

        LinkController controller = createController(
                link.getCode() + "\n"
        );

        controller.handleChoice(5);

        assertFalse(repository.existsByCode(link.getCode()));
    }

    @Test
    void shouldKeepLinkWhenInvalidUrlIsEntered() {
        LinkController controller = createController(
                "not-a-url\n\n"
        );

        controller.handleChoice(1);

        assertTrue(repository.findAll().isEmpty());
    }

    @Test
    void shouldHandleUnknownMenuChoice() {
        LinkController controller = createController("");

        assertDoesNotThrow(
                () -> controller.handleChoice(99)
        );
    }
}
