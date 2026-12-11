package com.example.stockflow;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Keeps the resource list in memory and saves it to data/resources.tsv. */
final class ResourceStore {
    private static Path file() { return AccountData.file("resources.tsv"); }
    // list kept in memory
    private static final List<ResourceItem> items = new ArrayList<>();
    // true after the first file load
    private static boolean loaded = false;

    private ResourceStore() {}

    /** Clears the loaded list when another account signs in. */
    static void reload() {
        items.clear();
        loaded = false;
    }

    /** The live list. Loads the file on first use. */
    static List<ResourceItem> all() {
        load();
        return items;
    }

    private static void load() {
        if (loaded) return;
        loaded = true;
        try {
            Files.createDirectories(file().getParent());
            if (!Files.exists(file())) {
                // new account starts empty
                save();
                return;
            }
            for (String line : Files.readAllLines(file(), StandardCharsets.UTF_8)) {
                String[] p = line.split("\\t", -1);
                // skip broken lines
                if (p.length < 5) continue;
                try {
                    items.add(new ResourceItem(p[0], p[1], p[2], Integer.parseInt(p[3]), Integer.parseInt(p[4]),
                            p.length > 5 ? p[5] : ""));
                } catch (NumberFormatException ignored) { }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // writes all items to the file
    static void save() {
        List<String> lines = new ArrayList<>();
        for (ResourceItem r : items) {
            lines.add(clean(r.getId()) + "\t" + clean(r.getName()) + "\t" + clean(r.getUnit()) + "\t"
                    + r.getQuantity() + "\t" + r.getReorderLevel() + "\t" + clean(r.getNotes()));
        }
        try {
            Files.createDirectories(file().getParent());
            Files.write(file(), lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // next ID like R5, biggest number plus one
    static String nextId() {
        int max = 0;
        for (ResourceItem r : all()) {
            try { max = Math.max(max, Integer.parseInt(r.getId().replaceAll("\\D", ""))); }
            catch (NumberFormatException ignored) { }
        }
        return "R" + (max + 1);
    }

    // remove tabs and new lines
    private static String clean(String v) {
        return v == null ? "" : v.replace('\t', ' ').replace('\n', ' ').replace('\r', ' ');
    }
}