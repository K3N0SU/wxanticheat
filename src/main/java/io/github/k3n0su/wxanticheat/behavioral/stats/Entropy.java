package io.github.k3n0su.wxanticheat.behavioral.stats;

public final class Entropy {

    private Entropy() {
    }

    public static double normalizedShannon(double[] x, int bins) {
        if (x.length < 2 || bins < 2) return 1.0;
        double min = Statistics.min(x);
        double max = Statistics.max(x);
        double range = max - min;
        if (range < 1.0e-9) return 0.0;

        int[] counts = new int[bins];
        for (double v : x) {
            int idx = (int) ((v - min) / range * (bins - 1));
            if (idx < 0) idx = 0;
            if (idx >= bins) idx = bins - 1;
            counts[idx]++;
        }
        double h = 0;
        for (int c : counts) {
            if (c == 0) continue;
            double p = (double) c / x.length;
            h -= p * (Math.log(p) / Math.log(2));
        }
        double maxH = Math.log(bins) / Math.log(2);
        return maxH < 1.0e-9 ? 0 : h / maxH;
    }
}
