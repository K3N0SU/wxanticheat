package io.github.k3n0su.wxanticheat.behavioral.stats;

public final class Statistics {

    private Statistics() {
    }

    public static double mean(double[] x) {
        if (x.length == 0) return 0;
        double s = 0;
        for (double v : x) s += v;
        return s / x.length;
    }

    public static double variance(double[] x) {
        if (x.length < 2) return 0;
        double m = mean(x);
        double s = 0;
        for (double v : x) {
            double d = v - m;
            s += d * d;
        }
        return s / (x.length - 1);
    }

    public static double stdDev(double[] x) {
        return Math.sqrt(variance(x));
    }

    public static double coefficientOfVariation(double[] x) {
        double m = mean(x);
        if (Math.abs(m) < 1.0e-9) return 0;
        return stdDev(x) / m;
    }

    public static double skewness(double[] x) {
        int n = x.length;
        if (n < 3) return 0;
        double m = mean(x);
        double sd = stdDev(x);
        if (sd < 1.0e-9) return 0;
        double s = 0;
        for (double v : x) {
            double d = (v - m) / sd;
            s += d * d * d;
        }
        return (n / ((double) (n - 1) * (n - 2))) * s;
    }

    public static double kurtosis(double[] x) {
        int n = x.length;
        if (n < 4) return 0;
        double m = mean(x);
        double var = variance(x);
        if (var < 1.0e-9) return 0;
        double s = 0;
        for (double v : x) {
            double d = v - m;
            s += d * d * d * d;
        }
        return (s / n) / (var * var) - 3.0;
    }

    public static double min(double[] x) {
        double m = Double.MAX_VALUE;
        for (double v : x) if (v < m) m = v;
        return x.length == 0 ? 0 : m;
    }

    public static double max(double[] x) {
        double m = -Double.MAX_VALUE;
        for (double v : x) if (v > m) m = v;
        return x.length == 0 ? 0 : m;
    }
}
