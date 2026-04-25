package com.rahand.legalExpertMicroservice;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.List;

public class WifiViewerApp extends Application {

    private TextArea outputArea = new TextArea();
    private ComboBox<String> wifiListCombo = new ComboBox<>();

    @Override
    public void start(Stage stage) {
        outputArea.setPrefRowCount(15);
        outputArea.setWrapText(true);

        Button refreshButton = new Button("Refresh WiFi Networks");
        Button showPassButton = new Button("Show Password");

        refreshButton.setOnAction(e -> loadWifiNetworks());
        showPassButton.setOnAction(e -> showPassword());

        VBox root = new VBox(15);
        root.setPadding(new Insets(20));
        root.getChildren().addAll(
                new Label("Detected OS: " + OsCommandExecutor.detectOS()),
                refreshButton,
                wifiListCombo,
                showPassButton,
                new Label("Output:"),
                outputArea
        );

        stage.setTitle("WiFi Password Viewer");
        stage.setScene(new Scene(root, 600, 500));
        stage.show();

          loadWifiNetworks();
    }

    private void loadWifiNetworks() {
        outputArea.clear();
        wifiListCombo.getItems().clear();

        try {
            List<String> profiles = WifiService.getWifiProfiles();

            if (profiles.isEmpty()) {
                outputArea.setText("No WiFi profiles found.");
                return;
            }

            wifiListCombo.getItems().addAll(profiles);
            wifiListCombo.getSelectionModel().selectFirst();

            outputArea.setText("Loaded WiFi profiles.\n");

        } catch (Exception ex) {
            outputArea.setText("Error loading WiFi profiles:\n" + ex.getMessage());
        }
    }

    private void showPassword() {
        String ssid = wifiListCombo.getValue();

        if (ssid == null) {
            outputArea.setText("Please select a WiFi network.");
            return;
        }

        try {
            String pass = WifiService.getWifiPassword(ssid);
            outputArea.setText("SSID: " + ssid + "\nPassword:\n" + pass);

        } catch (Exception ex) {
            outputArea.setText("Error retrieving password:\n" + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        launch();
    }
}
