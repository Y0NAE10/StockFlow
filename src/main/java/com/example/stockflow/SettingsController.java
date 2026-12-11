package com.example.stockflow;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.io.IOException;

/** Controller for settingspage.fxml (Settings screen). */
public class SettingsController {

    @FXML private Label storeLabel;

    // show store name and user
    @FXML public void initialize() {
        if (storeLabel != null && !Settings.storeName().isBlank())
            storeLabel.setText(Settings.storeName() + (StockFlowApp.currentUser.isBlank() ? "" : "  \u2022  signed in as " + StockFlowApp.currentUser));
    }

    // Navigation
    @FXML private void handleProfile() { StockFlowApp.navigate("profilepage.fxml", "StockPos | Profile", 495, 765); }
    @FXML private void handleHome()    { StockFlowApp.navigate("homepage.fxml", "StockPos | Home", 495, 765); }
    @FXML
    private void handleSettings() {
        StockFlowApp.navigate(
                "settingspage.fxml",
                "StockPos | Settings",
                495, 765
        );
    }

    @FXML private void handleLogOut() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Log Out");
        alert.setHeaderText("Are you sure you want to log out?");
        alert.setContentText("You will return to the sign-in screen.");
        styleDialog(alert.getDialogPane());
        ButtonType yes = new ButtonType("Yes");
        ButtonType no = new ButtonType("No", ButtonBar.ButtonData.CANCEL_CLOSE);
        alert.getButtonTypes().setAll(yes, no);
        if (alert.showAndWait().orElse(no) == yes) {
            StockFlowApp.closeAccount();   // save and clear this account's data
            StockFlowApp.navigate("login.fxml", "StockPos | Sign In", 495, 650);
        }
    }

    // Notification
    @FXML private void handleNotifications() {
        CheckBox alerts = new CheckBox("Show low-stock alerts on the Home screen");
        alerts.setSelected(Settings.lowStockAlerts());

        // spinner for the low stock level
        Spinner<Integer> threshold = new Spinner<>(1, 100, Settings.lowStockThreshold());
        threshold.setPrefWidth(100);

        VBox box = form("Notification",
                alerts,
                caption("Low-stock level (units or fewer)"), threshold,
                hint("This level is also used by the Low Stock / Order screen."));

        ButtonType save = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        Dialog<ButtonType> d = dialog(box, save, ButtonType.CANCEL);
        if (d.showAndWait().orElse(ButtonType.CANCEL) == save) {
            Settings.setLowStockAlerts(alerts.isSelected());
            Settings.setLowStockThreshold(threshold.getValue());
            Settings.save();
        }
    }

    // Account & Security (change password)
    @FXML private void handleAccountSecurity() {
        String user = StockFlowApp.currentUser;
        if (user.isBlank()) { HomeController.message("Account & Security", "No signed-in account found. Please log out and sign in again."); return; }

        PasswordField current = new PasswordField();
        PasswordField newPass = new PasswordField();
        PasswordField confirm = new PasswordField();
        Label error = new Label();
        error.getStyleClass().add("error-label");
        error.setWrapText(true);

        VBox box = form("Account & Security",
                hint("Signed in as: " + user),
                caption("Current password"), current,
                caption("New password (at least 4 characters)"), newPass,
                caption("Confirm new password"), confirm,
                error);

        ButtonType save = new ButtonType("Change password", ButtonBar.ButtonData.OK_DONE);
        Dialog<ButtonType> d = dialog(box, save, ButtonType.CANCEL);

        // Keep the window open when something is wrong
        Button saveBtn = (Button) d.getDialogPane().lookupButton(save);
        saveBtn.addEventFilter(ActionEvent.ACTION, ev -> {
            try {
                if (!AuthStore.authenticate(user, current.getText())) { error.setText("Current password is incorrect."); ev.consume(); return; }
                if (newPass.getText().length() < 4)                   { error.setText("New password must be at least 4 characters."); ev.consume(); return; }
                if (!newPass.getText().equals(confirm.getText()))     { error.setText("New passwords do not match."); ev.consume(); return; }
                // all good, save the new password
                AuthStore.changePassword(user, newPass.getText());
            } catch (IOException e) {
                error.setText("Could not save: " + e.getMessage());
                ev.consume();
            }
        });
        if (d.showAndWait().orElse(ButtonType.CANCEL) == save) HomeController.message("Account & Security", "Your password was changed.");
    }

    // Business Information
    @FXML private void handleBusinessInformation() {
        TextField name = new TextField(Settings.storeName());
        name.setPromptText("e.g. Maria's Sari-Sari Store");
        TextField address = new TextField(Settings.storeAddress());
        address.setPromptText("Street, city");

        VBox box = form("Business Information",
                caption("Store name"), name,
                caption("Address"), address,
                hint("Products registered: " + StockFlowApp.products.size()
                        + "   \u2022   Transactions recorded: " + StockFlowApp.sales.size()));

        ButtonType save = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        Dialog<ButtonType> d = dialog(box, save, ButtonType.CANCEL);
        if (d.showAndWait().orElse(ButtonType.CANCEL) == save) {
            Settings.setStoreName(name.getText());
            Settings.setStoreAddress(address.getText());
            Settings.save();
            initialize(); // refresh the banner text
        }
    }

    // System Preferences (Light / Dark mode)
    @FXML private void handleSystemPreferences() {
        ToggleGroup mode = new ToggleGroup();
        RadioButton light = new RadioButton("Light mode");
        RadioButton dark = new RadioButton("Dark mode");
        light.setToggleGroup(mode);
        dark.setToggleGroup(mode);
        (Settings.darkMode() ? dark : light).setSelected(true);

        ComboBox<String> payment = new ComboBox<>();
        payment.getItems().setAll("Cash", "GCash");
        payment.setValue(Settings.defaultPayment());
        payment.setMaxWidth(Double.MAX_VALUE);

        VBox box = form("System Preferences",
                caption("Appearance"), light, dark,
                caption("Default payment method at Point of Sale"), payment,
                hint("Currency: Philippine Peso (\u20B1)"));

        ButtonType save = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        Dialog<ButtonType> d = dialog(box, save, ButtonType.CANCEL);
        if (d.showAndWait().orElse(ButtonType.CANCEL) == save) {
            boolean wantDark = dark.isSelected();
            boolean changed = wantDark != Settings.darkMode();
            Settings.setDarkMode(wantDark);
            Settings.setDefaultPayment(payment.getValue());
            Settings.save();
            // Reload this page to show the new look
            if (changed) StockFlowApp.navigate("settingspage.fxml", "StockPos | Settings", 495, 765);
        }
    }

    // Languages
    @FXML private void handleLanguages() {
        ToggleGroup group = new ToggleGroup();
        RadioButton english = new RadioButton("English");
        RadioButton filipino = new RadioButton("Filipino");
        english.setToggleGroup(group);
        filipino.setToggleGroup(group);
        (I18n.isFilipino() ? filipino : english).setSelected(true);

        VBox box = form("Languages",
                hint("Choose the language used in the app."),
                english, filipino);

        ButtonType save = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        Dialog<ButtonType> d = dialog(box, save, ButtonType.CANCEL);
        if (d.showAndWait().orElse(ButtonType.CANCEL) == save) {
            String chosen = filipino.isSelected() ? Settings.FILIPINO : Settings.ENGLISH;
            if (!chosen.equals(Settings.language())) {
                Settings.setLanguage(chosen);
                Settings.save();
                // Reload this page to show the new language
                StockFlowApp.navigate("settingspage.fxml", "StockPos | Settings", 495, 765);
            }
        }
    }

    // Help & Support
    @FXML private void handleHelpSupport() {
        VBox box = form("Help & Support",
                hint("\u2022 Point of Sale \u2013 record customer purchases"),
                hint("\u2022 Products \u2013 add items and update stock"),
                hint("\u2022 Low Stock \u2013 review items to restock"),
                hint("\u2022 Performance \u2013 see sales totals and best sellers"));
        dialog(box, ButtonType.CLOSE).showAndWait();
    }

    // helpers for the pop-up windows
    private static VBox form(String title, Node... rows) {
        VBox box = new VBox(8);
        box.setPadding(new Insets(6, 6, 0, 6));
        box.setMinWidth(320);
        Label heading = new Label(title);
        heading.getStyleClass().add("dialog-heading");
        box.getChildren().add(heading);
        box.getChildren().addAll(rows);
        return box;
    }
    private static Label caption(String text) { Label l = new Label(text); l.getStyleClass().add("field-caption"); return l; }
    private static Label hint(String text)    { Label l = new Label(text); l.getStyleClass().add("muted"); l.setWrapText(true); return l; }

    // base dialog with the app style
    private Dialog<ButtonType> dialog(Node content, ButtonType... buttons) {
        Dialog<ButtonType> d = new Dialog<>();
        d.initOwner(StockFlowApp.stage);
        d.setTitle("StockPos | Settings");
        d.getDialogPane().setContent(content);
        d.getDialogPane().getButtonTypes().setAll(buttons);
        styleDialog(d.getDialogPane());
        return d;
    }
    // load style.css into the dialog
    private static void styleDialog(DialogPane pane) {
        var css = StockFlowApp.class.getResource("/style.css");
        if (css != null) pane.getStylesheets().add(css.toExternalForm());
        pane.getStyleClass().add("settings-dialog");


    }
}