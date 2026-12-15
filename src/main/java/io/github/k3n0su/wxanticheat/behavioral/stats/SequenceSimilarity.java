package io.github.k3n0su.wxanticheat.behavioral.stats;

public final class SequenceSimilarity {

    private SequenceSimilarity() {
    }

    public static double selfSimilarity(double[] x) {
        if (x.length < 8) return 0;
        int half = x.length / 2;
        double[] a = java.util.Arrays.copyOfRange(x, 0, half);
        double[] b = java.util.Arrays.copyOfRange(x, half, half * 2);

        double dtw = normalizedDtw(a, b);
        double spread = Statistics.stdDev(x);
        if (spread < 1.0e-9) return 1.0;
        double norm = dtw / spread;
        return Math.max(0.0, 1.0 - Math.min(1.0, norm));
    }

    private static double normalizedDtw(double[] a, double[] b) {
        int n = a.length, m = b.length;
        double[] prev = new double[m + 1];
        double[] cur = new double[m + 1];
        java.util.Arrays.fill(prev, Double.MAX_VALUE / 4);
        prev[0] = 0;
        for (int i = 1; i <= n; i++) {
            cur[0] = Double.MAX_VALUE / 4;
            for (int j = 1; j <= m; j++) {
                double cost = Math.abs(a[i - 1] - b[j - 1]);
                cur[j] = cost + Math.min(prev[j], Math.min(cur[j - 1], prev[j - 1]));
            }
            double[] tmp = prev;
            prev = cur;
            cur = tmp;
        }
        return prev[m] / Math.max(1, (n + m));
    }
}
