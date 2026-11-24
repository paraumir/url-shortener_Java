package ru.paraumir.storage;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import ru.paraumir.model.User;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class JsonUserRepository implements UserRepository {

    private final Path storagePath;
    private final ObjectMapper objectMapper;

    public JsonUserRepository(Path storagePath) {
        this.storagePath = storagePath;

        this.objectMapper = new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    @Override
    public synchronized User findCurrentUser() {
        try {
            Path parent = storagePath.getParent();

            if (parent != null) {
                Files.createDirectories(parent);
            }

            if (!Files.exists(storagePath)
                    || Files.size(storagePath) == 0) {

                User newUser = User.createNew();
                save(newUser);

                return newUser;
            }

            return objectMapper.readValue(
                    storagePath.toFile(),
                    User.class
            );

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Failed to load user from " + storagePath, e
            );
        }
    }

    @Override
    public synchronized void save(User user) {
        try {
            Path parent = storagePath.getParent();

            if (parent != null) {
                Files.createDirectories(parent);
            }

            objectMapper.writerWithDefaultPrettyPrinter()
                    .writeValue(storagePath.toFile(), user);

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Failed to save user to " + storagePath, e
            );
        }
    }
}