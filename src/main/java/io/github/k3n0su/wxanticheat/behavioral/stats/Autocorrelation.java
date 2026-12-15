package io.github.k3n0su.wxanticheat.behavioral.stats;

public final class Autocorrelation {

    private Autocorrelation() {
    }

    public static double at(double[] x, int lag) {
        int n = x.length;
        if (lag <= 0 || lag >= n) return 0;
        double mean = Statistics.mean(x);
        double num = 0, den = 0;
        for (int i = 0; i < n; i++) {
            double d = x[i] - mean;
            den += d * d;
            if (i + lag < n) {
                num += d * (x[i + lag] - mean);
            }
        }
        return den < 1.0e-9 ? 0 : num / den;
    }

    public static double strongestPeak(double[] x, int minLag, int maxLag) {
        double best = 0;
        int hi = Math.min(maxLag, x.length - 1);
        for (int lag = minLag; lag <= hi; lag++) {
            double v = Math.abs(at(x, lag));
            if (v > best) best = v;
        }
        return best;
    }
}
