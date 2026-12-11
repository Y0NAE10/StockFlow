package com.example.stockflow;

import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;

import java.util.Optional;

public class OrderController {

 @FXML private Label lowStockSub;
 @FXML private TextField searchField;
 @FXML private VBox reorderContainer;
 @FXML private Button autoRemoveAllButton;

 // current filter: All, Urgent or Moderate
 private String filter = "All";

 @FXML
 public void initialize() {
  if (lowStockSub != null) {
   lowStockSub.setText(
           "Low-stock products and resources that need restocking"
   );
  }

  render();

  if (searchField != null) {
   searchField.textProperty().addListener(
           (observable, oldValue, newValue) -> render()
   );
  }
 }

 @FXML
 private void handleSearch() {
  render();
 }

 @FXML
 private void handleFilterAll() {
  filter = "All";
  render();
 }

 @FXML
 private void handleFilterUrgent() {
  filter = "Urgent";
  render();
 }

 @FXML
 private void handleFilterModerate() {
  filter = "Moderate";
  render();
 }

 @FXML
 private void handleAddToQueue() {
  HomeController.message(
          "Restock",
          "Use Mark as Restocked to update product or resource quantities."
  );
 }

 // One click turns auto-remove on or off for every item
 @FXML
 private void handleAutoRemoveAll() {
  boolean turnOn = !Settings.autoRemoveAll();
  Settings.setAutoRemoveAll(turnOn);
  Settings.save();

  HomeController.message(
          "Auto-remove all",
          turnOn
                  ? "Auto-remove is now ON for all items. Each item will disappear from Low Stock once its quantity is above the reorder level."
                  : "Auto-remove is now OFF for all items."
  );

  render();
 }

