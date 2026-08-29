package com.kembo.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Client {
    private final String id;
    private final String name;
    private final List<Transaction> transactions;

    private Client(Builder builder){
        this.id = builder.id;
        this.name = builder.name;
        this.transactions = Collections.unmodifiableList(
                new ArrayList<>(builder.transactions)
        );
    }
    public String getId() { return id; }
    public String getName() { return name; }

    public List<Transaction> getTransactions() {
        return transactions;
    }
    public double getBalance() {
        return transactions.stream()
                .mapToDouble(
                        t-> t.getType() == TransactionType.CREDIT ? t.getAmount() : -t.getAmount()
                )
                .sum();
    }
    public static class Builder {
        private String id;
        private String name;
        private List<Transaction> transactions = new ArrayList<>();

        public Builder withId(String id) {
            this.id = id;
            return this;
        }
        public Builder withName(String name) {
            this.name = name;
            return this;
        }
        public Builder withTransactions(List<Transaction> transactions) {
            this.transactions = transactions;
            return this;
        }
        public Builder addTransaction(Transaction transaction) {
            this.transactions.add(transaction);
            return this;
        }
        public Client builder() {
            Objects.requireNonNull(id, "ID client obligatoire");
            Objects.requireNonNull(name, "Nom client obligatoire");
            return new Client(this);
        }
    }
    public static Builder builder() {
        return new Builder();
    }
}
