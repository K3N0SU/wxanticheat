package io.github.k3n0su.wxanticheat.behavioral.model;

import io.github.k3n0su.wxanticheat.behavioral.feature.FeatureVector;

import java.util.Map;

public final class HeuristicModel implements BehaviorModel {

    private final double sensitivity;

    public HeuristicModel(double sensitivity) {
        this.sensitivity = sensitivity;
    }

    @Override
    public double score(FeatureVector features) {
        Map<String, Double> all = features.all();
        if (all.isEmpty()) return 0.0;

        double sum = 0;
        double n = 0;
        double maxFeature = 0;
        for (double v : all.values()) {
            sum += v * v;
            n++;
            if (v > maxFeature) maxFeature = v;
        }
        double rms = Math.sqrt(sum / n);

        double blended = 0.65 * rms + 0.35 * maxFeature;
        return Math.max(0.0, Math.min(1.0, blended * sensitivity));
    }

    @Override
    public String name() {
        return "Heuristic";
    }
}