 // button shows ON when active
 private void updateAutoRemoveAllButton() {
  if (autoRemoveAllButton != null) {
   autoRemoveAllButton.setText(
           Settings.autoRemoveAll() ? "Auto-remove all: ON" : "Auto-remove all"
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

 @FXML
 private void handleSettings() {
  StockFlowApp.navigate(
          "settingspage.fxml",
          "StockPos | Settings",
          495, 765
  );
 }

 // rebuilds the low stock cards
 private void render() {
  updateAutoRemoveAllButton();

  if (reorderContainer == null) {
   return;
  }

  reorderContainer.getChildren().clear();
  reorderContainer.setFillWidth(true);
  reorderContainer.setMaxWidth(Double.MAX_VALUE);
  reorderContainer.setSpacing(12);

  String search = searchField == null
          ? ""
          : searchField.getText().trim().toLowerCase();

  int itemCount = 0;

  // Display low-stock products
  for (Product product : StockFlowApp.products) {
   int quantity = product.getStock();
   int limit = Settings.lowStockThreshold();

   // skip items above the limit
   if (quantity > limit) {
    continue;
   }

   // urgent is half the limit or less
   boolean urgent = quantity <= limit / 2;

   if (filter.equals("Urgent") && !urgent) {
    continue;
   }

   if (filter.equals("Moderate") && urgent) {
    continue;
   }

   String name = product.getName();
   String id = product.getId();

   // apply the search text
   if (!search.isBlank()
           && !name.toLowerCase().contains(search)
           && !id.toLowerCase().contains(search)) {
    continue;
   }

   addProductCard(product, urgent);
   itemCount++;
  }

  // Display low-stock resources
  for (ResourceItem resource : ResourceStore.all()) {
   int quantity = resource.getQuantity();
   int limit = resource.getReorderLevel();

   if (quantity > limit) {
    continue;
   }

   boolean urgent = quantity <= limit / 2;

   if (filter.equals("Urgent") && !urgent) {
    continue;
   }

   if (filter.equals("Moderate") && urgent) {
    continue;
   }

   String name = resource.getName();
   String id = resource.getId();
   String unit = resource.getUnit();
   String notes = resource.getNotes() == null
           ? ""
           : resource.getNotes();

   if (!search.isBlank()
           && !name.toLowerCase().contains(search)
           && !id.toLowerCase().contains(search)
           && !unit.toLowerCase().contains(search)
           && !notes.toLowerCase().contains(search)) {
    continue;
   }

   addResourceCard(resource, urgent);
   itemCount++;
  }

  if (itemCount == 0) {
   Label emptyLabel = new Label(
           "No low-stock products or resources found."
   );

   emptyLabel.getStyleClass().add("muted");
   emptyLabel.setWrapText(true);
   reorderContainer.getChildren().add(emptyLabel);
  }
 }

 // Product card
 private void addProductCard(Product product, boolean urgent) {
  VBox card = createCard();

  HBox heading = new HBox(8);
  heading.setAlignment(Pos.CENTER_LEFT);

  Label nameLabel = new Label(product.getName());
  nameLabel.getStyleClass().add("card-title");
  nameLabel.setWrapText(true);
  nameLabel.setMinWidth(0);
  HBox.setHgrow(nameLabel, Priority.ALWAYS);

  Label statusLabel = createStatusLabel(urgent);
  heading.getChildren().addAll(nameLabel, statusLabel);

  Label typeLabel = new Label("Product · " + product.getId());
  typeLabel.getStyleClass().add("muted");

  Label quantityLabel = new Label(
          "Current stock: " + product.getStock()
                  + " · Reorder level: "
                  + Settings.lowStockThreshold()
  );
  quantityLabel.getStyleClass().add("muted");
  quantityLabel.setWrapText(true);

  Rectangle divider = createDivider(card);

  Button restockButton = createRestockButton(
          "Mark as Restocked"
  );
  restockButton.setOnAction(
          event -> markProductRestocked(product)
  );

  HBox buttons = createButtonRow(restockButton);

  card.getChildren().addAll(
          heading,
          typeLabel,
          quantityLabel,
          divider,
          buttons
  );

  reorderContainer.getChildren().add(card);
 }

 // Resource card
 private void addResourceCard(ResourceItem resource, boolean urgent) {
  VBox card = createCard();

  HBox heading = new HBox(8);
  heading.setAlignment(Pos.CENTER_LEFT);

  Label nameLabel = new Label(resource.getName());
  nameLabel.getStyleClass().add("card-title");
  nameLabel.setWrapText(true);
  nameLabel.setMinWidth(0);
  HBox.setHgrow(nameLabel, Priority.ALWAYS);

  Label statusLabel = createStatusLabel(urgent);
  heading.getChildren().addAll(nameLabel, statusLabel);

  Label typeLabel = new Label("Resource · " + resource.getId());
  typeLabel.getStyleClass().add("muted");

  Label quantityLabel = new Label(
          "Current stock: " + resource.getQuantity()
                  + " " + resource.getUnit()
                  + " · Reorder level: "
                  + resource.getReorderLevel()
  );
  quantityLabel.getStyleClass().add("muted");
  quantityLabel.setWrapText(true);

  Rectangle divider = createDivider(card);

  Button restockButton = createRestockButton(
          "Mark as Restocked"
  );
  restockButton.setOnAction(
          event -> markResourceRestocked(resource)
  );

  HBox buttons = createButtonRow(restockButton);

  card.getChildren().addAll(
          heading,
          typeLabel,
          quantityLabel,
          divider,
          buttons
  );

  reorderContainer.getChildren().add(card);
 }

 // base card style
 private VBox createCard() {
  VBox card = new VBox(10);

  card.getStyleClass().add("product-card");
  card.setFillWidth(true);
  card.setMaxWidth(Double.MAX_VALUE);
  card.setMinWidth(0);

  card.setStyle(
          "-fx-padding: 17;" +
                  "-fx-spacing: 10;"
  );

  return card;
 }

 // red badge or yellow badge
 private Label createStatusLabel(boolean urgent) {
  Label status = new Label(
          urgent ? "Urgent restock" : "Low stock"
  );

  status.getStyleClass().addAll(
          "badge",
          urgent ? "badge-urgent" : "badge-low"
  );

  status.setWrapText(true);
  status.setMaxWidth(125);

  return status;
 }

 // Divider without max()
 private Rectangle createDivider(VBox card) {
  Rectangle divider = new Rectangle();

  divider.setHeight(1);
  divider.widthProperty().bind(
          card.widthProperty().subtract(34)
  );
  divider.setStyle("-fx-fill: #2b3c53;");

  return divider;
 }

 // Consistent button styling
 private Button createRestockButton(String text) {
  Button button = new Button(text);

  button.setMinWidth(0);
  button.setPrefWidth(1);
  button.setMaxWidth(Double.MAX_VALUE);

  button.setMinHeight(65);
  button.setPrefHeight(70);
  button.setWrapText(true);

  button.setStyle(
          "-fx-background-color: #26364b;" +
                  "-fx-text-fill: #e2e8f0;" +
                  "-fx-font-size: 14px;" +
                  "-fx-font-weight: bold;" +
                  "-fx-background-radius: 17;" +
                  "-fx-padding: 8 5;" +
                  "-fx-cursor: hand;"
  );

  return button;
 }

 // Second button explains auto-remove
 // Full-width restock button
 private HBox createButtonRow(Button restockButton) {
  HBox buttons = new HBox(10);

  buttons.setAlignment(Pos.CENTER);
  buttons.setFillHeight(true);
  buttons.setMaxWidth(Double.MAX_VALUE);
  buttons.setMinWidth(0);

  restockButton.setMinWidth(0);
  restockButton.setMaxWidth(Double.MAX_VALUE);
  HBox.setHgrow(restockButton, Priority.ALWAYS);

  buttons.getChildren().add(restockButton);

  return buttons;
 }

 // Restock a product
 private void markProductRestocked(Product product) {
  TextInputDialog dialog = new TextInputDialog("1");

  dialog.setTitle("Mark as Restocked");
  dialog.setHeaderText("Restock " + product.getName());
  dialog.setContentText("Quantity received:");

  Optional<String> result = dialog.showAndWait();

  if (result.isEmpty()) {
   return;
  }

  try {
   int amount = Integer.parseInt(result.get().trim());

   if (amount <= 0) {
    showMessage(
            "Invalid quantity",
            "Please enter a quantity greater than zero."
    );
    return;
   }

   // add the received amount
   product.setStock(product.getStock() + amount);
   StockFlowApp.saveProducts();

   render();

   // check if it left the low stock list
   if (product.getStock() > Settings.lowStockThreshold()) {
    showMessage(
            "Restocked",
            product.getName()
                    + " has been removed from Low Stock."
    );
   } else {
    showMessage(
            "Stock updated",
            product.getName()
                    + " still needs more stock."
    );
   }

  } catch (NumberFormatException e) {
   showMessage(
           "Invalid quantity",
           "Please enter a valid whole number."
   );
  }
 }

 // Restock a resource
 private void markResourceRestocked(ResourceItem resource) {
  TextInputDialog dialog = new TextInputDialog("1");

  dialog.setTitle("Mark as Restocked");
  dialog.setHeaderText("Restock " + resource.getName());
  dialog.setContentText("Quantity received:");

  Optional<String> result = dialog.showAndWait();

  if (result.isEmpty()) {
   return;
  }

  try {
   int amount = Integer.parseInt(result.get().trim());

   if (amount <= 0) {
    showMessage(
            "Invalid quantity",
            "Please enter a quantity greater than zero."
    );
    return;
   }

   // add the received amount
   resource.setQuantity(resource.getQuantity() + amount);
   ResourceStore.save();

   render();

   // check if it left the low stock list
   if (resource.getQuantity() > resource.getReorderLevel()) {
    showMessage(
            "Restocked",
            resource.getName()
                    + " has been removed from Low Stock."
    );
   } else {
    showMessage(
            "Stock updated",
            resource.getName()
                    + " still needs more stock."
    );
   }

  } catch (NumberFormatException e) {
   showMessage(
           "Invalid quantity",
           "Please enter a valid whole number."
   );
  }
 }

 private void showMessage(String title, String message) {
  HomeController.message(title, message);
 }
}