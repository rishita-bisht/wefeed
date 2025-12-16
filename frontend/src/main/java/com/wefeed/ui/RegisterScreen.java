package com.wefeed.ui;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.wefeed.utils.ApiClient;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class RegisterScreen {
    private Stage stage;
    private Gson gson = new Gson();

    public void show(Stage stage) {
        this.stage = stage;

        VBox root = new VBox();
        root.setSpacing(15);
        root.setPadding(new Insets(30));
        root.setStyle("-fx-background-color: #f0f0f0;");

        Label titleLabel = new Label("Create Your WeFeed Account");
        titleLabel.setStyle("-fx-font-size: 24; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        // User Type Selection
        Label userTypeLabel = new Label("Select Account Type:");
        userTypeLabel.setStyle("-fx-font-size: 12;");
        ComboBox<String> userTypeCombo = new ComboBox<>();
        userTypeCombo.getItems().addAll("DONOR", "NGO", "END_USER");
        userTypeCombo.setPrefWidth(200);

        // Common fields
        Label nameLabel = new Label("Full Name:");
        TextField nameField = new TextField();
        nameField.setPromptText("Your full name");
        nameField.setPrefHeight(40);

        Label emailLabel = new Label("Email:");
        TextField emailField = new TextField();
        emailField.setPromptText("Your email");
        emailField.setPrefHeight(40);

        Label passwordLabel = new Label("Password:");
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Create password");
        passwordField.setPrefHeight(40);

        Label phoneLabel = new Label("Phone:");
        TextField phoneField = new TextField();
        phoneField.setPromptText("Your phone number");
        phoneField.setPrefHeight(40);

        // NGO-specific fields
        VBox ngoFields = new VBox();
        ngoFields.setSpacing(10);
        ngoFields.setStyle("-fx-border-color: #bdc3c7; -fx-border-radius: 5; -fx-padding: 10;");
        ngoFields.setVisible(false);
        ngoFields.setManaged(false);

        Label orgNameLabel = new Label("Organization Name:");
        TextField orgNameField = new TextField();
        orgNameField.setPromptText("Your NGO name");
        orgNameField.setPrefHeight(40);

        Label regNumberLabel = new Label("Registration Number:");
        TextField regNumberField = new TextField();
        regNumberField.setPromptText("NGO registration number");
        regNumberField.setPrefHeight(40);

        ngoFields.getChildren().addAll(orgNameLabel, orgNameField, regNumberLabel, regNumberField);

        // Show/hide NGO fields based on selection
        userTypeCombo.setOnAction(e -> {
            if ("NGO".equals(userTypeCombo.getValue())) {
                ngoFields.setVisible(true);
                ngoFields.setManaged(true);
            } else {
                ngoFields.setVisible(false);
                ngoFields.setManaged(false);
            }
        });

        // Buttons
        HBox buttonBox = new HBox();
        buttonBox.setSpacing(10);

        Button registerButton = new Button("Register & Login");
        registerButton.setPrefHeight(40);
        registerButton.setPrefWidth(150);
        registerButton.setStyle("-fx-font-size: 14; -fx-background-color: #27ae60; -fx-text-fill: white;");

        Button cancelButton = new Button("Back to Login");
        cancelButton.setPrefHeight(40);
        cancelButton.setPrefWidth(150);
        cancelButton.setStyle("-fx-font-size: 14; -fx-background-color: #95a5a6; -fx-text-fill: white;");

        buttonBox.getChildren().addAll(registerButton, cancelButton);

        Label statusLabel = new Label();
        statusLabel.setStyle("-fx-text-fill: #e74c3c;");

        registerButton.setOnAction(e -> {
            String userType = userTypeCombo.getValue();
            String name = nameField.getText();
            String email = emailField.getText();
            String password = passwordField.getText();
            String phone = phoneField.getText();

            if (userType == null || name.isEmpty() || email.isEmpty() || password.isEmpty()) {
                statusLabel.setText("Please fill in all required fields");
                return;
            }

            if ("NGO".equals(userType)) {
                String orgName = orgNameField.getText();
                String regNumber = regNumberField.getText();
                if (orgName.isEmpty() || regNumber.isEmpty()) {
                    statusLabel.setText("Please fill in NGO details");
                    return;
                }
            }

            statusLabel.setText("Registering...");
            registerButton.setDisable(true);

            try {
                JsonObject userData = new JsonObject();
                userData.addProperty("name", name);
                userData.addProperty("email", email);
                userData.addProperty("password", password);
                userData.addProperty("userType", userType);
                userData.addProperty("phone", phone);

                if ("NGO".equals(userType)) {
                    userData.addProperty("organizationName", orgNameField.getText());
                    userData.addProperty("registrationNumber", regNumberField.getText());
                }

                // Register the user
                String registerResponse = ApiClient.post("/auth/register", userData);
                JsonObject registerJson = gson.fromJson(registerResponse, JsonObject.class);

                // Auto-login after registration
                JsonObject loginData = new JsonObject();
                loginData.addProperty("email", email);
                loginData.addProperty("password", password);

                String loginResponse = ApiClient.post("/auth/login", loginData);
                JsonObject loginJson = gson.fromJson(loginResponse, JsonObject.class);

                if (loginJson.has("id")) {
                    Long userId = loginJson.get("id").getAsLong();
                    String userName = loginJson.get("name").getAsString();
                    String newUserType = loginJson.get("userType").getAsString();

                    // Show success and navigate to dashboard
                    statusLabel.setText("Registration successful! Redirecting...");
                    statusLabel.setStyle("-fx-text-fill: #27ae60;");

                    // Auto-navigate after 1 second
                    new Thread(() -> {
                        try {
                            Thread.sleep(1000);
                            javafx.application.Platform.runLater(() -> {
                                if ("DONOR".equals(newUserType)) {
                                    DonorDashboard dashboard = new DonorDashboard(userId, userName);
                                    dashboard.show(stage);
                                } else if ("NGO".equals(newUserType)) {
                                    NGODashboard dashboard = new NGODashboard(userId, userName);
                                    dashboard.show(stage);
                                } else if ("END_USER".equals(newUserType)) {
                                    EndUserDashboard dashboard = new EndUserDashboard(userId, userName);
                                    dashboard.show(stage);
                                }
                            });
                        } catch (InterruptedException ex) {
                            ex.printStackTrace();
                        }
                    }).start();
                } else {
                    statusLabel.setText("Registration successful but login failed. Please login manually.");
                    statusLabel.setStyle("-fx-text-fill: #f39c12;");
                    registerButton.setDisable(false);

                    new Thread(() -> {
                        try {
                            Thread.sleep(2000);
                            javafx.application.Platform.runLater(() -> {
                                LoginScreen loginScreen = new LoginScreen();
                                loginScreen.show(stage);
                            });
                        } catch (InterruptedException ex) {
                            ex.printStackTrace();
                        }
                    }).start();
                }
            } catch (Exception ex) {
                statusLabel.setText("Error: " + ex.getMessage());
                registerButton.setDisable(false);
            }
        });

        cancelButton.setOnAction(e -> {
            LoginScreen loginScreen = new LoginScreen();
            loginScreen.show(stage);
        });

        root.getChildren().addAll(
                titleLabel,
                new Separator(),
                userTypeLabel,
                userTypeCombo,
                nameLabel,
                nameField,
                emailLabel,
                emailField,
                passwordLabel,
                passwordField,
                phoneLabel,
                phoneField,
                ngoFields,
                buttonBox,
                statusLabel
        );

        ScrollPane scrollPane = new ScrollPane(root);
        scrollPane.setFitToWidth(true);
        Scene scene = new Scene(scrollPane, 600, 700);
        stage.setScene(scene);
        stage.setTitle("WeFeed - Register");
        stage.show();
    }
}
