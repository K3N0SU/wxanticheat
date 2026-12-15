package io.github.k3n0su.wxanticheat.util;

public final class MathUtil {

    private MathUtil() {
    }

    public static double clamp(double v, double min, double max) {
        return v < min ? min : (v > max ? max : v);
    }

    public static float wrapDegrees(float deg) {
        float d = deg % 360.0f;
        if (d >= 180.0f) d -= 360.0f;
        if (d < -180.0f) d += 360.0f;
        return d;
    }

    public static float angleDelta(float a, float b) {
        return Math.abs(wrapDegrees(a - b));
    }

    public static double hypot2d(double dx, double dz) {
        return Math.sqrt(dx * dx + dz * dz);
    }

    public static long gcd(long a, long b) {
        a = Math.abs(a);
        b = Math.abs(b);
        while (b != 0) {
            long t = b;
            b = a % b;
            a = t;
        }
        return a;
    }

    public static long rotationGcd(float[] deltas, int count) {
        long g = 0;
        for (int i = 0; i < count; i++) {
            float d = Math.abs(deltas[i]);
            if (d < 1.0e-4f) continue;
            long scaled = Math.round(d * 1_000_000.0);
            g = (g == 0) ? scaled : gcd(g, scaled);
            if (g <= 1) break;
        }
        return g;
    }

    public static double round(double value, int places) {
        double factor = Math.pow(10, places);
        return Math.round(value * factor) / factor;
    }
}
