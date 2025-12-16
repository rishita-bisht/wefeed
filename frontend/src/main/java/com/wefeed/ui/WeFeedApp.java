package com.wefeed.ui;

import javafx.application.Application;
import javafx.stage.Stage;

public class WeFeedApp extends Application {
    @Override
    public void start(Stage primaryStage) {
        LoginScreen loginScreen = new LoginScreen();
        loginScreen.show(primaryStage);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
