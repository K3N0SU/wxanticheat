package io.github.k3n0su.wxanticheat.check.combat;

import io.github.k3n0su.wxanticheat.WXAnticheat;
import io.github.k3n0su.wxanticheat.behavioral.HumanLimits;
import io.github.k3n0su.wxanticheat.behavioral.stats.Statistics;
import io.github.k3n0su.wxanticheat.check.Check;
import io.github.k3n0su.wxanticheat.check.CheckType;
import io.github.k3n0su.wxanticheat.check.Trigger;
import io.github.k3n0su.wxanticheat.packet.ActionType;
import io.github.k3n0su.wxanticheat.player.PlayerData;

public final class WTapMacroCheck extends Check {

    private static final long COMBAT_WINDOW_MS = 400;
    private static final int MIN_SAMPLES = 12;

    private final io.github.k3n0su.wxanticheat.util.DoubleRing postAttackToggleDelays =
            new io.github.k3n0su.wxanticheat.util.DoubleRing(32);

    public WTapMacroCheck(WXAnticheat plugin) {
        super(plugin, CheckType.WTAP_MACRO, Trigger.ACTION);
    }

    @Override
    public void onAction(PlayerData data, ActionType action) {
        if (action != ActionType.STOP_SPRINTING && action != ActionType.START_SPRINTING) return;

        long lastAttack = data.combat().lastAttackTime();
        if (lastAttack < 0) return;
        long sinceAttack = System.currentTimeMillis() - lastAttack;
        if (sinceAttack > COMBAT_WINDOW_MS) return;

        postAttackToggleDelays.add(sinceAttack);
        if (postAttackToggleDelays.size() < MIN_SAMPLES) return;

        double[] delays = postAttackToggleDelays.toArrayOldestFirst();
        double sd = Statistics.stdDev(delays);
        observe("postAttackSd", sd);
        if (sd < HumanLimits.MIN_TIMING_JITTER_MS) {
            double tight = Math.max(0.0, (HumanLimits.MIN_TIMING_JITTER_MS - sd) / HumanLimits.MIN_TIMING_JITTER_MS);
            double sustain = Math.min(1.0, (double) delays.length / HumanLimits.MACRO_PROOF_SAMPLES);
            double severity = Math.min(1.0, 0.30 + 0.40 * tight + 0.40 * sustain);
            flag(data, severity, String.format("sprint toggle locked to combat: sd=%.1fms n=%d",
                    sd, delays.length));
        }
    }
}
