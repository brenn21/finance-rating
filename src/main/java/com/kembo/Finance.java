package com.kembo;

import com.kembo.model.Client;
import com.kembo.model.Score;
import com.kembo.service.DataGenerator;
import com.kembo.service.ReportGenerator;
import com.kembo.service.ScoreCalculator;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;

public class Finance {
    public static void main(String[] args) {

        System.out.println();
        System.out.println("Finance - App");
        System.out.println("🚀 Lancement du Moteur de Notation Financière\n");

        // Initialisation des services
        DataGenerator dataGenerator = new DataGenerator();
        ScoreCalculator calculator = new ScoreCalculator();
        ReportGenerator reportGenerator = new ReportGenerator();

        // Generation des donnees
        System.out.println("📊 Génération des données...");
        List<Client> clients = dataGenerator.generateClients(100, 10, 50);
        System.out.println("✅ " + clients.size() + " clients générés avec succès\n");

        // Calcul des scores en parallèle
        Instant start = Instant.now();

        List<Score> scores = calculator.calculateScoresParallel(clients, 10);

        Instant end = Instant.now();
        Duration duration = Duration.between(start, end);
        System.out.println("✅ Calcul terminé en " + duration.toMillis() + " ms (" + scores.size() + " scores)\n");

        // Statistiques
        Map<String, Double> statistics = calculator.getScoreStatistics(scores);

        // Top 10
        List<Score> top10 = calculator.getTopScores(scores, 10);
        System.out.println("🏆 TOP 10 DES SCORES :");
        top10.forEach(score -> System.out.println(" " + score));
        System.out.println();

        // Generation du rapport
        System.out.println("📄 Génération du rapport...");
        String report = reportGenerator.generateFullReport(scores, statistics);

        // Client avec beaucoup de transactions
        List<Client> largeClient = dataGenerator.generateClients(5, 500, 800);
        Score largeScore = calculator.calculateScore(largeClient.get(0));
        System.out.println("   Client avec 500 transactions : " + largeScore);

        // Sauvegarde du rapport
        reportGenerator.printReport(report);

        System.out.println("\n✅ Moteur de notation terminé avec succès !");
    }
}
