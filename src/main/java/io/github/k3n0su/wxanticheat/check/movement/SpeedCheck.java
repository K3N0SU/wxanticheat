package io.github.k3n0su.wxanticheat.check.movement;

import io.github.k3n0su.wxanticheat.WXAnticheat;
import io.github.k3n0su.wxanticheat.check.Check;
import io.github.k3n0su.wxanticheat.check.CheckType;
import io.github.k3n0su.wxanticheat.check.Trigger;
import io.github.k3n0su.wxanticheat.player.PlayerData;

public final class SpeedCheck extends Check {

    private int streak;

    public SpeedCheck(WXAnticheat plugin) {
        super(plugin, CheckType.SPEED, Trigger.MOVEMENT);
    }

    @Override
    public void onMovement(PlayerData data) {
        var ctx = data.blockContext();
        if (ctx.slipperyBelow() || ctx.inLiquid() || ctx.climbable() || ctx.inWeb()) {
            streak = 0;
            return;
        }

        long now = System.currentTimeMillis();
        double residual = plugin.predictionEngine().horizontalResidual(data, now);
        observe("residual", residual);

        if (residual > 0.001) {
            streak++;
            if (streak >= 2) {
                double severity = Math.min(1.0, residual / 0.5);
                flag(data, severity, String.format("h-speed residual=%.3f b/t (streak=%d)", residual, streak));
            }
        } else {
            streak = 0;
        }
    }
}
