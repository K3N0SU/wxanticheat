package io.github.k3n0su.wxanticheat.check.combat;

import io.github.k3n0su.wxanticheat.WXAnticheat;
import io.github.k3n0su.wxanticheat.behavioral.stats.Statistics;
import io.github.k3n0su.wxanticheat.check.AttackContext;
import io.github.k3n0su.wxanticheat.check.Check;
import io.github.k3n0su.wxanticheat.check.CheckType;
import io.github.k3n0su.wxanticheat.check.Trigger;
import io.github.k3n0su.wxanticheat.player.PlayerData;
import io.github.k3n0su.wxanticheat.util.DoubleRing;

public final class TriggerBotCheck extends Check {

    private static final int WINDOW = 16;
    private static final double TIGHT = 3.0;
    private static final double LOW_VARIANCE = 0.7;

    private final DoubleRing hitAngles = new DoubleRing(WINDOW);

    public TriggerBotCheck(WXAnticheat plugin) {
        super(plugin, CheckType.TRIGGERBOT, Trigger.ATTACK);
    }

    @Override
    public void onAttack(PlayerData data, AttackContext attack) {
        if (!attack.targetWasValid()) return;
        observe("hitAngle", attack.angleToTarget());
        observe("offTarget", attack.offTargetAngle());
        hitAngles.add(attack.angleToTarget());
        if (hitAngles.size() < WINDOW) return;

        double[] angles = hitAngles.toArrayOldestFirst();
        double mean = Statistics.mean(angles);
        double sd = Statistics.stdDev(angles);
        observe("windowMean", mean);
        observe("windowSd", sd);

        plugin.logManager().debug(String.format("[TriggerBot] %s n=%d mean=%.2f sd=%.2f",
                data.name(), WINDOW, mean, sd));

        if (mean < TIGHT && sd < LOW_VARIANCE) {
            double severity = 0.5 + 0.25 * (1.0 - mean / TIGHT) + 0.25 * (1.0 - sd / LOW_VARIANCE);
            flag(data, Math.min(1.0, severity), String.format(
                    "pinned crosshair over %d hits: mean=%.2f° sd=%.2f°", WINDOW, mean, sd));
        }
    }
}
