package com.sashka11111.finance.controller;

import com.sashka11111.finance.dao.AccountDAO;
import com.sashka11111.finance.dao.CategoryDAO;
import com.sashka11111.finance.dao.TransactionDAO;
import com.sashka11111.finance.entity.Account;
import com.sashka11111.finance.entity.Category;
import com.sashka11111.finance.entity.Transaction;
import com.sashka11111.finance.entity.TransactionType;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public class TransactionController {

    @FXML private TableView<Transaction> table;
    @FXML private TableColumn<Transaction, String> dateColumn;
    @FXML private TableColumn<Transaction, String> titleColumn;
    @FXML private TableColumn<Transaction, String> categoryColumn;
    @FXML private TableColumn<Transaction, String> accountColumn;
    @FXML private TableColumn<Transaction, String> typeColumn;
    @FXML private TableColumn<Transaction, String> amountColumn;

    @FXML private Label formTitle;
    @FXML private ComboBox<TransactionType> typeBox;
    @FXML private TextField titleField;
    @FXML private TextField amountField;
    @FXML private DatePicker datePicker;
    @FXML private ComboBox<Category> categoryBox;
    @FXML private ComboBox<Account> accountBox;

    private final TransactionDAO transactionDAO = new TransactionDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final AccountDAO accountDAO = new AccountDAO();

    private Transaction selected;

    @FXML
    public void initialize() {
        dateColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDate().toString()));
        titleColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTitle()));
        categoryColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCategory().getName()));
        accountColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAccount().getName()));
        typeColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getType().toString()));
        amountColumn.setCellValueFactory(c -> {
            Transaction t = c.getValue();
            String sign = t.getType() == TransactionType.INCOME ? "+" : "-";
            return new SimpleStringProperty(sign + t.getAmount() + " UAH");
        });

        typeBox.getItems().setAll(TransactionType.values());
        categoryBox.getItems().setAll(categoryDAO.findAll());
        accountBox.getItems().setAll(accountDAO.findAll());

        table.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> fillForm(newVal));
        loadTable();
        clearForm();
    }

    private void loadTable() {
        table.getItems().setAll(transactionDAO.findAll());
    }

    @FXML
    private void save() {
        try {
            String title = titleField.getText().trim();
            if (title.isEmpty()) {
                throw new IllegalArgumentException("Введіть назву");
            }

            BigDecimal amount;
            try {
                amount = new BigDecimal(amountField.getText().trim().replace(",", "."));
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Введіть коректну суму");
            }
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("Сума повинна бути більшою за нуль");
            }
            if (datePicker.getValue() == null || typeBox.getValue() == null
                    || categoryBox.getValue() == null || accountBox.getValue() == null) {
                throw new IllegalArgumentException("Заповніть усі поля");
            }

            Transaction transaction = new Transaction(
                    title,
                    amount,
                    datePicker.getValue(),
                    typeBox.getValue(),
                    categoryBox.getValue(),
                    accountBox.getValue()
            );

            if (selected == null) {
                transactionDAO.save(transaction);
            } else {
                transaction.setId(selected.getId());
                transactionDAO.update(transaction);
            }
            loadTable();
            clearForm();
        } catch (Exception e) {
            new Alert(Alert.AlertType.WARNING, e.getMessage()).showAndWait();
        }
    }

    @FXML
    private void delete() {
        if (selected == null) {
            new Alert(Alert.AlertType.WARNING, "Оберіть транзакцію в таблиці").showAndWait();
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Видалити обрану транзакцію?");
        if (confirm.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            transactionDAO.delete(selected.getId());
            loadTable();
            clearForm();
        }
    }

    @FXML
    private void clearForm() {
        selected = null;
        table.getSelectionModel().clearSelection();
        formTitle.setText("Нова транзакція");
        typeBox.setValue(TransactionType.EXPENSE);
        titleField.clear();
        amountField.clear();
        datePicker.setValue(LocalDate.now());
        categoryBox.setValue(null);
        accountBox.setValue(null);
    }

    private void fillForm(Transaction t) {
        if (t == null) {
            return;
        }
        selected = t;
        formTitle.setText("Редагування");
        typeBox.setValue(t.getType());
        titleField.setText(t.getTitle());
        amountField.setText(t.getAmount().toPlainString());
        datePicker.setValue(t.getDate());
        categoryBox.setValue(t.getCategory());
        accountBox.setValue(t.getAccount());
    }
}
