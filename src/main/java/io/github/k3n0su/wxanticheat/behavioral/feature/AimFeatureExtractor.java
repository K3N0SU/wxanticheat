package io.github.k3n0su.wxanticheat.behavioral.feature;

import io.github.k3n0su.wxanticheat.behavioral.stats.Entropy;
import io.github.k3n0su.wxanticheat.behavioral.stats.Statistics;
import io.github.k3n0su.wxanticheat.util.MathUtil;

import io.github.k3n0su.wxanticheat.player.PlayerData;

public final class AimFeatureExtractor {

    private AimFeatureExtractor() {
    }

    public static FeatureVector extract(PlayerData data, int minSamples) {
        FeatureVector fv = new FeatureVector();
        if (data.rotation().yawDeltas().size() < minSamples) {
            return fv.markInsufficient();
        }

        double[] yaw = data.rotation().yawDeltas().toArrayOldestFirst();
        double[] pitch = data.rotation().pitchDeltas().toArrayOldestFirst();
        double[] yawAccel = data.rotation().yawAccel().toArrayOldestFirst();

        fv.put("aimEntropyLow", 1.0 - Entropy.normalizedShannon(yaw, 16));

        fv.put("aimConstantIncrement", constantIncrementRatio(yaw, 0.02));

        double accelCv = Statistics.coefficientOfVariation(yawAccel);
        fv.put("aimTooSmooth", clamp((0.30 - accelCv) / 0.30));

        fv.put("aimGcdAnomaly", gcdAnomaly(yaw));

        fv.put("aimLinear", linearity(yaw, pitch));

        return fv;
    }

    private static double constantIncrementRatio(double[] x, double eps) {
        if (x.length < 3) return 0;
        int constant = 0, considered = 0;
        for (int i = 1; i < x.length; i++) {
            if (x[i] < 1.0e-3 && x[i - 1] < 1.0e-3) continue;
            considered++;
            if (Math.abs(x[i] - x[i - 1]) < eps) constant++;
        }
        return considered == 0 ? 0 : (double) constant / considered;
    }

    private static double gcdAnomaly(double[] yaw) {
        float[] f = new float[yaw.length];
        int n = 0;
        for (double v : yaw) {
            if (v > 1.0e-3) f[n++] = (float) v;
        }
        if (n < 6) return 0;
        long gcd = MathUtil.rotationGcd(f, n);
        if (gcd <= 1) return 0;
        double quantum = gcd / 1_000_000.0;
        double residual = 0;
        for (int i = 0; i < n; i++) {
            double steps = f[i] / quantum;
            residual += Math.abs(steps - Math.round(steps));
        }
        return clamp((residual / n) / 0.25);
    }

    private static double linearity(double[] yaw, double[] pitch) {
        int n = Math.min(yaw.length, pitch.length);
        if (n < 6) return 0;
        double[] ratio = new double[n];
        int m = 0;
        for (int i = 0; i < n; i++) {
            if (yaw[i] > 0.05 && pitch[i] > 0.01) ratio[m++] = pitch[i] / yaw[i];
        }
        if (m < 6) return 0;
        double[] r = java.util.Arrays.copyOf(ratio, m);
        double cv = Statistics.coefficientOfVariation(r);
        return clamp((0.15 - cv) / 0.15);
    }

    private static double clamp(double v) {
        return Math.max(0.0, Math.min(1.0, v));
    }
}
