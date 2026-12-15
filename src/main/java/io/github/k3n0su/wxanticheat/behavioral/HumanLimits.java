package io.github.k3n0su.wxanticheat.behavioral;

public final class HumanLimits {

    private HumanLimits() {
    }

    public static final double MIN_REACTION_MS = 100.0;

    public static final double MIN_TIMING_JITTER_MS = 8.0;

    public static final int MACRO_PROOF_SAMPLES = 30;

    public static double macroSeverity(double cv, double entropy, int n,
                                       double cvGate, double entropyGate, int minSamples) {
        if (n < minSamples) return -1.0;
        if (cv >= cvGate || entropy >= entropyGate) return -1.0;

        double tight = clamp((cvGate - cv) / cvGate);
        double sustain = clamp((double) (n - minSamples)
                / Math.max(1, MACRO_PROOF_SAMPLES - minSamples));
        return clamp(0.30 + 0.40 * tight + 0.40 * sustain);
    }

    private static double clamp(double v) {
        return Math.max(0.0, Math.min(1.0, v));
    }
}
