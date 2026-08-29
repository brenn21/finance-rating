package com.kembo.model;

import java.time.LocalDateTime;
import java.util.Objects;

public class Transaction {
    private final Long id;
    private final String clientId;
    private final double amount;
    private final LocalDateTime timestamp;
    private final TransactionType type;
    private final String description;

    private Transaction(Builder builder) {
        this.id = builder.id;
        this.clientId = builder.clientId;
        this.amount = builder.amount;
        this.timestamp = builder.timestamp;
        this.type = builder.type;
        this.description = builder.description;
    }

    public Long getId() { return id; }
    public String getClientId() { return clientId; }
    public double getAmount() { return amount; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public TransactionType getType() { return type; }
    public String getDescription() { return description; }

    public static class Builder {
        private Long id;
        private String clientId;
        private double amount;
        private LocalDateTime timestamp;
        private TransactionType type;
        private String description;

        public Builder withId(Long id) {
            this.id = id;
            return this;
        }

        public Builder withClientId(String clientId) {
            this.clientId = clientId;
            return this;
        }

        public Builder withAmount(double amount) {
            if (amount < 0) {
                throw new IllegalArgumentException("Le montant ne peut pas être négatif");
            }
            this.amount = amount;
            return this;
        }

        public Builder withTimestamp(LocalDateTime timestamp) {
            this.timestamp = timestamp;
            return this;
        }

        public Builder withType(TransactionType type) {
            this.type = type;
            return this;
        }

        public Builder withDescription(String description) {
            this.description = description;
            return this;
        }

        public Transaction build() {
            // Validation des champs obligatoires
            Objects.requireNonNull(clientId, "clientId est obligatoire");
            Objects.requireNonNull(timestamp, "timestamp est obligatoire");
            Objects.requireNonNull(type, "type est obligatoire");

            if (amount == 0.0) {
                throw new IllegalArgumentException("Le montant doit être différent de 0");
            }

            return new Transaction(this);
        }
    }

    public static Builder builder() {
        return new Builder();
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Transaction that = (Transaction) o;
        return Double.compare(amount, that.amount) == 0 && Objects.equals(id, that.id) && Objects.equals(clientId, that.clientId) && Objects.equals(timestamp, that.timestamp) && type == that.type && Objects.equals(description, that.description);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, clientId, amount, timestamp, type, description);
    }

    @Override
    public String toString() {
        return "Transaction{" +
                "id=" + id +
                ", clientId='" + clientId + '\'' +
                ", amount=" + amount +
                ", timestamp=" + timestamp +
                ", type=" + type +
                ", description='" + description + '\'' +
                '}';
    }
}
