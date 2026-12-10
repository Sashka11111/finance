package com.sashka11111.finance.controller;

import com.sashka11111.finance.dao.AccountDAO;
import com.sashka11111.finance.dao.TransactionDAO;
import com.sashka11111.finance.entity.Account;
import com.sashka11111.finance.entity.Transaction;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.math.BigDecimal;
import java.util.List;

public class AccountController {

    @FXML private TableView<Account> table;
    @FXML private TableColumn<Account, String> nameColumn;
    @FXML private TableColumn<Account, String> balanceColumn;
    @FXML private Label totalLabel;
    @FXML private Label formTitle;
    @FXML private TextField nameField;
    @FXML private TextField balanceField;

    private final AccountDAO accountDAO = new AccountDAO();
    private final TransactionDAO transactionDAO = new TransactionDAO();
    private Account selected;

    @FXML
    public void initialize() {
        nameColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getName()));
        balanceColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getBalance() + " UAH"));

        table.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> fillForm(newVal));
        loadTable();
        clearForm();
    }

    private void loadTable() {
        List<Account> accounts = accountDAO.findAll();
        table.getItems().setAll(accounts);

        BigDecimal total = BigDecimal.ZERO;
        for (Account account : accounts) {
            total = total.add(account.getBalance());
        }
        totalLabel.setText(total + " UAH");
    }

    @FXML
    private void save() {
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "Введіть назву рахунку").showAndWait();
            return;
        }

        BigDecimal balance;
        try {
            balance = new BigDecimal(balanceField.getText().trim().replace(",", "."));
        } catch (NumberFormatException e) {
            new Alert(Alert.AlertType.WARNING, "Введіть коректний баланс").showAndWait();
            return;
        }

        Account account = new Account(name, balance);

        if (selected == null) {
            accountDAO.save(account);
        } else {
            account.setId(selected.getId());
            accountDAO.update(account);
        }
        loadTable();
        clearForm();
    }

    @FXML
    private void delete() {
        if (selected == null) {
            new Alert(Alert.AlertType.WARNING, "Оберіть рахунок у таблиці").showAndWait();
            return;
        }
        for (Transaction t : transactionDAO.findAll()) {
            if (t.getAccount().getId().equals(selected.getId())) {
                new Alert(Alert.AlertType.WARNING, "Неможливо видалити рахунок, який має транзакції").showAndWait();
                return;
            }
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Видалити рахунок?");
        if (confirm.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            accountDAO.delete(selected.getId());
            loadTable();
            clearForm();
        }
    }

    @FXML
    private void clearForm() {
        selected = null;
        table.getSelectionModel().clearSelection();
        formTitle.setText("Новий рахунок");
        nameField.clear();
        balanceField.setText("0");
    }

    private void fillForm(Account account) {
        if (account == null) {
            return;
        }
        selected = account;
        formTitle.setText("Редагування");
        nameField.setText(account.getName());
        balanceField.setText(account.getBalance().toPlainString());
    }
}
