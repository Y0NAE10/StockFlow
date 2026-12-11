package com.example.stockflow;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public final class DataStore {
    // Files are in the account's folder (see AccountData)
    private static Path productsFile() { return AccountData.file("products.tsv"); }
    private static Path salesFile() { return AccountData.file("sales.tsv"); }
    private DataStore() {}

    // makes empty files if missing
    public static void ensureFiles() throws IOException {
        Files.createDirectories(productsFile().getParent());
        // New account starts empty
        if (!Files.exists(productsFile())) Files.write(productsFile(), List.of(), StandardCharsets.UTF_8);
        if (!Files.exists(salesFile())) Files.write(salesFile(), List.of(), StandardCharsets.UTF_8);
    }

    public static List<Product> loadProducts() throws IOException {
        ensureFiles(); List<Product> result = new ArrayList<>();
        for (String line : Files.readAllLines(productsFile(), StandardCharsets.UTF_8)) {
            String[] p = line.split("\\t", -1); if (p.length < 5) continue;   // old 6th column is ignored
            try { result.add(new Product(p[0], p[1], p[2], Double.parseDouble(p[3]), Integer.parseInt(p[4]))); }
            catch (NumberFormatException ignored) { }
        }
        return result;
    }
    // one product per line, split by tabs
    public static void saveProducts(List<Product> products) throws IOException {
        ensureFiles(); List<String> lines = new ArrayList<>();
        for (Product p : products) lines.add(clean(p.getId())+"\t"+clean(p.getName())+"\t"+clean(p.getCategory())+"\t"+p.getPrice()+"\t"+p.getStock());
        Files.write(productsFile(), lines, StandardCharsets.UTF_8);
    }
    public static List<Sale> loadSales() throws IOException {
        ensureFiles(); List<Sale> result = new ArrayList<>();
        for (String line : Files.readAllLines(salesFile(), StandardCharsets.UTF_8)) {
            String[] p = line.split("\\t", -1); if (p.length < 5) continue;
            try { result.add(new Sale(p[0], LocalDateTime.parse(p[1]), Double.parseDouble(p[2]), p[3], p[4])); }
            catch (RuntimeException ignored) { }
        }
        return result;
    }
    // adds one sale at the end of the file
    public static void appendSale(Sale sale) throws IOException {
        ensureFiles(); String line = clean(sale.getId())+"\t"+sale.getDateTime()+"\t"+sale.getTotal()+"\t"+clean(sale.getPaymentMethod())+"\t"+clean(sale.getItemsSummary());
        Files.writeString(salesFile(), line + System.lineSeparator(), StandardCharsets.UTF_8, java.nio.file.StandardOpenOption.APPEND);
    }
    // tabs and new lines would break the file
    private static String clean(String value) { return value == null ? "" : value.replace('\t', ' ').replace('\n', ' ').replace('\r', ' '); }
}
