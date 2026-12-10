package com.sashka11111.finance.controller;

import com.sashka11111.finance.dao.CategoryDAO;
import com.sashka11111.finance.dao.TransactionDAO;
import com.sashka11111.finance.entity.Category;
import com.sashka11111.finance.entity.Transaction;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class CategoryController {

    @FXML private TableView<Category> table;
    @FXML private TableColumn<Category, String> nameColumn;
    @FXML private Label formTitle;
    @FXML private TextField nameField;

    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final TransactionDAO transactionDAO = new TransactionDAO();
    private Category selected;

    @FXML
    public void initialize() {
        nameColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getName()));
        table.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> fillForm(newVal));
        loadTable();
        clearForm();
    }

    private void loadTable() {
        table.getItems().setAll(categoryDAO.findAll());
    }

    @FXML
    private void save() {
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "Введіть назву категорії").showAndWait();
            return;
        }

        if (selected == null) {
            categoryDAO.save(new Category(name));
        } else {
            Category category = new Category(name);
            category.setId(selected.getId());
            categoryDAO.update(category);
        }
        loadTable();
        clearForm();
    }

    @FXML
    private void delete() {
        if (selected == null) {
            new Alert(Alert.AlertType.WARNING, "Оберіть категорію в таблиці").showAndWait();
            return;
        }
        for (Transaction t : transactionDAO.findAll()) {
            if (t.getCategory().getId().equals(selected.getId())) {
                new Alert(Alert.AlertType.WARNING, "Неможливо видалити категорію, яка має транзакції").showAndWait();
                return;
            }
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Видалити категорію?");
        if (confirm.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            categoryDAO.delete(selected.getId());
            loadTable();
            clearForm();
        }
    }

    @FXML
    private void clearForm() {
        selected = null;
        table.getSelectionModel().clearSelection();
        formTitle.setText("Нова категорія");
        nameField.clear();
    }

    private void fillForm(Category category) {
        if (category == null) {
            return;
        }
        selected = category;
        formTitle.setText("Редагування");
        nameField.setText(category.getName());
    }
}
