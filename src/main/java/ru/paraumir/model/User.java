package ru.paraumir.model;

import java.time.Instant;
import java.util.UUID;

public class User {

    private UUID id;
    private Instant createdAt;

    public User() {
    }

    public User(UUID id, Instant createdAt) {
        this.id = id;
        this.createdAt = createdAt;
    }

    public static User createNew() {
        return new User(
                UUID.randomUUID(),
                Instant.now()
        );
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", createdAt=" + createdAt +
                '}';
    }
}