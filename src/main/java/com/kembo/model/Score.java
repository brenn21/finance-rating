package com.kembo.model;

public class Score {
    private final String clientId;
    private final String clientName;
    private final double value;
    private final Rating rating;

    public enum Rating {
        EXCELLENT(800, 1000, "🏆"),
        GOOD(700, 799, "✅"),
        AVERAGE(600, 699, "📊"),
        FAIR(500, 599, "⚠️"),
        POOR(0, 499, "🔴");

        private final int min;
        private final int max;
        public final String emoji;

        Rating(int min, int max, String emoji) {
            this.min = min;
            this.max = max;
            this.emoji = emoji;
        }

        public static Rating fromScore(double score) {
            int intScore = (int) score;
            for (Rating r : values()) {
                if (intScore >= r.min && intScore <= r.max) {
                    return r;
                }
            }
            return POOR;
        }
    }
    public Score(String clientId, String clientName, double value) {
        if (value < 0 || value > 1000) {
            throw new IllegalArgumentException("Le score doit être entre 0 et 1000");
        }
        this.clientId = clientId;
        this.clientName = clientName;
        this.value = value;
        this.rating = Rating.fromScore(value);
    }

    public String getClientId() { return clientId; }
    public String getClientName() { return clientName; }
    public double getValue() { return value; }
    public Rating getRating() { return rating; }
    public String getEmoji() { return rating.emoji; }

    @Override
    public String toString() {
        return "Score{" +
                "clientId='" + clientId + '\'' +
                ", clientName='" + clientName + '\'' +
                ", value=" + value +
                ", rating=" + rating +
                '}';
    }
}
