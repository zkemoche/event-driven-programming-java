package com.university;

import java.io.IOException; // FXML annotation

import javafx.fxml.FXML; // Loads FXML files
import javafx.fxml.FXMLLoader; // Root node
import javafx.scene.Parent; // Label control
import javafx.scene.control.Label; // StackPane layout
import javafx.scene.layout.StackPane; // For IO errors

public class MainController {

// This connects to the StackPane in MainView.fxml
@FXML private StackPane centerPane;

// Triggered when the Dashboard button is clicked
@FXML
private void showDashboard() {
// Create a simple label and set it as the center content
centerPane.getChildren().setAll(new Label("Welcome to the University Dashboard!"));
}

// Triggered when the Students button is clicked
@FXML
private void showStudents() {
try {

// Load the StudentView.fxml file
Parent studentView = FXMLLoader.load(getClass().getResource("StudentView.fxml"));
// Replace the center content with the StudentView
centerPane.getChildren().setAll(studentView);
} catch (IOException e) {
// Print an error if the file isn't found
e.printStackTrace();
}
}
}