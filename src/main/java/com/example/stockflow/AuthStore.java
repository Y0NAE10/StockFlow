package com.example.stockflow;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;

/** Simple local account store. */
final class AuthStore {
    // users file, one line per user
    private static final Path FILE = Path.of("data", "users.tsv");
    private AuthStore() {}
    // reads users into a map
    private static Map<String, String> load() throws IOException {
        Files.createDirectories(FILE.getParent());
        Map<String, String> users = new LinkedHashMap<>();
        if (Files.exists(FILE)) for (String line : Files.readAllLines(FILE, StandardCharsets.UTF_8)) {
            String[] p = line.split("\\t", -1);
            // username then password hash
            if (p.length >= 2) users.put(p[0].toLowerCase(), p[1]);
        }
        return users;
    }
    static synchronized boolean register(String username, String password) throws IOException {
        Map<String,String> users = load();
        // username already used
        if (users.containsKey(username.toLowerCase())) return false;
        users.put(username.toLowerCase(), hash(password));
        // write all users back
        StringBuilder out = new StringBuilder();
        users.forEach((u,h) -> out.append(u).append('\t').append(h).append(System.lineSeparator()));
        Files.writeString(FILE, out.toString(), StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        return true;
    }
    static synchronized boolean authenticate(String username, String password) throws IOException {
        // compare the hashes
        String saved = load().get(username.toLowerCase());
        return saved != null && saved.equals(hash(password));
    }
    /** Changes a user's password. Returns false if the user is missing. */
    static synchronized boolean changePassword(String username, String newPassword) throws IOException {
        Map<String,String> users = load();
        if (!users.containsKey(username.toLowerCase())) return false;
        users.put(username.toLowerCase(), hash(newPassword));
        StringBuilder out = new StringBuilder();
        users.forEach((u,h) -> out.append(u).append('\t').append(h).append(System.lineSeparator()));
        Files.writeString(FILE, out.toString(), StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        return true;
    }
    // SHA-256 then Base64
    private static String hash(String value) {
        try { return Base64.getEncoder().encodeToString(MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8))); }
        catch (NoSuchAlgorithmException e) { throw new IllegalStateException(e); }
    }
}