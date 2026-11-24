package ru.paraumir.storage;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import ru.paraumir.model.User;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class JsonUserRepositoryTest {

    @TempDir
    Path tempDir;

    @Test
    void shouldCreateNewUserWhenFileDoesNotExist() {
        Path path = tempDir.resolve("user.json");

        JsonUserRepository repository =
                new JsonUserRepository(path);

        User user = repository.findCurrentUser();

        assertNotNull(user);
        assertNotNull(user.getId());
        assertNotNull(user.getCreatedAt());
    }

    @Test
    void shouldReturnSameUserBetweenCalls() {
        Path path = tempDir.resolve("user.json");

        JsonUserRepository repository =
                new JsonUserRepository(path);

        User first = repository.findCurrentUser();
        User second = repository.findCurrentUser();

        assertEquals(first.getId(), second.getId());
    }

    @Test
    void shouldPersistUserBetweenRepositoryInstances() {
        Path path = tempDir.resolve("user.json");

        JsonUserRepository firstRepository =
                new JsonUserRepository(path);

        User firstUser = firstRepository.findCurrentUser();

        JsonUserRepository secondRepository =
                new JsonUserRepository(path);

        User secondUser = secondRepository.findCurrentUser();

        assertEquals(firstUser.getId(), secondUser.getId());
    }

    @Test
    void shouldSaveUpdatedUser() {
        Path path = tempDir.resolve("user.json");

        JsonUserRepository repository =
                new JsonUserRepository(path);

        User user = repository.findCurrentUser();

        User updatedUser = new User(
                user.getId(),
                user.getCreatedAt().plusSeconds(60)
        );

        repository.save(updatedUser);

        User loadedUser = repository.findCurrentUser();

        assertEquals(
                updatedUser.getCreatedAt(),
                loadedUser.getCreatedAt()
        );
    }
}