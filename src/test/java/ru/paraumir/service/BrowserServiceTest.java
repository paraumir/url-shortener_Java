package ru.paraumir.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BrowserServiceTest {

    private final BrowserService browserService =
            new BrowserService();

    @Test
    void shouldRejectInvalidUri() {
        assertThrows(
                IllegalArgumentException.class,
                () -> browserService.openUrl("not a valid url")
        );
    }

    @Test
    void shouldRejectNullUrl() {
        assertThrows(
                NullPointerException.class,
                () -> browserService.openUrl(null)
        );
    }
}