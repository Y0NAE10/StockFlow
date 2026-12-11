package com.example.stockflow;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.Optional;

public class ResourcesController {

    @FXML private TextField searchField;
    @FXML private Label summaryLabel;
    @FXML private VBox resourceContainer;

    @FXML
    public void initialize() {
        showResources(ResourceStore.all());

        if (searchField != null) {
            searchField.textProperty().addListener(
                    (observable, oldValue, newValue) -> handleSearch()
            );
        }
    }

    @FXML
    private void handleProfile() {
        StockFlowApp.navigate(
                "profilepage.fxml",
                "StockPos | Profile",
                495,
                765
        );
    }

    @FXML
    private void handleHome() {
        StockFlowApp.navigate(
                "homepage.fxml",
                "StockPos | Home",
                495,
                765
        );
    }

    @FXML private void handleSettings(){
        StockFlowApp.navigate(
            "settingspage.fxml",
            "StockPos | Settings",
            495,
            765
        );
    }

    @FXML
    private void handleSearch() {
        String search = searchField == null
                ? ""
                : searchField.getText().trim().toLowerCase();

        // filter by name, ID, unit or notes
        List<ResourceItem> filtered = ResourceStore.all().stream()
                .filter(resource ->
                        resource.getName().toLowerCase().contains(search)
                                || resource.getId().toLowerCase().contains(search)
                                || resource.getUnit().toLowerCase().contains(search)
                                || resource.getNotes().toLowerCase().contains(search))
                .toList();

        showResources(filtered);
    }

    @FXML
    private void handleAdd() {
        TextInputDialog nameDialog = new TextInputDialog();
        nameDialog.setTitle("Add Resource");
        nameDialog.setHeaderText("Add a new store resource");
        nameDialog.setContentText("Resource name:");

        Optional<String> name = nameDialog.showAndWait();

        if (name.isEmpty() || name.get().isBlank()) {
            return;
        }

        TextInputDialog unitDialog = new TextInputDialog("pcs");
        unitDialog.setTitle("Add Resource");
        unitDialog.setHeaderText("Resource unit");
        unitDialog.setContentText("Unit (pcs, rolls, packs, etc.):");

        Optional<String> unit = unitDialog.showAndWait();

        if (unit.isEmpty() || unit.get().isBlank()) {
            return;
        }

        TextInputDialog quantityDialog = new TextInputDialog("0");
        quantityDialog.setTitle("Add Resource");
        quantityDialog.setHeaderText("Current quantity");
        quantityDialog.setContentText("Quantity:");

        Optional<String> quantityText = quantityDialog.showAndWait();

        if (quantityText.isEmpty()) {
            return;
        }

        TextInputDialog reorderDialog = new TextInputDialog("3");
        reorderDialog.setTitle("Add Resource");
        reorderDialog.setHeaderText("Restocking level");
        reorderDialog.setContentText("Reorder level:");

        Optional<String> reorderText = reorderDialog.showAndWait();

        if (reorderText.isEmpty()) {
            return;
        }

        TextInputDialog notesDialog = new TextInputDialog();
        notesDialog.setTitle("Add Resource");
        notesDialog.setHeaderText("Additional information");
        notesDialog.setContentText("Notes (optional):");

        Optional<String> notes = notesDialog.showAndWait();

        if (notes.isEmpty()) {
            return;
        }

        try {
            int quantity = Integer.parseInt(quantityText.get().trim());
            int reorderLevel = Integer.parseInt(reorderText.get().trim());

            if (quantity < 0 || reorderLevel < 0) {
                showError("Quantity and reorder level cannot be negative.");
                return;
            }

            ResourceItem resource = new ResourceItem(
                    ResourceStore.nextId(),
                    name.get().trim(),
                    unit.get().trim(),
                    quantity,
                    reorderLevel,
                    notes.get().trim()
            );

            ResourceStore.all().add(resource);
            ResourceStore.save();

            handleSearch();

        } catch (NumberFormatException e) {
            showError(
                    "Please enter valid whole numbers for quantity and reorder level."
            );
        }
    }

