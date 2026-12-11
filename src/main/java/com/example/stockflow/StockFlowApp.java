package com.example.stockflow;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.Locale;

public class StockFlowApp extends Application {
    // main window
    static Stage stage;
    /** Signed-in username (set by LoginController). */
    static String currentUser = "";
    // data of the signed in account
    static final List<Product> products = new ArrayList<>();
    static final List<Sale> sales = new ArrayList<>();
    static final List<CartItem> cart = new ArrayList<>();
    // quick lookup by product ID
    static final HashMap<String, Product> productIndex = new HashMap<>();
    /** STACK (LIFO): cart products in the order added. Undo removes the newest. */
    static final Deque<Product> undoStack = new ArrayDeque<>();
    /** QUEUE (FIFO): held sales. The oldest is resumed first. */
    static final Queue<List<CartItem>> heldSales = new LinkedList<>();

    @Override public void start(Stage primaryStage) throws Exception {
        stage = primaryStage;
        Theme.install();
        I18n.installWindowHook();   // Filipino / English for every window and pop-up
        // Products and sales load when an account signs in (see openAccount)
        navigate("login.fxml", "StockPos | Sign In", 495, 650);
        stage.show();
    }

    /** Loads the account's products, sales, resources and settings. */
    static void openAccount(String username) throws IOException {
        AccountData.open(username);
        products.clear(); sales.clear(); cart.clear(); undoStack.clear(); heldSales.clear();
        products.addAll(DataStore.loadProducts());
        sales.addAll(DataStore.loadSales());
        rebuildIndex();
        ResourceStore.reload();
        Settings.loadAccount();
    }

    /** Saves and clears the account's data on logout. */
    static void closeAccount() {
        if (AccountData.isOpen()) { try { DataStore.saveProducts(products); } catch (IOException ignored) { } }
        products.clear(); sales.clear(); cart.clear(); undoStack.clear(); heldSales.clear();
        productIndex.clear();
        AccountData.close();
        ResourceStore.reload();
        Settings.unloadAccount();
        currentUser = "";
    }

    /** Pass only the file name, e.g. "homepage.fxml". Resources adds the folder. */
    static void navigate(String file, String title, double width, double height) {
        try {
            Parent root = FXMLLoader.load(Resources.fxml(file));
            Scene scene = new Scene(root, width, height);
            String css = Resources.stylesheet("style.css");
            if (css != null) scene.getStylesheets().add(css);
            Theme.apply(scene);   // dark mode, if on in Settings
            I18n.install(scene);  // Filipino text, if chosen in Settings > Languages

            // 1) Release the old minimum size or the window can't shrinka
            stage.setMinWidth(0); stage.setMinHeight(0);
            stage.setMaximized(false);

            stage.setTitle(I18n.t(title)); stage.setScene(scene);

            // 2) Resize the window to fit the new screen
            if (stage.isShowing()) { stage.sizeToScene(); stage.centerOnScreen(); }

            // 3) Lock the minimum to this screen's size
            stage.setMinWidth(width); stage.setMinHeight(height);
        } catch (IOException ex) {
            ex.printStackTrace();
            throw new IllegalStateException("Could not load screen: " + file, ex);
        }
    }

    // uppercase ID maps to product
    static void rebuildIndex() {
        productIndex.clear();
        for (Product p : products) {
            productIndex.put("I:" + p.getId().toUpperCase(Locale.ROOT), p);
        }
    }

    // small helpers
    static void saveProducts() { try { DataStore.saveProducts(products); } catch (IOException e) { throw new RuntimeException(e); } }
    static String money(double amount) { return "₱" + String.format(Locale.US, "%,.2f", amount); }
    // next ID, starts at P1001
    static String nextProductId() { int max = 1000; for (Product p : products) { try { max = Math.max(max, Integer.parseInt(p.getId().replaceAll("\\D", ""))); } catch (Exception ignored) {} } return "P" + (max + 1); }
    // save when the app closes
    @Override public void stop() { if (AccountData.isOpen()) { try { DataStore.saveProducts(products); } catch (IOException ignored) {} } }
    public static void main(String[] args) { launch(args); }
}