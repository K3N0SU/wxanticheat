package io.github.k3n0su.wxanticheat.behavioral.model;

import io.github.k3n0su.wxanticheat.behavioral.feature.FeatureVector;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Logger;

public final class LogisticModel implements BehaviorModel {

    private static final Map<String, Double> DEFAULT_WEIGHTS = buildDefaults();
    private static final double DEFAULT_BIAS = -3.5;

    private final Map<String, Double> weights;
    private final double bias;
    private final String source;

    public LogisticModel(Map<String, Double> overrides, double bias, String source) {
        this.weights = new HashMap<>(DEFAULT_WEIGHTS);
        if (overrides != null) this.weights.putAll(overrides);
        this.bias = bias;
        this.source = source;
    }

    private static Map<String, Double> buildDefaults() {
        Map<String, Double> m = new HashMap<>();
        m.put("aimEntropyLow", 2.6);
        m.put("aimConstantIncrement", 3.0);
        m.put("aimTooSmooth", 2.6);
        m.put("aimGcdAnomaly", 2.2);
        m.put("aimLinear", 2.0);
        m.put("timingTooRegular", 2.8);
        m.put("timingEntropyLow", 2.4);
        m.put("timingPeriodic", 2.2);
        m.put("sequenceRepeats", 2.0);
        m.put("timingTickAligned", 2.4);
        m.put("reactionTooFast", 2.8);
        m.put("reactionTooConsistent", 2.4);
        m.put("reactionSubHumanShare", 3.0);
        return m;
    }

    @Override
    public double score(FeatureVector features) {
        double z = bias;
        for (Map.Entry<String, Double> e : features.all().entrySet()) {
            z += weights.getOrDefault(e.getKey(), 0.0) * e.getValue();
        }
        return 1.0 / (1.0 + Math.exp(-z));
    }

    @Override
    public String name() {
        return "Logistic(" + source + ")";
    }

    public static LogisticModel load(Path modelFile, Map<String, Double> configWeights,
                                     double configBias, Logger logger) {
        if (modelFile != null && Files.exists(modelFile)) {
            try {
                String raw = Files.readString(modelFile);
                com.google.gson.JsonObject root =
                        com.google.gson.JsonParser.parseString(raw).getAsJsonObject();
                double bias = root.has("bias") ? root.get("bias").getAsDouble() : DEFAULT_BIAS;
                Map<String, Double> w = new HashMap<>();
                if (root.has("weights")) {
                    for (var e : root.getAsJsonObject("weights").entrySet()) {
                        w.put(e.getKey(), e.getValue().getAsDouble());
                    }
                }
                logger.info("WXAnticheat: loaded trained ML model from model.json (" + w.size() + " weights).");
                return new LogisticModel(w, bias, "trained");
            } catch (Exception e) {
                logger.warning("WXAnticheat: failed to read model.json, using defaults: " + e.getMessage());
            }
        }
        return new LogisticModel(configWeights, configBias, "default");
    }
}