    // draws one card per resource
    private void showResources(List<ResourceItem> resources) {
        resourceContainer.getChildren().clear();
        resourceContainer.setSpacing(10);
        resourceContainer.setFillWidth(true);

        summaryLabel.setText(resources.size() + " resource(s)");

        if (resources.isEmpty()) {
            Label emptyLabel = new Label("No resources found.");
            emptyLabel.getStyleClass().add("resource-empty");

            resourceContainer.getChildren().add(emptyLabel);
            return;
        }

        for (ResourceItem resource : resources) {
            VBox card = new VBox(10);

            card.setMaxWidth(Double.MAX_VALUE);
            card.getStyleClass().add("resource-card");

            Label nameLabel = new Label(resource.getName());
            nameLabel.setWrapText(true);
            nameLabel.getStyleClass().add("resource-name");

            Label idLabel = new Label("ID: " + resource.getId());
            idLabel.getStyleClass().add("resource-id");

            Label quantityLabel = new Label(
                    "Current stock: " + resource.getQuantity()
                            + " " + resource.getUnit()
            );
            quantityLabel.getStyleClass().add("resource-text");

            Label reorderLabel = new Label(
                    "Reorder level: " + resource.getReorderLevel()
            );
            reorderLabel.getStyleClass().add("resource-text");

            Label statusLabel;

            if (resource.getQuantity() <= resource.getReorderLevel()) {
                statusLabel = new Label("Low stock");
                statusLabel.getStyleClass().addAll("resource-status", "resource-status-low");
            } else {
                statusLabel = new Label("Stock available");
                statusLabel.getStyleClass().addAll("resource-status", "resource-status-ok");
            }

            Label notesLabel = new Label(
                    resource.getNotes().isBlank()
                            ? "Notes: None"
                            : "Notes: " + resource.getNotes()
            );
            notesLabel.setWrapText(true);
            notesLabel.getStyleClass().add("resource-notes");

            // Add stock button
            Button addStockButton = createButton("Add Stock", false);
            addStockButton.setOnAction(
                    event -> addStock(resource)
            );

            // Edit current stock button
            Button editStockButton = createButton("Edit Stock", false);
            editStockButton.setOnAction(
                    event -> editStock(resource)
            );

            // Delete resource button
            Button deleteButton = createButton("Delete", true);
            deleteButton.setOnAction(
                    event -> deleteResource(resource)
            );

            HBox buttons = new HBox(8);
            buttons.setFillHeight(true);

            addStockButton.setMaxWidth(Double.MAX_VALUE);
            editStockButton.setMaxWidth(Double.MAX_VALUE);
            deleteButton.setMaxWidth(Double.MAX_VALUE);

            HBox.setHgrow(addStockButton, Priority.ALWAYS);
            HBox.setHgrow(editStockButton, Priority.ALWAYS);
            HBox.setHgrow(deleteButton, Priority.ALWAYS);

            buttons.getChildren().addAll(
                    addStockButton,
                    editStockButton,
                    deleteButton
            );

            card.getChildren().addAll(
                    nameLabel,
                    idLabel,
                    quantityLabel,
                    reorderLabel,
                    statusLabel,
                    notesLabel,
                    buttons
            );

            resourceContainer.getChildren().add(card);
        }
    }

    private Button createButton(String text, boolean danger) {
        Button button = new Button(text);

        button.getStyleClass().add(danger ? "resource-btn-danger" : "resource-btn");

        return button;
    }

    // Add to the existing quantity
    private void addStock(ResourceItem resource) {
        TextInputDialog dialog = new TextInputDialog("1");

        dialog.setTitle("Add Stock");
        dialog.setHeaderText("Add stock for " + resource.getName());
        dialog.setContentText("Quantity to add:");

        Optional<String> result = dialog.showAndWait();

        if (result.isEmpty()) {
            return;
        }

        try {
            int amount = Integer.parseInt(result.get().trim());

            if (amount <= 0) {
                showError("Please enter a quantity greater than zero.");
                return;
            }

            resource.setQuantity(resource.getQuantity() + amount);

            ResourceStore.save();
            handleSearch();

        } catch (NumberFormatException e) {
            showError("Please enter a valid whole number.");
        }
    }

    // Set the current quantity directly
    private void editStock(ResourceItem resource) {
        TextInputDialog dialog = new TextInputDialog(
                String.valueOf(resource.getQuantity())
        );

        dialog.setTitle("Edit Stock");
        dialog.setHeaderText(
                "Edit current stock for " + resource.getName()
        );
        dialog.setContentText("New current quantity:");

        Optional<String> result = dialog.showAndWait();

        if (result.isEmpty()) {
            return;
        }

        try {
            int quantity = Integer.parseInt(result.get().trim());

            if (quantity < 0) {
                showError("Stock quantity cannot be negative.");
                return;
            }

            resource.setQuantity(quantity);

            ResourceStore.save();
            handleSearch();

        } catch (NumberFormatException e) {
            showError("Please enter a valid whole number.");
        }
    }

    // Delete the resource after confirmation
    private void deleteResource(ResourceItem resource) {
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);

        confirmation.setTitle("Delete Resource");
        confirmation.setHeaderText(
                "Delete " + resource.getName() + "?"
        );
        confirmation.setContentText(
                "This resource will be removed from your Resources list."
        );

        Optional<ButtonType> result = confirmation.showAndWait();

        if (result.isPresent()
                && result.get() == ButtonType.OK) {

            ResourceStore.all().remove(resource);
            ResourceStore.save();

            handleSearch();
        }
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);

        alert.setTitle("Invalid Input");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}