package com.kembo.service;

import com.kembo.model.Client;
import com.kembo.model.Score;
import com.kembo.model.Transaction;
import com.kembo.model.TransactionType;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

public class ScoreCalculator {
    private static final double BASE_SCORE = 500.0;
    private static final double MAX_TRANSACTION_BONUS = 200.0;
    private static final double MAX_TENURE_BONUS = 100.0;
    private static final double MAX_DIVERSITY_BONUS = 50.0;

    public Score calculateScore(Client client) {
        Client safeClient = Optional.ofNullable(client)
                .orElseThrow(() -> new IllegalArgumentException("Client ne peut pas être null"));

        List<Transaction> transactions = safeClient.getTransactions();

        double score = BASE_SCORE;

        long transactionCount = transactions.size();
        double volumeBonus = Math.min(transactionCount, MAX_TRANSACTION_BONUS);
        score += volumeBonus;

        Optional<LocalDateTime> oldestTransaction = transactions.stream()
                .map(Transaction::getTimestamp)
                .min(LocalDateTime::compareTo);

        if (oldestTransaction.isPresent()) {
            long years = ChronoUnit.YEARS.between(
                    oldestTransaction.get(),
                    LocalDateTime.now()
            );
            double tenureBonus = Math.min(years * 2, MAX_TENURE_BONUS);
            score += tenureBonus;
        }

        long distinctTypes = transactions.stream()
                .map(Transaction::getType)
                .distinct()
                .count();
        double diversityBonus = Math.min(distinctTypes * 25, MAX_DIVERSITY_BONUS);
        score += diversityBonus;

        if (safeClient.getBalance() > 0) {
            score += 50;
        }

        Map<TransactionType, Double> totalsByType = transactions.stream()
                .collect(Collectors.groupingBy(
                        Transaction::getType,
                        Collectors.summingDouble(Transaction::getAmount)
                ));

        double totalCredit = totalsByType.getOrDefault(TransactionType.CREDIT, 0.0);
        double totalDebit = totalsByType.getOrDefault(TransactionType.DEBIT, 0.0);

        if (totalDebit > 0) {
            double ratio = totalCredit / totalDebit;
            if (ratio > 1.2) {
                score += 100; // Bonus santé financière
            } else if (ratio < 0.5) {
                score -= 50; // Dépenses trop élevées
            }
        }

        // détection de comportement à risque
        boolean hasConsecutiveDebits = hasConsecutiveDebits(transactions);
        if (hasConsecutiveDebits) {
            score -= 50;
        }

        // Bonus pour régularité (au moins une transaction par mois)
        boolean hasRegularTransactions = hasRegularMonthlyTransactions(transactions);
        if (hasRegularTransactions) {
            score += 30;
        }

        score = Math.max(0, Math.min(100, score));

        return new Score(safeClient.getId(), safeClient.getName(), score);
    }

    // Calcul des scores pour plusieurs clients en PARALLÈLE
    public List<Score> calculateScoresParallel(List<Client> clients, int timeoutSeconds) {
        if (clients == null || clients.isEmpty()) {
            return Collections.emptyList();
        }

        List<CompletableFuture<Score>> futures = clients.stream()
                .map(client -> CompletableFuture.supplyAsync(() -> calculateScore(client)))
                .map(future -> future
                        .orTimeout(timeoutSeconds, TimeUnit.SECONDS)
                        .exceptionally(throwable -> new Score("error", "Erreur de calcul", 0.0))
                )
                .toList();

        return CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]))
                .thenApply(v -> futures.stream()
                        .map(CompletableFuture::join)
                        .collect(Collectors.toList())
                ).join();
    }

    private boolean hasConsecutiveDebits(List<Transaction> transactions) {
        if (transactions.size() < 5) return false;

        List<Transaction> sorted = transactions.stream()
                .sorted(Comparator.comparing(Transaction::getTimestamp))
                .toList();

        for (int i = 0; i <= sorted.size() - 5; i++) {
            boolean allDebits = true;
            for (int j = i; j < i + 5; j++) {
                if (sorted.get(j).getType() != TransactionType.DEBIT) {
                    allDebits = false;
                    break;
                }
            }
            if (allDebits) {
                return true;
            }
        }
        return false;
    }

    private boolean hasRegularMonthlyTransactions(List<Transaction> transactions) {
        if (transactions.isEmpty()) return false;

        Map<java.time.YearMonth, Long> transactionsByMonth = transactions.stream()
                .collect(Collectors.groupingBy(
                        t -> java.time.YearMonth.from(t.getTimestamp()),
                        Collectors.counting()
                ));
        long monthsWithTransactions = transactionsByMonth.values().stream()
                .filter(count -> count > 0)
                .count();

        return monthsWithTransactions >= 6;
    }

    public List<Score> getTopScores(List<Score> scores, int n) {
        return scores.stream()
                .sorted(Comparator.comparing(Score::getValue).reversed())
                .limit(n)
                .collect(Collectors.toList());
    }

    public Map<String, Double> getScoreStatistics(List<Score> scores) {
        DoubleSummaryStatistics stats = scores.stream()
                .mapToDouble(Score::getValue)
                .summaryStatistics();

        Map<String, Double> result = new LinkedHashMap<>();
        result.put("min", stats.getMin());
        result.put("max", stats.getMax());
        result.put("average", stats.getAverage());
        result.put("count", (double) stats.getCount());
        return result;
    }
}
