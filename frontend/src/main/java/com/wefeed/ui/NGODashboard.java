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

public class NGODashboard {
    private Long userId;
    private String userName;
    private Gson gson = new Gson();

    public NGODashboard(Long userId, String userName) {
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
        header.setStyle("-fx-background-color: #8e44ad; -fx-text-fill: white;");

        Label headerLabel = new Label("NGO Dashboard - " + userName);
        headerLabel.setStyle("-fx-font-size: 18; -fx-font-weight: bold; -fx-text-fill: white;");

        Button logoutButton = new Button("Logout");
        logoutButton.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");
        logoutButton.setOnAction(e -> {
            LoginScreen loginScreen = new LoginScreen();
            loginScreen.show(stage);
        });

        header.getChildren().addAll(headerLabel, logoutButton);

        // Available Donations Section
        VBox donationsBox = new VBox();
        donationsBox.setSpacing(10);
        donationsBox.setPadding(new Insets(15));
        donationsBox.setStyle("-fx-border-color: #bdc3c7; -fx-border-radius: 5; -fx-background-color: white;");

        Label donationsLabel = new Label("Available Food Donations");
        donationsLabel.setStyle("-fx-font-size: 16; -fx-font-weight: bold;");

        TextArea donationsTextArea = new TextArea();
        donationsTextArea.setWrapText(true);
        donationsTextArea.setEditable(false);
        donationsTextArea.setPrefHeight(200);

        Button refreshDonationsButton = new Button("Refresh");
        refreshDonationsButton.setStyle("-fx-background-color: #3498db; -fx-text-fill: white;");
        refreshDonationsButton.setOnAction(e -> {
            try {
                String response = ApiClient.get("/donations/available");
                donationsTextArea.setText(response);
            } catch (Exception ex) {
                donationsTextArea.setText("Error: " + ex.getMessage());
            }
        });

        donationsBox.getChildren().addAll(donationsLabel, donationsTextArea, refreshDonationsButton);

        // Food Requests Section
        VBox requestsBox = new VBox();
        requestsBox.setSpacing(10);
        requestsBox.setPadding(new Insets(15));
        requestsBox.setStyle("-fx-border-color: #bdc3c7; -fx-border-radius: 5; -fx-background-color: white;");

        Label requestsLabel = new Label("Pending Food Requests");
        requestsLabel.setStyle("-fx-font-size: 16; -fx-font-weight: bold;");

        TextArea requestsTextArea = new TextArea();
        requestsTextArea.setWrapText(true);
        requestsTextArea.setEditable(false);
        requestsTextArea.setPrefHeight(150);

        Button refreshRequestsButton = new Button("Refresh");
        refreshRequestsButton.setStyle("-fx-background-color: #3498db; -fx-text-fill: white;");
        refreshRequestsButton.setOnAction(e -> {
            try {
                String response = ApiClient.get("/requests/status/PENDING");
                requestsTextArea.setText(response);
            } catch (Exception ex) {
                requestsTextArea.setText("Error: " + ex.getMessage());
            }
        });

        requestsBox.getChildren().addAll(requestsLabel, requestsTextArea, refreshRequestsButton);

        root.getChildren().addAll(header, donationsBox, requestsBox);

        ScrollPane scrollPane = new ScrollPane(root);
        scrollPane.setFitToWidth(true);
        Scene scene = new Scene(scrollPane, 700, 900);
        stage.setScene(scene);
        stage.setTitle("WeFeed - NGO Dashboard");
        stage.show();
    }
}
