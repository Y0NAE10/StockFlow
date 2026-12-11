package com.example.stockflow;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import java.io.IOException;

public class LoginController {
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label messageLabel;

    // checks login then opens home
    @FXML private void handleSignIn() {
        String username = usernameField.getText() == null ? "" : usernameField.getText().trim();
        String password = passwordField.getText() == null ? "" : passwordField.getText();
        if (username.isBlank() || password.isBlank()) { messageLabel.setText("Enter your username and password."); return; }
        try {
            // load the account data then go home
            if (AuthStore.authenticate(username, password)) { StockFlowApp.currentUser = username; StockFlowApp.openAccount(username); StockFlowApp.navigate("homepage.fxml", "StockPos | Home", 495, 765); }
            else messageLabel.setText("Incorrect login. Create an account first if this is your first use.");
        } catch (IOException e) {
            messageLabel.setText("Could not read local account data: " + e.getMessage());
        } catch (RuntimeException e) {
            e.printStackTrace();
            messageLabel.setText("Signed in, but the next screen failed to open: " + e.getMessage());
        }
    }

    // go to sign up page
    @FXML private void handleSignUp() { StockFlowApp.navigate("signup.fxml", "StockPos | Create Account", 495, 700); }
}