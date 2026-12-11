package com.example.stockflow;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/** Sales performance dashboard from saved transactions. */
public class PerformanceController {
    @FXML private Label todayTotal;
    @FXML private Label monthTotal;
    @FXML private Label transactionCount;
    @FXML private Label averageSale;
    @FXML private Label allTimeTotal;
    @FXML private Label lastUpdated;
    @FXML private Label periodLabel;
    @FXML private Label bestSellerNote;
    @FXML private TableView<BestSellerRow> bestSellerTable;
    @FXML private TableColumn<BestSellerRow, Number> rankColumn;
    @FXML private TableColumn<BestSellerRow, String> productColumn;
    @FXML private TableColumn<BestSellerRow, Number> unitsColumn;

    // text used for the export file
    private String currentReport = "";

    @FXML public void initialize() {
        // link columns to row fields
        rankColumn.setCellValueFactory(data -> data.getValue().rankProperty());
        productColumn.setCellValueFactory(data -> data.getValue().productProperty());
        unitsColumn.setCellValueFactory(data -> data.getValue().unitsProperty());
        refreshReport();
    }

    @FXML private void refreshReport() {
        // work on a copy of sales
        List<Sale> sales = new ArrayList<>(StockFlowApp.sales);
        LocalDate today = LocalDate.now();
        YearMonth month = YearMonth.now();

        // total of today
        double todaySum = sales.stream()
                .filter(s -> s.getDateTime() != null && s.getDateTime().toLocalDate().equals(today))
                .mapToDouble(Sale::getTotal).sum();
        // total of this month
        double monthSum = sales.stream()
                .filter(s -> s.getDateTime() != null && YearMonth.from(s.getDateTime()).equals(month))
                .mapToDouble(Sale::getTotal).sum();
        double total = sales.stream().mapToDouble(Sale::getTotal).sum();
        // average per transaction
        double average = sales.isEmpty() ? 0 : total / sales.size();

        todayTotal.setText(StockFlowApp.money(todaySum));
        monthTotal.setText(StockFlowApp.money(monthSum));
        transactionCount.setText(String.valueOf(sales.size()));
        averageSale.setText(StockFlowApp.money(average));
        allTimeTotal.setText(StockFlowApp.money(total));
        periodLabel.setText(today.toString() + " · " + month.toString());
        lastUpdated.setText("Updated " + LocalDateTime.now().toString().replace('T', ' '));

        // units sold per product
        Map<String, Integer> unitsByProduct = new HashMap<>();
        // Sale summaries look like "Product Name x2, Another Product x1"
        Pattern itemPattern = Pattern.compile("^(.+?)\\s+x(\\d+)$");
        for (Sale sale : sales) {
            String summary = sale.getItemsSummary();
            if (summary == null || summary.isBlank()) continue;
            // split the items by comma
            for (String item : summary.split(",\\s*")) {
                Matcher matcher = itemPattern.matcher(item.trim());
                if (matcher.matches()) {
                    try {
                        unitsByProduct.merge(matcher.group(1).trim(),
                                Integer.parseInt(matcher.group(2)), Integer::sum);
                    } catch (NumberFormatException ignored) { }
                }
            }
        }

        // top 10 by units, ties by name
        List<Map.Entry<String, Integer>> entries = new ArrayList<>(unitsByProduct.entrySet());
        // our own sort (Insertion Sort for small lists, Quick Sort for larger ones)
        List<Map.Entry<String, Integer>> ranked = Algorithms.sort(entries, (a, b) -> {
            int c = Integer.compare(b.getValue(), a.getValue());
            return c != 0 ? c : a.getKey().compareToIgnoreCase(b.getKey());
        });
        List<Map.Entry<String, Integer>> best = new ArrayList<>(ranked.subList(0, Math.min(10, ranked.size())));

        bestSellerTable.getItems().clear();
        int rank = 1;
        for (Map.Entry<String, Integer> entry : best) {
            bestSellerTable.getItems().add(new BestSellerRow(rank++, entry.getKey(), entry.getValue()));
        }
        bestSellerNote.setText(best.isEmpty()
                ? "No item-level sales data is available yet. Complete a sale to populate this ranking."
                : "Showing " + best.size() + " product(s), ranked by recorded units sold.");

        // build the text report
        StringBuilder report = new StringBuilder();
        report.append("STOCKPOS — SALES PERFORMANCE REPORT\n");
        report.append("Generated: ").append(LocalDateTime.now().toString().replace('T', ' ')).append("\n");
        report.append("Today's sales: ").append(StockFlowApp.money(todaySum)).append("\n");
        report.append("This month's sales: ").append(StockFlowApp.money(monthSum)).append("\n");
        report.append("All-time recorded sales: ").append(StockFlowApp.money(total)).append("\n");
        report.append("Transactions: ").append(sales.size()).append("\n");
        report.append("Average transaction: ").append(StockFlowApp.money(average)).append("\n\n");
        report.append("BEST-SELLING PRODUCTS (by recorded units)\n");
        if (best.isEmpty()) report.append("No item-level sales data available yet. Complete a sale to populate this section.\n");
        else {
            int position = 1;
            for (Map.Entry<String, Integer> entry : best) {
                report.append(position++).append(". ").append(entry.getKey())
                        .append(" — ").append(entry.getValue()).append(" unit(s)\n");
            }
        }
        report.append("\nNote: Product ranking is derived from item summaries stored in completed sales.\n");
        // translate if Filipino
        currentReport = I18n.t(report.toString());
    }

    // saves the report as a txt file
    @FXML private void exportReport() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle(I18n.t("Save Sales Performance Report"));
        chooser.setInitialFileName("StockPos-Sales-Report-" + LocalDate.now() + ".txt");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter(I18n.t("Text Report (*.txt)"), "*.txt"));
        File file = chooser.showSaveDialog(StockFlowApp.stage);
        if (file == null) return;
        try {
            Files.writeString(file.toPath(), currentReport, StandardCharsets.UTF_8);
            HomeController.message("Report saved", "Sales report saved to:\n" + file.getAbsolutePath());
        } catch (IOException ex) {
            HomeController.message("Export failed", "Could not save the report: " + ex.getMessage());
        }
    }

    @FXML private void handleHome() {
        StockFlowApp.navigate("homepage.fxml", "StockPos | Home", 495, 765);
    }

    @FXML private void handleSalesHistory() {
        StockFlowApp.navigate("salespage.fxml", "StockPos | Sales History", 900, 650);
    }

    // row model for the table
    public static class BestSellerRow {
        private final SimpleIntegerProperty rank;
        private final SimpleStringProperty product;
        private final SimpleIntegerProperty units;
        public BestSellerRow(int rank, String product, int units) {
            this.rank = new SimpleIntegerProperty(rank);
            this.product = new SimpleStringProperty(product);
            this.units = new SimpleIntegerProperty(units);
        }
        public SimpleIntegerProperty rankProperty() { return rank; }
        public SimpleStringProperty productProperty() { return product; }
        public SimpleIntegerProperty unitsProperty() { return units; }
    }
}