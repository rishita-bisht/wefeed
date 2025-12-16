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

public class EndUserDashboard {
    private Long userId;
    private String userName;
    private Gson gson = new Gson();

    public EndUserDashboard(Long userId, String userName) {
        this.userId = userId;
        this.userName = userName;
    }

    public void show(Stage stage) {
        VBox root = new VBox();
        root.setSpacing(15);
        root.setPadding(new Insets(20));
        root.setStyle("-fx-background-color: #ecf0f1;");

        // Header
        HBox header = new HBox();
        header.setSpacing(20);
        header.setPadding(new Insets(10));
        header.setStyle("-fx-background-color: #e67e22; -fx-text-fill: white;");

        Label headerLabel = new Label("End User Dashboard - " + userName);
        headerLabel.setStyle("-fx-font-size: 18; -fx-font-weight: bold; -fx-text-fill: white;");

        Button logoutButton = new Button("Logout");
        logoutButton.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");
        logoutButton.setOnAction(e -> {
            LoginScreen loginScreen = new LoginScreen();
            loginScreen.show(stage);
        });

        header.getChildren().addAll(headerLabel, logoutButton);

        // Request Food Section
        VBox requestBox = new VBox();
        requestBox.setSpacing(10);
        requestBox.setPadding(new Insets(15));
        requestBox.setStyle("-fx-border-color: #bdc3c7; -fx-border-radius: 5; -fx-background-color: white;");

        Label requestLabel = new Label("Request Food");
        requestLabel.setStyle("-fx-font-size: 16; -fx-font-weight: bold;");

        Label foodTypeLabel = new Label("Food Type Needed:");
        TextField foodTypeField = new TextField();
        foodTypeField.setPromptText("e.g., Rice, Vegetables");
        foodTypeField.setPrefHeight(35);

        Label descriptionLabel = new Label("Description:");
        TextArea descriptionField = new TextArea();
        descriptionField.setPromptText("Details about your need");
        descriptionField.setPrefHeight(60);
        descriptionField.setWrapText(true);

        Label quantityLabel = new Label("Quantity:");
        TextField quantityField = new TextField();
        quantityField.setPromptText("How much do you need?");
        quantityField.setPrefHeight(35);

        Label addressLabel = new Label("Delivery Address:");
        TextArea addressField = new TextArea();
        addressField.setPromptText("Full delivery address");
        addressField.setPrefHeight(60);
        addressField.setWrapText(true);

        Button requestButton = new Button("Submit Request");
        requestButton.setPrefHeight(40);
        requestButton.setStyle("-fx-font-size: 14; -fx-background-color: #27ae60; -fx-text-fill: white;");

        Label statusLabel = new Label();

        requestButton.setOnAction(e -> {
            if (foodTypeField.getText().isEmpty() || quantityField.getText().isEmpty() || addressField.getText().isEmpty()) {
                statusLabel.setText("Please fill in all fields");
                statusLabel.setStyle("-fx-text-fill: #e74c3c;");
                return;
            }

            statusLabel.setText("Submitting request...");
            statusLabel.setStyle("-fx-text-fill: #3498db;");

            try {
                JsonObject requestData = new JsonObject();
                requestData.addProperty("foodType", foodTypeField.getText());
                requestData.addProperty("description", descriptionField.getText());
                requestData.addProperty("quantity", Integer.parseInt(quantityField.getText()));
                requestData.addProperty("deliveryAddress", addressField.getText());

                JsonObject user = new JsonObject();
                user.addProperty("id", userId);
                requestData.add("user", user);

                String response = ApiClient.post("/requests", requestData);
                JsonObject jsonResponse = gson.fromJson(response, JsonObject.class);

                if (jsonResponse.has("id")) {
                    statusLabel.setText("✓ Request submitted successfully!");
                    statusLabel.setStyle("-fx-text-fill: #27ae60;");
                    foodTypeField.clear();
                    descriptionField.clear();
                    quantityField.clear();
                    addressField.clear();
                } else {
                    statusLabel.setText("Error: Request could not be submitted");
                    statusLabel.setStyle("-fx-text-fill: #e74c3c;");
                }
            } catch (Exception ex) {
                statusLabel.setText("Error: " + ex.getMessage());
                statusLabel.setStyle("-fx-text-fill: #e74c3c;");
            }
        });

        requestBox.getChildren().addAll(
                requestLabel,
                foodTypeLabel,
                foodTypeField,
                descriptionLabel,
                descriptionField,
                quantityLabel,
                quantityField,
                addressLabel,
                addressField,
                requestButton,
                statusLabel
        );

        // My Requests Section
        VBox myRequestsBox = new VBox();
        myRequestsBox.setSpacing(10);
        myRequestsBox.setPadding(new Insets(15));
        myRequestsBox.setStyle("-fx-border-color: #bdc3c7; -fx-border-radius: 5; -fx-background-color: white;");

        Label myRequestsLabel = new Label("My Requests");
        myRequestsLabel.setStyle("-fx-font-size: 16; -fx-font-weight: bold;");

        TextArea requestsTextArea = new TextArea();
        requestsTextArea.setWrapText(true);
        requestsTextArea.setEditable(false);
        requestsTextArea.setPrefHeight(150);

        Button refreshButton = new Button("Refresh");
        refreshButton.setStyle("-fx-background-color: #3498db; -fx-text-fill: white;");
        refreshButton.setOnAction(e -> {
            try {
                String response = ApiClient.get("/requests/user/" + userId);
                requestsTextArea.setText(response);
            } catch (Exception ex) {
                requestsTextArea.setText("Error: " + ex.getMessage());
            }
        });

        myRequestsBox.getChildren().addAll(myRequestsLabel, requestsTextArea, refreshButton);

        root.getChildren().addAll(header, requestBox, myRequestsBox);

        ScrollPane scrollPane = new ScrollPane(root);
        scrollPane.setFitToWidth(true);
        Scene scene = new Scene(scrollPane, 700, 1000);
        stage.setScene(scene);
        stage.setTitle("WeFeed - End User Dashboard");
        stage.show();
    }
}
