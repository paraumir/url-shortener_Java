package ru.paraumir.storage;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import ru.paraumir.model.ShortLink;

import java.nio.file.Path;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class JsonLinkRepositoryTest {

    @TempDir
    Path tempDir;

    private Path storagePath;
    private JsonLinkRepository repository;

    private UUID ownerId;
    private ShortLink testLink;

    @BeforeEach
    void setUp() {
        storagePath = tempDir.resolve("links.json");
        repository = new JsonLinkRepository(storagePath);

        ownerId = UUID.randomUUID();

        Instant now = Instant.now();

        testLink = new ShortLink(
                "aB7_xK92Lm",
                "https://example.com",
                ownerId,
                now,
                now.plusSeconds(86400),
                10,
                0
        );
    }

    @Test
    void shouldCreateEmptyRepositoryWhenFileDoesNotExist() {
        assertTrue(repository.findAll().isEmpty());
    }

    @Test
    void shouldSaveLink() {
        repository.save(testLink);

        assertTrue(repository.existsByCode(testLink.getCode()));
    }

    @Test
    void shouldFindLinkByCode() {
        repository.save(testLink);

        var result = repository.findByCode(testLink.getCode());

        assertTrue(result.isPresent());
        assertEquals(
                testLink.getOriginalUrl(),
                result.get().getOriginalUrl()
        );
    }

    @Test
    void shouldReturnEmptyWhenLinkDoesNotExist() {
        assertTrue(repository.findByCode("unknown").isEmpty());
    }

    @Test
    void shouldReturnAllLinks() {
        repository.save(testLink);

        List<ShortLink> links = repository.findAll();

        assertEquals(1, links.size());
    }

    @Test
    void shouldFindLinksByOwnerId() {
        repository.save(testLink);

        List<ShortLink> links =
                repository.findByOwnerId(ownerId);

        assertEquals(1, links.size());
        assertEquals(ownerId, links.get(0).getOwnerId());
    }

    @Test
    void shouldDeleteLink() {
        repository.save(testLink);

        repository.deleteByCode(testLink.getCode());

        assertFalse(repository.existsByCode(testLink.getCode()));
    }

    @Test
    void shouldPersistLinksBetweenRepositoryInstances() {
        repository.save(testLink);

        JsonLinkRepository secondRepository =
                new JsonLinkRepository(storagePath);

        var result = secondRepository.findByCode(testLink.getCode());

        assertTrue(result.isPresent());
        assertEquals(
                testLink.getOriginalUrl(),
                result.get().getOriginalUrl()
        );
    }

    @Test
    void shouldUpdateExistingLinkInsteadOfCreatingDuplicate() {
        repository.save(testLink);

        testLink.setClickCount(3);
        repository.save(testLink);

        List<ShortLink> links = repository.findAll();

        assertEquals(1, links.size());
        assertEquals(3, links.get(0).getClickCount());
    }

    @Test
    void shouldNotDeleteOtherLinks() {
        repository.save(testLink);

        ShortLink anotherLink = new ShortLink(
                "another123",
                "https://google.com",
                ownerId,
                Instant.now(),
                Instant.now().plusSeconds(86400),
                5,
                0
        );

        repository.save(anotherLink);
        repository.deleteByCode(testLink.getCode());

        assertEquals(1, repository.findAll().size());
        assertTrue(repository.existsByCode("another123"));
    }
}