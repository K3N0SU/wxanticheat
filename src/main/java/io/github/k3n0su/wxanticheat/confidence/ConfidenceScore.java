package io.github.k3n0su.wxanticheat.confidence;

import io.github.k3n0su.wxanticheat.util.MathUtil;

public final class ConfidenceScore {

    private double value;
    private long lastUpdate;

    private final double decayPerSecond;

    public ConfidenceScore(double decayPerSecond) {
        this.decayPerSecond = decayPerSecond;
    }

    private synchronized void decay(long now) {
        if (lastUpdate == 0) {
            lastUpdate = now;
            return;
        }
        double seconds = (now - lastUpdate) / 1000.0;
        if (seconds > 0) {
            value = Math.max(0.0, value - seconds * decayPerSecond);
            lastUpdate = now;
        }
    }

    public synchronized double add(double amount, long now) {
        decay(now);
        value = MathUtil.clamp(value + amount, 0.0, 100.0);
        lastUpdate = now;
        return value;
    }

    public synchronized double get(long now) {
        decay(now);
        return value;
    }

    public synchronized double rawValue() {
        return value;
    }
}
