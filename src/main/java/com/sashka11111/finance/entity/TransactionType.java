package com.sashka11111.finance.entity;

public enum TransactionType {
    INCOME("Дохід"),
    EXPENSE("Витрата");

    private final String title;

    TransactionType(String title) {
        this.title = title;
    }

    @Override
    public String toString() {
        return title;
    }
}
