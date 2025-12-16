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

public class DonorDashboard {
    private Long userId;
    private String userName;
    private Gson gson = new Gson();
    private TextArea donationsTextArea;

    public DonorDashboard(Long userId, String userName) {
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
        header.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white;");

        Label headerLabel = new Label("Donor Dashboard - Welcome, " + userName + "!");
        headerLabel.setStyle("-fx-font-size: 18; -fx-font-weight: bold; -fx-text-fill: white;");

        Button logoutButton = new Button("Logout");
        logoutButton.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");
        logoutButton.setOnAction(e -> {
            LoginScreen loginScreen = new LoginScreen();
            loginScreen.show(stage);
        });

        header.getChildren().addAll(headerLabel, logoutButton);

        // Create Donation Section
        VBox createDonationBox = createDonationSection();

        // My Donations Section
        VBox myDonationsBox = new VBox();
        myDonationsBox.setSpacing(10);
        myDonationsBox.setPadding(new Insets(15));
        myDonationsBox.setStyle("-fx-border-color: #bdc3c7; -fx-border-radius: 5; -fx-background-color: white;");

        Label myDonationsLabel = new Label("My Donations");
        myDonationsLabel.setStyle("-fx-font-size: 16; -fx-font-weight: bold;");

        donationsTextArea = new TextArea();
        donationsTextArea.setWrapText(true);
        donationsTextArea.setEditable(false);
        donationsTextArea.setPrefHeight(200);

        Button refreshButton = new Button("Refresh");
        refreshButton.setStyle("-fx-background-color: #3498db; -fx-text-fill: white;");
        refreshButton.setOnAction(e -> {
            try {
                String response = ApiClient.get("/donations/donor/" + userId);
                com.google.gson.JsonArray donations = gson.fromJson(response, com.google.gson.JsonArray.class);
                
                StringBuilder display = new StringBuilder();
                if (donations.size() == 0) {
                    display.append("No donations created yet.");
                } else {
                    for (int i = 0; i < donations.size(); i++) {
                        JsonObject donation = donations.get(i).getAsJsonObject();
                        display.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
                        display.append("ID: ").append(donation.get("id").getAsLong()).append("\n");
                        display.append("Food: ").append(donation.get("foodType").getAsString()).append("\n");
                        display.append("Quantity: ").append(donation.get("quantity").getAsInt()).append(" ").append(donation.get("unit").getAsString()).append("\n");
                        display.append("Location: ").append(donation.get("location").getAsString()).append("\n");
                        display.append("Status: ").append(donation.get("status").getAsString()).append("\n");
                        display.append("Description: ").append(donation.get("description").getAsString()).append("\n");
                    }
                }
                donationsTextArea.setText(display.toString());
            } catch (Exception ex) {
                donationsTextArea.setText("Error: " + ex.getMessage());
            }
        });

        myDonationsBox.getChildren().addAll(myDonationsLabel, donationsTextArea, refreshButton);

        root.getChildren().addAll(header, createDonationBox, myDonationsBox);

        ScrollPane scrollPane = new ScrollPane(root);
        scrollPane.setFitToWidth(true);
        Scene scene = new Scene(scrollPane, 700, 800);
        stage.setScene(scene);
        stage.setTitle("WeFeed - Donor Dashboard");
        stage.show();
    }

