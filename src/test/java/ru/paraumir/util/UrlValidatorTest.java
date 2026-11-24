package ru.paraumir.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UrlValidatorTest {

    private final UrlValidator validator = new UrlValidator();

    @Test
    void shouldAcceptHttpsUrl() {
        assertTrue(validator.isValid("https://google.com"));
    }

    @Test
    void shouldAcceptHttpUrl() {
        assertTrue(validator.isValid("http://example.com"));
    }

    @Test
    void shouldRejectFtpUrl() {
        assertFalse(validator.isValid("ftp://example.com"));
    }

    @Test
    void shouldRejectUrlWithoutScheme() {
        assertFalse(validator.isValid("google.com"));
    }

    @Test
    void shouldRejectEmptyUrl() {
        assertFalse(validator.isValid(""));
    }

    @Test
    void shouldRejectNullUrl() {
        assertFalse(validator.isValid(null));
    }

    @Test
    void shouldRejectBlankUrl() {
        assertFalse(validator.isValid("   "));
    }

    @Test
    void shouldRejectInvalidUrl() {
        assertFalse(validator.isValid("not a url"));
    }

    @Test
    void shouldRejectUrlWithoutHost() {
        assertFalse(validator.isValid("https:///"));
    }

    @Test
    void shouldAcceptUrlWithPathAndQuery() {
        assertTrue(
                validator.isValid(
                        "https://example.com/products?id=123"
                )
        );
    }
}