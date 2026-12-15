package io.github.k3n0su.wxanticheat.behavioral.feature;

import io.github.k3n0su.wxanticheat.behavioral.stats.Autocorrelation;
import io.github.k3n0su.wxanticheat.behavioral.stats.Entropy;
import io.github.k3n0su.wxanticheat.behavioral.stats.SequenceSimilarity;
import io.github.k3n0su.wxanticheat.behavioral.stats.Statistics;
import io.github.k3n0su.wxanticheat.player.PlayerData;

public final class MacroFeatureExtractor {

    private MacroFeatureExtractor() {
    }

    private static final long WINDOW_MS = 8000;

    public static FeatureVector extract(PlayerData data, int minSamples) {
        FeatureVector fv = new FeatureVector();
        long now = System.currentTimeMillis();

        double[] attacks = data.combat().recentAttackIntervals(now, WINDOW_MS);
        double[] sprints = data.action().recentSprintIntervals(now, WINDOW_MS);

        double[] series;
        if (attacks.length >= minSamples) {
            series = attacks;
        } else if (sprints.length >= minSamples) {
            series = sprints;
        } else {
            return fv.markInsufficient();
        }

        double cv = Statistics.coefficientOfVariation(series);
        fv.put("timingTooRegular", clamp((0.12 - cv) / 0.12));

        fv.put("timingEntropyLow", 1.0 - Entropy.normalizedShannon(series, 12));

        fv.put("timingPeriodic", Autocorrelation.strongestPeak(series, 2, Math.min(16, series.length / 2)));

        fv.put("sequenceRepeats", SequenceSimilarity.selfSimilarity(series));

        fv.put("timingTickAligned", tickAlignment(series));

        return fv;
    }

    private static double tickAlignment(double[] series) {
        double total = 0;
        int n = 0;
        for (double v : series) {
            if (v <= 0) continue;
            double off = v % 50.0;
            double nearest = Math.min(off, 50.0 - off);
            total += nearest;
            n++;
        }
        if (n == 0) return 0;
        double avgOff = total / n;
        return clamp((10.0 - avgOff) / 10.0);
    }

    private static double clamp(double v) {
        return Math.max(0.0, Math.min(1.0, v));
    }
}
