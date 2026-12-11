package com.example.stockflow;

import java.net.URL;

/**
 * Finds the app's resource files (src/main/resources).
 * FXML files and Dark.css are in /com/example/stockflow/, style.css is at the root.
 */
final class Resources {
    private Resources() {}

    /** Folder that holds the FXML files. */
    private static final String FXML_FOLDER = "/com/example/stockflow/";

    /** Finds a file on the classpath. Returns null if missing. */
    static URL find(String path) {
        return Resources.class.getResource(path);
    }

    /** An FXML screen, e.g. fxml("login.fxml"). Throws an error if missing. */
    static URL fxml(String fileName) {
        URL url = find(FXML_FOLDER + fileName);
        if (url == null) {
            throw new IllegalStateException("FXML not found: " + FXML_FOLDER + fileName
                    + " (is it in src/main/resources/com/example/stockflow/ ?)");
        }
        return url;
    }

    /**
     * A stylesheet string for getStylesheets().add(...), e.g. stylesheet("style.css").
     * Checks the root first, then the FXML folder. Returns null if not found.
     */
    static String stylesheet(String fileName) {
        // root first then the FXML folder
        URL url = find("/" + fileName);
        if (url == null) url = find(FXML_FOLDER + fileName);
        if (url == null) {
            System.err.println("Resources: stylesheet not found: " + fileName);
            return null;
        }
        return url.toExternalForm();
    }
}