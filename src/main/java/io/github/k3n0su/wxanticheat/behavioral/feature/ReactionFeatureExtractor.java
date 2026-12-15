package io.github.k3n0su.wxanticheat.behavioral.feature;

import io.github.k3n0su.wxanticheat.behavioral.stats.OutlierDetector;
import io.github.k3n0su.wxanticheat.behavioral.stats.Statistics;
import io.github.k3n0su.wxanticheat.player.PlayerData;

public final class ReactionFeatureExtractor {

    private ReactionFeatureExtractor() {
    }

    public static FeatureVector extract(PlayerData data, int minSamples) {
        FeatureVector fv = new FeatureVector();
        if (data.profile().reactionTimes().size() < minSamples) {
            return fv.markInsufficient();
        }

        double[] rt = data.profile().reactionTimes().toArrayOldestFirst();
        double median = OutlierDetector.median(rt);
        double cv = Statistics.coefficientOfVariation(rt);

        fv.put("reactionTooFast", clamp((120.0 - median) / 120.0));

        fv.put("reactionTooConsistent", clamp((0.18 - cv) / 0.18));

        int fast = 0;
        for (double v : rt) if (v < 90.0) fast++;
        fv.put("reactionSubHumanShare", clamp((double) fast / rt.length / 0.5));

        return fv;
    }

    private static double clamp(double v) {
        return Math.max(0.0, Math.min(1.0, v));
    }
}
