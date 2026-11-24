package ru.paraumir.storage;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import ru.paraumir.model.ShortLink;

import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class JsonLinkRepository implements LinkRepository {

    private final Path storagePath;
    private final ObjectMapper objectMapper;
    private final List<ShortLink> links;

    public JsonLinkRepository(Path storagePath) {
        this.storagePath = storagePath;

        this.objectMapper = new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        this.links = loadLinks();
    }

    private List<ShortLink> loadLinks() {
        try {
            Path parent = storagePath.getParent();

            if (parent != null) {
                Files.createDirectories(parent);
            }

            if (!Files.exists(storagePath)
                    || Files.size(storagePath) == 0) {
                return new ArrayList<>();
            }

            return objectMapper.readValue(
                    storagePath.toFile(),
                    new TypeReference<List<ShortLink>>() {}
            );

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Failed to load links from " + storagePath, e
            );
        }
    }

    private void persist() {
        Path temporaryPath = storagePath.resolveSibling(
                storagePath.getFileName() + ".tmp"
        );

        try {
            Path parent = storagePath.getParent();

            if (parent != null) {
                Files.createDirectories(parent);
            }

            objectMapper.writerWithDefaultPrettyPrinter()
                    .writeValue(temporaryPath.toFile(), links);

            try {
                Files.move(
                        temporaryPath,
                        storagePath,
                        StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE
                );
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(
                        temporaryPath,
                        storagePath,
                        StandardCopyOption.REPLACE_EXISTING
                );
            }

        } catch (IOException e) {
            try {
                Files.deleteIfExists(temporaryPath);
            } catch (IOException ignored) {
                // Ignore cleanup failure.
            }

            throw new IllegalStateException(
                    "Failed to save links to " + storagePath, e
            );
        }
    }

    @Override
    public synchronized void save(ShortLink link) {
        links.removeIf(existing ->
                existing.getCode().equals(link.getCode())
        );

        links.add(link);
        persist();
    }

    @Override
    public synchronized Optional<ShortLink> findByCode(String code) {
        return links.stream()
                .filter(link -> link.getCode().equals(code))
                .findFirst();
    }

    @Override
    public synchronized List<ShortLink> findAll() {
        return new ArrayList<>(links);
    }

    @Override
    public synchronized List<ShortLink> findByOwnerId(UUID ownerId) {
        return links.stream()
                .filter(link -> link.getOwnerId().equals(ownerId))
                .toList();
    }

    @Override
    public synchronized boolean existsByCode(String code) {
        return links.stream()
                .anyMatch(link -> link.getCode().equals(code));
    }

    @Override
    public synchronized void deleteByCode(String code) {
        boolean removed = links.removeIf(
                link -> link.getCode().equals(code)
        );

        if (removed) {
            persist();
        }
    }
}