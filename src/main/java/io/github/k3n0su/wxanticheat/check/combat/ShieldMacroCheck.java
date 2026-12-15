package io.github.k3n0su.wxanticheat.check.combat;

import io.github.k3n0su.wxanticheat.WXAnticheat;
import io.github.k3n0su.wxanticheat.behavioral.HumanLimits;
import io.github.k3n0su.wxanticheat.behavioral.stats.Entropy;
import io.github.k3n0su.wxanticheat.behavioral.stats.Statistics;
import io.github.k3n0su.wxanticheat.check.Check;
import io.github.k3n0su.wxanticheat.check.CheckType;
import io.github.k3n0su.wxanticheat.check.Trigger;
import io.github.k3n0su.wxanticheat.packet.ActionType;
import io.github.k3n0su.wxanticheat.player.PlayerData;

public final class ShieldMacroCheck extends Check {

    private static final int MIN_SAMPLES = 12;
    private static final long WINDOW_MS = 8000;
    private static final double CV_GATE = 0.08;
    private static final double ENTROPY_GATE = 0.45;

    public ShieldMacroCheck(WXAnticheat plugin) {
        super(plugin, CheckType.SHIELD_MACRO, Trigger.ACTION);
    }

    @Override
    public void onAction(PlayerData data, ActionType action) {
        if (!action.isUseTransition()) return;
        double[] intervals = data.action().recentUseIntervals(System.currentTimeMillis(), WINDOW_MS);
        if (intervals.length < MIN_SAMPLES) return;
        double cv = Statistics.coefficientOfVariation(intervals);
        double entropy = Entropy.normalizedShannon(intervals, 12);
        observe("cv", cv);
        observe("entropy", entropy);

        double severity = HumanLimits.macroSeverity(cv, entropy, intervals.length,
                CV_GATE, ENTROPY_GATE, MIN_SAMPLES);
        if (severity >= 0) {
            flag(data, severity, String.format(
                    "shield cadence inhumanly regular over %d toggles: cv=%.3f entropy=%.2f",
                    intervals.length, cv, entropy));
        }
    }
}
