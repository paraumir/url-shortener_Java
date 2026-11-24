package ru.paraumir.util;

import java.net.URI;

public class UrlValidator {

    public boolean isValid(String url) {
        if (url == null || url.isBlank()) {
            return false;
        }

        try {
            URI uri = URI.create(url.trim());

            String scheme = uri.getScheme();

            return uri.isAbsolute()
                    && uri.getHost() != null
                    && ("http".equalsIgnoreCase(scheme)
                    || "https".equalsIgnoreCase(scheme));

        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}