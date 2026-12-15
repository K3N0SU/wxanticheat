package io.github.k3n0su.wxanticheat.behavioral.feature;

import java.util.LinkedHashMap;
import java.util.Map;

public final class FeatureVector {

    private final Map<String, Double> features = new LinkedHashMap<>();
    private boolean sufficientData = true;

    public FeatureVector put(String name, double value) {
        features.put(name, Math.max(0.0, Math.min(1.0, value)));
        return this;
    }

    public double get(String name) {
        return features.getOrDefault(name, 0.0);
    }

    public Map<String, Double> all() {
        return features;
    }

    public boolean isEmpty() {
        return features.isEmpty();
    }

    public FeatureVector markInsufficient() {
        this.sufficientData = false;
        return this;
    }

    public boolean hasSufficientData() {
        return sufficientData;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, Double> e : features.entrySet()) {
            if (sb.length() > 0) sb.append(' ');
            sb.append(e.getKey()).append('=').append(String.format("%.2f", e.getValue()));
        }
        return sb.toString();
    }
}
