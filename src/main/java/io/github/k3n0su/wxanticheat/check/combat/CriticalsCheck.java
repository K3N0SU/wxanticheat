package io.github.k3n0su.wxanticheat.check.combat;

import io.github.k3n0su.wxanticheat.WXAnticheat;
import io.github.k3n0su.wxanticheat.behavioral.stats.Statistics;
import io.github.k3n0su.wxanticheat.check.AttackContext;
import io.github.k3n0su.wxanticheat.check.Check;
import io.github.k3n0su.wxanticheat.check.CheckType;
import io.github.k3n0su.wxanticheat.check.Trigger;
import io.github.k3n0su.wxanticheat.player.PlayerData;
import io.github.k3n0su.wxanticheat.util.DoubleRing;

public final class CriticalsCheck extends Check {

    private static final int WINDOW = 12;
    private final DoubleRing critFallSpeeds = new DoubleRing(WINDOW);

    public CriticalsCheck(WXAnticheat plugin) {
        super(plugin, CheckType.CRITICALS, Trigger.ATTACK);
    }

    @Override
    public void onAttack(PlayerData data, AttackContext attack) {
        boolean airborne = data.movement().airTicks() > 0 && data.movement().airTicks() <= 3;
        double dy = data.movement().deltaY();

        if (!airborne || dy >= 0) {
            critFallSpeeds.clear();
            return;
        }

        critFallSpeeds.add(dy);
        if (critFallSpeeds.size() < WINDOW) return;

        double[] speeds = critFallSpeeds.toArrayOldestFirst();
        double sd = Statistics.stdDev(speeds);
        observe("critFallSd", sd);
        if (sd < 0.01) {
            flag(data, 0.5, String.format("uniform crit hops over %d attacks (sd=%.5f)", WINDOW, sd));
        }
    }
}
