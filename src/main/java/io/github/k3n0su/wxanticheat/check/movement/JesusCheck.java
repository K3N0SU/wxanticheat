package io.github.k3n0su.wxanticheat.check.movement;

import io.github.k3n0su.wxanticheat.WXAnticheat;
import io.github.k3n0su.wxanticheat.check.Check;
import io.github.k3n0su.wxanticheat.check.CheckType;
import io.github.k3n0su.wxanticheat.check.Trigger;
import io.github.k3n0su.wxanticheat.physics.collision.BlockContext;
import io.github.k3n0su.wxanticheat.player.PlayerData;

public final class JesusCheck extends Check {

    private static final int TICKS = 6;
    private static final double FLAT = 0.05;
    private static final double MOVING = 0.10;

    private int streak;

    public JesusCheck(WXAnticheat plugin) {
        super(plugin, CheckType.JESUS, Trigger.MOVEMENT);
    }

    @Override
    public void onMovement(PlayerData data) {
        BlockContext ctx = data.blockContext();
        if (!ctx.onLiquidSurface() || ctx.inLiquid()) {
            streak = 0;
            return;
        }

        double dy = data.movement().deltaY();
        double horizontal = data.movement().horizontalDistance();
        if (Math.abs(dy) < FLAT && horizontal > MOVING) {
            streak++;
            if (streak >= TICKS) {
                flag(data, Math.min(1.0, 0.45 + (streak - TICKS) * 0.04),
                        String.format("walking on liquid %d ticks h=%.3f dy=%.4f", streak, horizontal, dy));
            }
        } else {
            streak = 0;
        }
    }
}
