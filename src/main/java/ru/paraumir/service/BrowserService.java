package ru.paraumir.service;

import java.awt.Desktop;
import java.io.IOException;
import java.net.URI;

public class BrowserService {

    public void openUrl(String url) {

        URI uri = URI.create(url);

        if (!Desktop.isDesktopSupported()) {
            throw new IllegalStateException(
                    "Desktop operations are not supported"
            );
        }

        Desktop desktop = Desktop.getDesktop();

        if (!desktop.isSupported(Desktop.Action.BROWSE)) {
            throw new IllegalStateException(
                    "Opening browser is not supported"
            );
        }

        try {
            desktop.browse(uri);
        } catch (IOException e) {
            throw new IllegalStateException(
                    "Could not open URL in browser: " + url,
                    e
            );
        }
    }
}