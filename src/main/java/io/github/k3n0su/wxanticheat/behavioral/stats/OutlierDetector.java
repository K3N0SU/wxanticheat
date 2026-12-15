package io.github.k3n0su.wxanticheat.behavioral.stats;

public final class OutlierDetector {

    private OutlierDetector() {
    }

    public static double median(double[] x) {
        if (x.length == 0) return 0;
        double[] copy = x.clone();
        java.util.Arrays.sort(copy);
        int mid = copy.length / 2;
        return (copy.length % 2 == 0) ? (copy[mid - 1] + copy[mid]) / 2.0 : copy[mid];
    }

    public static double mad(double[] x) {
        if (x.length == 0) return 0;
        double med = median(x);
        double[] dev = new double[x.length];
        for (int i = 0; i < x.length; i++) dev[i] = Math.abs(x[i] - med);
        return median(dev);
    }

    public static double modifiedZScore(double value, double[] sample) {
        double med = median(sample);
        double mad = mad(sample);
        if (mad < 1.0e-9) return 0;
        return 0.6745 * (value - med) / mad;
    }
}
