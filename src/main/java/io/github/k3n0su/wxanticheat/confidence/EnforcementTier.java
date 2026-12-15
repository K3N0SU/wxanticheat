package io.github.k3n0su.wxanticheat.confidence;

public enum EnforcementTier {

    MONITORING("Monitoring", 0.0),
    ALERT("Staff Alert", 50.0),
    STRONG("Strong Suspicion", 75.0),
    HIGH("High Confidence", 90.0),
    EXTREME("Extremely High", 99.0);

    private final String label;
    private final double minScore;

    EnforcementTier(String label, double minScore) {
        this.label = label;
        this.minScore = minScore;
    }

    public String label() {
        return label;
    }

    public double minScore() {
        return minScore;
    }

    public static EnforcementTier fromScore(double score) {
        EnforcementTier result = MONITORING;
        for (EnforcementTier t : values()) {
            if (score >= t.minScore) result = t;
        }
        return result;
    }

    public boolean atLeast(EnforcementTier other) {
        return this.ordinal() >= other.ordinal();
    }
}