    private VBox createDonationSection() {
        VBox box = new VBox();
        box.setSpacing(10);
        box.setPadding(new Insets(15));
        box.setStyle("-fx-border-color: #bdc3c7; -fx-border-radius: 5; -fx-background-color: white;");

        Label createLabel = new Label("Create a Food Donation");
        createLabel.setStyle("-fx-font-size: 16; -fx-font-weight: bold;");

        Label foodTypeLabel = new Label("Food Type:");
        TextField foodTypeField = new TextField();
        foodTypeField.setPromptText("e.g., Rice, Vegetables, Bread");
        foodTypeField.setPrefHeight(35);

        Label descriptionLabel = new Label("Description:");
        TextArea descriptionField = new TextArea();
        descriptionField.setPromptText("Describe the food condition and details");
        descriptionField.setPrefHeight(60);
        descriptionField.setWrapText(true);

        Label quantityLabel = new Label("Quantity:");
        HBox quantityBox = new HBox();
        quantityBox.setSpacing(10);
        TextField quantityField = new TextField();
        quantityField.setPromptText("Amount");
        quantityField.setPrefWidth(100);
        ComboBox<String> unitCombo = new ComboBox<>();
        unitCombo.getItems().addAll("kg", "pieces", "liters", "boxes");
        quantityBox.getChildren().addAll(quantityField, unitCombo);

        Label locationLabel = new Label("Location:");
        TextField locationField = new TextField();
        locationField.setPromptText("Pickup location");
        locationField.setPrefHeight(35);

        Button submitButton = new Button("Create Donation");
        submitButton.setPrefHeight(40);
        submitButton.setStyle("-fx-font-size: 14; -fx-background-color: #27ae60; -fx-text-fill: white;");

        Label statusLabel = new Label();

        submitButton.setOnAction(e -> {
            if (foodTypeField.getText().isEmpty() || quantityField.getText().isEmpty() || locationField.getText().isEmpty()) {
                statusLabel.setText("Please fill in all fields");
                statusLabel.setStyle("-fx-text-fill: #e74c3c;");
                return;
            }

            statusLabel.setText("Creating donation...");
            statusLabel.setStyle("-fx-text-fill: #3498db;");

            try {
                JsonObject donationData = new JsonObject();
                donationData.addProperty("foodType", foodTypeField.getText());
                donationData.addProperty("description", descriptionField.getText());
                donationData.addProperty("quantity", Integer.parseInt(quantityField.getText()));
                donationData.addProperty("unit", unitCombo.getValue() != null ? unitCombo.getValue() : "kg");
                donationData.addProperty("location", locationField.getText());

                JsonObject donor = new JsonObject();
                donor.addProperty("id", userId);
                donationData.add("donor", donor);

                String response = ApiClient.post("/donations", donationData);
                JsonObject jsonResponse = gson.fromJson(response, JsonObject.class);

                if (jsonResponse.has("id")) {
                    statusLabel.setText("✓ Donation created successfully!");
                    statusLabel.setStyle("-fx-text-fill: #27ae60;");
                    foodTypeField.clear();
                    descriptionField.clear();
                    quantityField.clear();
                    locationField.clear();
                    
                    // Auto-refresh the donations list
                    try {
                        String refreshResponse = ApiClient.get("/donations/donor/" + userId);
                        com.google.gson.JsonArray donations = gson.fromJson(refreshResponse, com.google.gson.JsonArray.class);
                        StringBuilder display = new StringBuilder();
                        if (donations.size() == 0) {
                            display.append("No donations created yet.");
                        } else {
                            for (int i = 0; i < donations.size(); i++) {
                                JsonObject donation = donations.get(i).getAsJsonObject();
                                display.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
                                display.append("ID: ").append(donation.get("id").getAsLong()).append("\n");
                                display.append("Food: ").append(donation.get("foodType").getAsString()).append("\n");
                                display.append("Quantity: ").append(donation.get("quantity").getAsInt()).append(" ").append(donation.get("unit").getAsString()).append("\n");
                                display.append("Location: ").append(donation.get("location").getAsString()).append("\n");
                                display.append("Status: ").append(donation.get("status").getAsString()).append("\n");
                                display.append("Description: ").append(donation.get("description").getAsString()).append("\n");
                            }
                        }
                        donationsTextArea.setText(display.toString());
                    } catch (Exception ex) {
                        donationsTextArea.setText("Error refreshing: " + ex.getMessage());
                    }
                } else {
                    statusLabel.setText("Error: " + jsonResponse.toString());
                    statusLabel.setStyle("-fx-text-fill: #e74c3c;");
                }
            } catch (Exception ex) {
                statusLabel.setText("Error: " + ex.getMessage());
                statusLabel.setStyle("-fx-text-fill: #e74c3c;");
            }
        });

        box.getChildren().addAll(
                createLabel,
                foodTypeLabel,
                foodTypeField,
                descriptionLabel,
                descriptionField,
                quantityLabel,
                quantityBox,
                locationLabel,
                locationField,
                submitButton,
                statusLabel
        );

        return box;
    }
}
