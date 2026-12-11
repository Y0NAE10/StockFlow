package com.example.stockflow;

import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Inventory page: a read-only stock report.
 * Lists products to restock and the units needed to reach the target (twice the low-stock level).
 *
 * Uses an ArrayList sorted by stock (lowest first) with Insertion Sort or Quick Sort.
 */
public class InventoryController {

    // bar colors
    private static final String RED = "#ef4444";
    private static final String YELLOW = "#f59e0b";

    @FXML private TextField searchField;
    @FXML private Label totalItemsLabel;
    @FXML private Label stockValueLabel;
    @FXML private Label toRestockLabel;
    @FXML private Label unitsNeededLabel;
    @FXML private VBox stockContainer;

    @FXML
    public void initialize() {
        // search as you type
        searchField.textProperty().addListener((observable, oldValue, newValue) -> render());
        render();
    }

    // navigation

    @FXML
    private void handleProfile() {
        StockFlowApp.navigate("profilepage.fxml", "StockPos | Profile", 495, 765);
    }

    @FXML
    private void handleHome() {
        StockFlowApp.navigate("homepage.fxml", "StockPos | Home", 495, 765);
    }

    @FXML private void handleSettings(){StockFlowApp.navigate("settingspage.fxml","StockPos | Settings",495,765);}
    // page

    private void render() {
        int limit = Settings.lowStockThreshold();
        int target = Math.max(1, limit * 2);   // restock target per item

        updateSummary(limit, target);

        // products that need restock
        List<Product> toRestock = new ArrayList<>();

        String search = searchField == null || searchField.getText() == null
                ? ""
                : searchField.getText().trim().toLowerCase(Locale.ROOT);

        for (Product product : StockFlowApp.products) {
            boolean needsRestock = product.getStock() <= limit;
            if (needsRestock && (search.isEmpty() || matches(product, search))) {
                toRestock.add(product);
            }
        }

        // Lowest stock first, ties by name
        List<Product> ordered = Algorithms.sort(toRestock, Algorithms.BY_STOCK_THEN_NAME);

        stockContainer.getChildren().clear();

        if (ordered.isEmpty()) {
            Label empty = new Label(search.isEmpty()
                    ? "All products are well stocked."
                    : "No products found.");
            empty.getStyleClass().add("muted");
            stockContainer.getChildren().add(empty);
            return;
        }

        for (Product product : ordered) {
            stockContainer.getChildren().add(createRow(product, limit, target));
        }
    }

    // match by name, ID or category
    private boolean matches(Product product, String search) {
        return product.getName().toLowerCase(Locale.ROOT).contains(search)
                || product.getId().toLowerCase(Locale.ROOT).contains(search)
                || product.getCategory().toLowerCase(Locale.ROOT).contains(search);
    }

    // numbers at the top
    private void updateSummary(int limit, int target) {
        int total = StockFlowApp.products.size();
        double value = 0;
        int toRestock = 0;
        int unitsNeeded = 0;

        for (Product product : StockFlowApp.products) {
            value += product.getPrice() * product.getStock();
            if (product.getStock() <= limit) {
                toRestock++;
                // units needed to reach the target
                unitsNeeded += Math.max(0, target - product.getStock());
            }
        }

        totalItemsLabel.setText(String.valueOf(total));
        stockValueLabel.setText(money(value));
        toRestockLabel.setText(String.valueOf(toRestock));
        unitsNeededLabel.setText(String.valueOf(unitsNeeded));
    }

    // one card per product
    private VBox createRow(Product product, int limit, int target) {
        int stock = product.getStock();
        int needed = Math.max(0, target - stock);

        VBox card = new VBox(8);
        card.getStyleClass().add("product-card");

        // name + status badge
        Label name = new Label(product.getName());
        name.getStyleClass().add("card-title");
        name.setWrapText(true);
        name.setMinWidth(0);
        HBox.setHgrow(name, Priority.ALWAYS);

        Label badge = new Label();
        badge.getStyleClass().add("badge");
        String barColor;
        // badge text and bar color depend on stock
        if (stock <= 0) {
            badge.setText("Out of stock");
            badge.getStyleClass().add("badge-urgent");
            barColor = RED;
        } else if (stock <= limit / 2) {
            badge.setText("Urgent: " + stock + " left");
            badge.getStyleClass().add("badge-urgent");
            barColor = RED;
        } else {
            badge.setText("Low: " + stock + " left");
            badge.getStyleClass().add("badge-low");
            barColor = YELLOW;
        }

        HBox heading = new HBox(8, name, badge);
        heading.setAlignment(Pos.CENTER_LEFT);

        Label meta = new Label(product.getId() + " \u2022 " + product.getCategory());
        meta.getStyleClass().add("muted");

        // stock bar (full = target)
        ProgressBar bar = new ProgressBar(Math.min(1.0, stock / (double) target));
        bar.setMaxWidth(Double.MAX_VALUE);
        bar.setStyle("-fx-accent: " + barColor + ";");

        // units needed
        Label need = new Label("Need: " + needed + " more");
        need.getStyleClass().add("price-label");

        Label targetLabel = new Label("Target " + target);
        targetLabel.getStyleClass().add("muted");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox footer = new HBox(8, need, spacer, targetLabel);
        footer.setAlignment(Pos.CENTER_LEFT);

        card.getChildren().addAll(heading, meta, bar, footer);
        return card;
    }

    private static String money(double amount) {
        return String.format("\u20B1%,.2f", amount);
    }
}
