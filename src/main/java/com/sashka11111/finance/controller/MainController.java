package com.sashka11111.finance.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.StackPane;

import java.io.IOException;

public class MainController {

    @FXML private StackPane content;
    @FXML private ToggleButton transactionsButton;
    @FXML private ToggleButton categoriesButton;
    @FXML private ToggleButton accountsButton;

    @FXML
    public void initialize() {
        showTransactions();
    }

    @FXML
    private void showTransactions() {
        open("transactions.fxml", transactionsButton);
    }

    @FXML
    private void showCategories() {
        open("categories.fxml", categoriesButton);
    }

    @FXML
    private void showAccounts() {
        open("accounts.fxml", accountsButton);
    }

    private void open(String file, ToggleButton button) {
        try {
            Parent view = FXMLLoader.load(getClass().getResource("/fxml/" + file));
            content.getChildren().setAll(view);
            button.setSelected(true);
        } catch (IOException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, e.getMessage()).showAndWait();
        }
    }
}
