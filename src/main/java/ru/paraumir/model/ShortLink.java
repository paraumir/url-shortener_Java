package ru.paraumir.model;

import java.time.Instant;
import java.util.UUID;
import com.fasterxml.jackson.annotation.JsonIgnore;

public class ShortLink {

    private String code;
    private String originalUrl;
    private UUID ownerId;

    private Instant createdAt;
    private Instant expiresAt;

    private int clickLimit;
    private int clickCount;

    public ShortLink() {
    }

    public ShortLink(
            String code,
            String originalUrl,
            UUID ownerId,
            Instant createdAt,
            Instant expiresAt,
            int clickLimit,
            int clickCount
    ) {
        this.code = code;
        this.originalUrl = originalUrl;
        this.ownerId = ownerId;
        this.createdAt = createdAt;
        this.expiresAt = expiresAt;
        this.clickLimit = clickLimit;
        this.clickCount = clickCount;
    }

    @JsonIgnore
    public boolean isExpired(Instant now) {
        return !now.isBefore(expiresAt);
    }

    @JsonIgnore
    public boolean isClickLimitReached() {
        return clickCount >= clickLimit;
    }

    @JsonIgnore
    public boolean isAvailable(Instant now) {
        return !isExpired(now) && !isClickLimitReached();
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getOriginalUrl() {
        return originalUrl;
    }

    public void setOriginalUrl(String originalUrl) {
        this.originalUrl = originalUrl;
    }

    public UUID getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(UUID ownerId) {
        this.ownerId = ownerId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(Instant expiresAt) {
        this.expiresAt = expiresAt;
    }

    public int getClickLimit() {
        return clickLimit;
    }

    public void setClickLimit(int clickLimit) {
        this.clickLimit = clickLimit;
    }

    public int getClickCount() {
        return clickCount;
    }

    public void setClickCount(int clickCount) {
        this.clickCount = clickCount;
    }

    @Override
    public String toString() {
        return "ShortLink{" +
                "code='" + code + '\'' +
                ", originalUrl='" + originalUrl + '\'' +
                ", ownerId=" + ownerId +
                ", createdAt=" + createdAt +
                ", expiresAt=" + expiresAt +
                ", clickLimit=" + clickLimit +
                ", clickCount=" + clickCount +
                '}';
    }
}