package com.example.stockflow;

import javafx.fxml.FXML;
import javafx.scene.Cursor;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;
import javafx.scene.paint.ImagePattern;
import javafx.scene.shape.Circle;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

public class ProfileController {

 // allowed photo types
 private static final String[] PHOTO_TYPES = {"png", "jpg", "jpeg", "gif"};

 @FXML private Circle avatarCircle;
 @FXML private Label usernameLabel;

 @FXML
 public void initialize() {
  // Show the signed-in username
  usernameLabel.setText(StockFlowApp.currentUser.isBlank() ? "Username" : StockFlowApp.currentUser);
  avatarCircle.setCursor(Cursor.HAND);   // hand cursor over the picture
  loadPhoto();
 }

 // profile picture

 @FXML
 private void handleChangePhoto() {
  FileChooser chooser = new FileChooser();
  chooser.setTitle(I18n.t("Choose a profile picture"));
  chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter(
          I18n.t("Images"), "*.png", "*.jpg", "*.jpeg", "*.gif"));

  File chosen = chooser.showOpenDialog(StockFlowApp.stage);
  if (chosen == null) return;

  String name = chosen.getName().toLowerCase(Locale.ROOT);
  String type = name.substring(name.lastIndexOf('.') + 1);
  boolean allowed = false;
  for (String t : PHOTO_TYPES) if (t.equals(type)) allowed = true;
  if (!allowed) {
   HomeController.message("Invalid image", "Please choose a PNG, JPG or GIF image.");
   return;
  }

  try {
   byte[] picture = Files.readAllBytes(chosen.toPath());   // read first, the saved photo may be the one picked
   // keep only one photo per account
   deletePhotoFiles();
   Files.write(AccountData.file("profile." + type), picture);
   loadPhoto();
  } catch (IOException ex) {
   HomeController.message("Could not save photo", ex.getMessage());
  }
 }

 @FXML
 private void handleRemovePhoto() {
  try {
   deletePhotoFiles();
  } catch (IOException ignored) { }
  avatarCircle.setFill(Color.web("#e1f5ec"));
 }

 // deletes the saved photo of any type
 private void deletePhotoFiles() throws IOException {
  for (String t : PHOTO_TYPES) Files.deleteIfExists(AccountData.file("profile." + t));
 }

 // shows the saved photo or the default color
 private void loadPhoto() {
  for (String t : PHOTO_TYPES) {
   Path file = AccountData.file("profile." + t);
   if (!Files.exists(file)) continue;

   Image source = new Image(file.toUri().toString(), 600, 600, true, true);
   if (source.isError() || source.getWidth() <= 0) continue;

   // crop the middle square for the round frame
   int side = (int) Math.min(source.getWidth(), source.getHeight());
   int x = (int) ((source.getWidth() - side) / 2);
   int y = (int) ((source.getHeight() - side) / 2);
   avatarCircle.setFill(new ImagePattern(new WritableImage(source.getPixelReader(), x, y, side, side)));
   return;
  }
  avatarCircle.setFill(Color.web("#e1f5ec"));
 }


 @FXML
 private void handleSettings() {
  StockFlowApp.navigate("settingspage.fxml", "StockPos | Settings", 495, 765);
 }

 @FXML
 private void handleHome() {
  StockFlowApp.navigate("homepage.fxml", "StockPos | Home", 495, 765);
 }

 @FXML
 private void handleProducts() {
  StockFlowApp.navigate("productpage.fxml", "StockPos | Products", 495, 765);
 }

 @FXML
 private void handleOrders() {
  StockFlowApp.navigate("orderpage.fxml", "StockPos | Orders", 495, 765);
 }

 @FXML
 private void handleInventory() {
  StockFlowApp.navigate("inventorypage.fxml", "StockPos | Inventory", 495, 765);
 }

 @FXML
 private void handleResources() {
  StockFlowApp.navigate("Resourcespage.fxml", "StockPos | Resources", 495, 765);
 }

 @FXML
 private void handlePerformance() {
  StockFlowApp.navigate("performancepage.fxml", "StockPos | Sales Performance", 900, 700);
 }

 @FXML
 private void handleProfile() {
  StockFlowApp.navigate(
          "profilepage.fxml",
          "StockPos | Profile",
          495, 765
  );
 }
}