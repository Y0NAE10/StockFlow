package com.example.stockflow;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Product categories for the signed-in account.
 * New accounts start with a few defaults. Added ones are saved in the account's folder.
 */
final class CategoryStore {
    // starter categories
    private static final String[] DEFAULTS = {"General", "Food", "Drinks", "Snacks", "Household", "Personal Care"};

    private CategoryStore() {}

    private static Path file() { return AccountData.file("categories.txt"); }

    /** Saved categories, or the defaults if none. */
    private static List<String> stored() {
        List<String> list = new ArrayList<>();
        try {
            if (Files.exists(file())) {
                for (String line : Files.readAllLines(file(), StandardCharsets.UTF_8)) {
                    if (!line.isBlank() && !contains(list, line.trim())) list.add(line.trim());
                }
            }
        } catch (IOException ignored) { }
        if (list.isEmpty()) for (String d : DEFAULTS) list.add(d);
        return list;
    }

    /** Drop-down list: saved categories plus ones already used by products. */
    static List<String> all() {
        List<String> list = stored();
        for (Product p : StockFlowApp.products) {
            String c = p.getCategory() == null ? "" : p.getCategory().trim();
            if (!c.isEmpty() && !contains(list, c)) list.add(c);
        }
        return list;
    }

    /** Saves a new category if it is not there yet. Returns the name to use. */
    static String add(String name) {
        String clean = name == null ? "" : name.trim().replaceAll("\\s+", " ");
        if (clean.isEmpty()) return "General";
        clean = capitalizeWords(clean);   // "frozen foods" -> "Frozen Foods"

        List<String> list = stored();
        // reuse the existing spelling
        for (String existing : all()) if (existing.equalsIgnoreCase(clean)) clean = existing;
        if (!contains(list, clean)) {
            list.add(clean);
            try {
                Files.createDirectories(file().getParent());
                Files.write(file(), list, StandardCharsets.UTF_8);
            } catch (IOException ignored) { }
        }
        return clean;
    }

    // capital letter on each word
    private static String capitalizeWords(String text) {
        StringBuilder out = new StringBuilder();
        for (String word : text.split(" ")) {
            if (out.length() > 0) out.append(' ');
            out.append(word.substring(0, 1).toUpperCase()).append(word.substring(1));
        }
        return out.toString();
    }

    // ignores upper or lower case
    private static boolean contains(List<String> list, String name) {
        for (String s : list) if (s.equalsIgnoreCase(name)) return true;
        return false;
    }
}
