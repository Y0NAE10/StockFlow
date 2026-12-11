package com.example.stockflow;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** App settings saved in data/settings.properties. */
final class Settings {
    // Language and dark mode are app-wide. The rest belong to the account.
    private static final Path APP_FILE = Path.of("data", "settings.properties");
    private static final Properties appProps = new Properties();
    // values of the signed in account
    private static final Properties acct = new Properties();

    static {
        if (Files.exists(APP_FILE)) {
            try (Reader r = Files.newBufferedReader(APP_FILE, StandardCharsets.UTF_8)) { appProps.load(r); }
            catch (IOException ignored) { }
        }
    }
    private Settings() {}

    static final String ENGLISH = "en";
    static final String FILIPINO = "fil";

    // getters with default values
    static boolean autoRemoveAll()    { return Boolean.parseBoolean(acct.getProperty("autoRemoveAll", "false")); }
    static boolean lowStockAlerts()   { return Boolean.parseBoolean(acct.getProperty("lowStockAlerts", "true")); }
    static int lowStockThreshold()    { try { return Math.max(1, Integer.parseInt(acct.getProperty("lowStockThreshold", "5"))); } catch (NumberFormatException e) { return 5; } }
    static String storeName()         { return acct.getProperty("storeName", ""); }
    static String storeAddress()      { return acct.getProperty("storeAddress", ""); }
    static String defaultPayment()    { return acct.getProperty("defaultPayment", "Cash"); }
    static boolean darkMode()         { return Boolean.parseBoolean(appProps.getProperty("darkMode", "false")); }
    /** "en" (English, default) or "fil" (Filipino). */
    static String language()          { return FILIPINO.equals(appProps.getProperty("language", ENGLISH)) ? FILIPINO : ENGLISH; }

    // setters
    static void setAutoRemoveAll(boolean v)   { acct.setProperty("autoRemoveAll", String.valueOf(v)); }
    static void setLowStockAlerts(boolean v)  { acct.setProperty("lowStockAlerts", String.valueOf(v)); }
    static void setLowStockThreshold(int v)   { acct.setProperty("lowStockThreshold", String.valueOf(Math.max(1, v))); }
    static void setStoreName(String v)        { acct.setProperty("storeName", v == null ? "" : v.trim()); }
    static void setStoreAddress(String v)     { acct.setProperty("storeAddress", v == null ? "" : v.trim()); }
    static void setDefaultPayment(String v)   { acct.setProperty("defaultPayment", v); }
    static void setDarkMode(boolean v)        { appProps.setProperty("darkMode", String.valueOf(v)); }
    static void setLanguage(String v)         { appProps.setProperty("language", FILIPINO.equals(v) ? FILIPINO : ENGLISH); }

    /** Loads the account's settings (call after AccountData.open). */
    static void loadAccount() {
        acct.clear();
        Path file = AccountData.file("settings.properties");
        if (Files.exists(file)) {
            try (Reader r = Files.newBufferedReader(file, StandardCharsets.UTF_8)) { acct.load(r); }
            catch (IOException ignored) { }
        }
    }

    /** Clears the account's settings (call on logout). */
    static void unloadAccount() { acct.clear(); }

    // writes the app file then the account file
    static void save() {
        try {
            Files.createDirectories(APP_FILE.getParent());
            Properties app = new Properties();
            // only app wide keys go here
            for (String key : new String[]{"darkMode", "language"}) {
                if (appProps.getProperty(key) != null) app.setProperty(key, appProps.getProperty(key));
            }
            try (Writer w = Files.newBufferedWriter(APP_FILE, StandardCharsets.UTF_8)) { app.store(w, "StockPos app settings"); }

            if (AccountData.isOpen()) {
                try (Writer w = Files.newBufferedWriter(AccountData.file("settings.properties"), StandardCharsets.UTF_8)) {
                    acct.store(w, "StockPos account settings");
                }
            }
        } catch (IOException e) { e.printStackTrace(); }
    }
}
