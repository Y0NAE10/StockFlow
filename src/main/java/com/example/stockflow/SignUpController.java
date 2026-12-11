package com.example.stockflow;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import java.io.IOException;

public class SignUpController {
    @FXML private TextField usernameField;
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private Label messageLabel;

    // checks the input then creates the account
    @FXML private void handleSignUp() {
        String username = usernameField.getText() == null ? "" : usernameField.getText().trim();
        String password = passwordField.getText() == null ? "" : passwordField.getText();
        String confirm = confirmPasswordField.getText() == null ? "" : confirmPasswordField.getText();
        // basic checks
        if (username.length() < 3) { messageLabel.setText("Username must be at least 3 characters."); return; }
        if (password.length() < 4) { messageLabel.setText("Password must be at least 4 characters."); return; }
        if (!password.equals(confirm)) { messageLabel.setText("Passwords do not match."); return; }
        try {
            if (!AuthStore.register(username, password)) { messageLabel.setText("That username is already registered."); return; }
            AccountData.createFresh(username);   // own empty folder
            StockFlowApp.navigate("login.fxml", "StockPos | Sign In", 495, 650);
        } catch (IOException e) { messageLabel.setText("Could not save account: " + e.getMessage()); }
    }
    // back button
    @FXML private void handleBackToLogin() { StockFlowApp.navigate("login.fxml", "StockPos | Sign In", 495, 650); }
}
