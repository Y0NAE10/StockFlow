package com.example.stockflow;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;

/**
 * Each account has its own folder: data/accounts/username/
 * Old shared data goes to the first old account that signs in, once.
 * New accounts start empty.
 */
final class AccountData {
    // each account has its own folder
    private static final Path ROOT = Path.of("data");
    private static final Path ACCOUNTS = ROOT.resolve("accounts");
    private static final Path CLAIMED = ROOT.resolve("legacy-claimed.txt");
    // old shared files from before accounts
    private static final String[] LEGACY_FILES = {"products.tsv", "sales.tsv", "resources.tsv", "settings.properties"};

    // current account folder, null when logged out
    private static Path dir = null;

    private AccountData() {}

    static boolean isOpen() { return dir != null; }

    /** A file in the account's folder. */
    static Path file(String name) { return (dir == null ? ROOT : dir).resolve(name); }

    /** Makes an empty folder for a new account. */
    static void createFresh(String username) throws IOException {
        Files.createDirectories(folderOf(username));
    }

    /** Opens the account's folder. The first old account also gets the old shared data. */
    static void open(String username) throws IOException {
        Path folder = folderOf(username);
        // no folder yet means new account
        boolean isNew = !Files.exists(folder);
        Files.createDirectories(folder);

        // first old account takes the legacy data once
        if (isNew && !Files.exists(CLAIMED)) {
            for (String name : LEGACY_FILES) {
                Path old = ROOT.resolve(name);
                if (Files.exists(old)) Files.copy(old, folder.resolve(name), StandardCopyOption.REPLACE_EXISTING);
            }
            Files.writeString(CLAIMED, folder.getFileName().toString(), StandardCharsets.UTF_8);
        }
        dir = folder;
    }

    static void close() { dir = null; }

    // makes the username safe for a folder name
    private static Path folderOf(String username) {
        StringBuilder safe = new StringBuilder();
        for (char c : username.toLowerCase(Locale.ROOT).toCharArray()) {
            // keep letters, digits, dot and dash
            if ((c >= 'a' && c <= 'z') || (c >= '0' && c <= '9') || c == '.' || c == '-') safe.append(c);
            else safe.append('_').append(Integer.toHexString(c)).append('_');
        }
        return ACCOUNTS.resolve(safe.toString());
    }
}
