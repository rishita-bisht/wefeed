package com.wefeed.ui;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.wefeed.utils.ApiClient;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class LoginScreen {
    private Stage stage;
    private Gson gson = new Gson();

    public void show(Stage stage) {
        this.stage = stage;
        
        VBox root = new VBox();
        root.setSpacing(15);
        root.setPadding(new Insets(40));
        root.setStyle("-fx-background-color: #f0f0f0;");

        Label titleLabel = new Label("WeFeed - Food Donation System");
        titleLabel.setStyle("-fx-font-size: 28; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        Label emailLabel = new Label("Email:");
        emailLabel.setStyle("-fx-font-size: 12;");
        TextField emailField = new TextField();
        emailField.setPromptText("Enter your email");
        emailField.setPrefHeight(40);

        Label passwordLabel = new Label("Password:");
        passwordLabel.setStyle("-fx-font-size: 12;");
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Enter your password");
        passwordField.setPrefHeight(40);

        Button loginButton = new Button("Login");
        loginButton.setPrefHeight(40);
        loginButton.setPrefWidth(150);
        loginButton.setStyle("-fx-font-size: 14; -fx-background-color: #27ae60; -fx-text-fill: white;");

        Button registerButton = new Button("Create Account");
        registerButton.setPrefHeight(40);
        registerButton.setPrefWidth(150);
        registerButton.setStyle("-fx-font-size: 14; -fx-background-color: #3498db; -fx-text-fill: white;");

        Label statusLabel = new Label();
        statusLabel.setStyle("-fx-text-fill: #e74c3c;");

        loginButton.setOnAction(e -> {
            String email = emailField.getText();
            String password = passwordField.getText();

            if (email.isEmpty() || password.isEmpty()) {
                statusLabel.setText("Please fill in all fields");
                return;
            }

            statusLabel.setText("Logging in...");
            loginButton.setDisable(true);

            try {
                JsonObject loginData = new JsonObject();
                loginData.addProperty("email", email);
                loginData.addProperty("password", password);

                String response = ApiClient.post("/auth/login", loginData);
                
                try {
                    JsonObject jsonResponse = gson.fromJson(response, JsonObject.class);

                    if (jsonResponse.has("id")) {
                        Long userId = jsonResponse.get("id").getAsLong();
                        String userName = jsonResponse.get("name").getAsString();
                        String userType = jsonResponse.get("userType").getAsString();

                        // Navigate to appropriate dashboard based on user type
                        if ("DONOR".equals(userType)) {
                            DonorDashboard dashboard = new DonorDashboard(userId, userName);
                            dashboard.show(stage);
                        } else if ("NGO".equals(userType)) {
                            NGODashboard dashboard = new NGODashboard(userId, userName);
                            dashboard.show(stage);
                        } else if ("END_USER".equals(userType)) {
                            EndUserDashboard dashboard = new EndUserDashboard(userId, userName);
                            dashboard.show(stage);
                        }
                    } else {
                        statusLabel.setText("Login failed: " + (jsonResponse.has("error") ? jsonResponse.get("error") : "Unknown error"));
                        loginButton.setDisable(false);
                    }
                } catch (com.google.gson.JsonSyntaxException jse) {
                    statusLabel.setText("Login failed: Invalid response from server");
                    loginButton.setDisable(false);
                }
            } catch (Exception ex) {
                statusLabel.setText("Error: " + ex.getMessage());
                loginButton.setDisable(false);
            }
        });

        registerButton.setOnAction(e -> {
            RegisterScreen registerScreen = new RegisterScreen();
            registerScreen.show(stage);
        });

        root.getChildren().addAll(
                titleLabel,
                new Separator(),
                emailLabel,
                emailField,
                passwordLabel,
                passwordField,
                loginButton,
                registerButton,
                statusLabel
        );

        Scene scene = new Scene(root, 500, 500);
        stage.setScene(scene);
        stage.setTitle("WeFeed - Login");
        stage.show();
    }
}
