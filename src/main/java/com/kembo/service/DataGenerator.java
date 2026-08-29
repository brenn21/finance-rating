package com.kembo.service;

import com.kembo.model.Client;
import com.kembo.model.Transaction;
import com.kembo.model.TransactionType;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class DataGenerator {

    private static final ThreadLocalRandom RANDOM = ThreadLocalRandom.current();
    private static final List<String> CLIENT_NAMES = Arrays.asList(
            "Gloire", "Mfouna", "Brenn", "Kiangebene", "Dove"
    );

    public List<Client> generateClients(int clientCount, int minTransactions, int maxTransactions) {
        List<Client> clients = new ArrayList<>();

        for (int i = 0; i < clientCount; i++) {
            String clientId = "CLT" + String.format("%04d", i + 1);
            String name = CLIENT_NAMES.get(RANDOM.nextInt(CLIENT_NAMES.size()));

            int transactionCount = RANDOM.nextInt(minTransactions, maxTransactions + 1);
            List<Transaction> transactions = generateTransactions(clientId, transactionCount);

            Client client = Client.builder()
                    .withId(clientId)
                    .withName(name + " " + (i + 1))
                    .withTransactions(transactions)
                    .builder();
            clients.add(client);
        }

        return clients;
    }

    private List<Transaction> generateTransactions(String clientId, int count) {
        List<Transaction> transactions = new ArrayList<>();

        LocalDateTime startDate = LocalDateTime.now().minus(3, ChronoUnit.YEARS);
        LocalDateTime currentDate = startDate;

        for (int i = 0; i < count; i++) {
            currentDate = currentDate.plus(RANDOM.nextInt(1, 31), ChronoUnit.DAYS);

            TransactionType type = RANDOM.nextDouble() < 0.6 ? TransactionType.DEBIT : TransactionType.CREDIT;

            double amount;
            if (type == TransactionType.CREDIT) {
                amount = RANDOM.nextDouble(1000, 5000); // Salaire ou virement
            } else {
                amount = RANDOM.nextDouble(10, 500); // Dépenses courantes
            }
            amount = Math.round(amount * 100.0) / 100.0;

            String description = generateDescription(type);

            Transaction transaction = Transaction.builder()
                    .withId((long) i + 1)
                    .withClientId(clientId)
                    .withAmount(amount)
                    .withTimestamp(currentDate)
                    .withType(type)
                    .withDescription(description)
                    .build();
            transactions.add(transaction);
        }

        return transactions;
    }

    private String generateDescription(TransactionType type){
        List<String> description = type == TransactionType.CREDIT
                ? Arrays.asList("Salaire", "Virement reçu", "Remboursement", "Cadeau", "Intérêts")
                : Arrays.asList("Achat alimentaire", "Paiement loyer", "Transport", "Loisirs", "Facture", "Restaurant");
        return description.get(RANDOM.nextInt(description.size()));
    }

}
