package com.kembo.service;

import com.kembo.model.Score;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class ReportGenerator {
    private static final String SEPARATOR = "*".repeat(80);
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    public String generateFullReport(List<Score> scores, Map<String, Double> statistics) {
        StringBuilder report = new StringBuilder();

        // En-tête
        report.append(SEPARATOR).append("\n\n");
        report.append("   📊 RAPPORT DE NOTATION FINANCIÈRE\n");
        report.append(" Généré le :").append(LocalDateTime.now().format(DATE_TIME_FORMATTER)).append("\n");
        report.append(SEPARATOR).append("\n\n");

        // Statistiques globales
        report.append("📈 STATISTIQUES GLOBALES\n");
        report.append("-".repeat(50)).append("\n");
        statistics.forEach((key, value) -> report.append(String.format("  %-10s: %.2f\n", key, value)));
        report.append("\n");

        report.append("🏆 TOP 10 MEILLEURS SCORES\n");
        report.append("-".repeat(50)).append("\n");
        scores.stream()
                .sorted((s1, s2) -> Double.compare(s2.getValue(), s1.getValue()))
                .limit(10)
                .forEach(score -> report.append(" ").append(score).append("\n"));
        report.append("\n");

        // Distribution des notations
        report.append("📊 DISTRIBUTION DES NOTATIONS\n");
        report.append("-".repeat(50)).append("\n");
        Map<Score.Rating, Long> distribution = scores.stream()
                .collect(Collectors.groupingBy(Score::getRating, Collectors.counting()));

        distribution.forEach((rating, count) -> report.append(String.format("  %s %-10s: %d clients\n",
                rating.emoji, rating.name(), count))
        );
        report.append("\n");

        report.append("⚠️ CLIENTS À RISQUE (score < 500)\n");
        report.append("-".repeat(50)).append("\n");
        scores.stream()
                .filter(s -> s.getValue() < 500)
                .forEach(score -> report.append("  🔴 ").append(score.getClientName())
                        .append(" (").append(String.format("%.2f", score.getValue())).append(")\n")
                );

        if (scores.stream().noneMatch(s -> s.getValue() < 500)) {
            report.append("  ✅ Aucun client à risque détecté !\n");
        }
        report.append("\n");

        report.append(SEPARATOR).append("\n");
        report.append("Fin du rapport.\n");

        return report.toString();
    }

    // Génère un rapport simplifié (CSV-like)
    public String generateCompactReport(List<Score> scores) {
            return scores.stream()
                    .map(s -> String.format("%s;%.2f;%s", s.getClientId(), s.getValue(), s.getRating().name()))
                    .collect(Collectors.joining("\n", "Client;Score;Rating", ""));
    }

    public void printReport(String report) {
        System.out.println(report);
    }

}
