package io.github.k3n0su.wxanticheat.check.movement;

import io.github.k3n0su.wxanticheat.WXAnticheat;
import io.github.k3n0su.wxanticheat.check.Check;
import io.github.k3n0su.wxanticheat.check.CheckType;
import io.github.k3n0su.wxanticheat.check.Trigger;
import io.github.k3n0su.wxanticheat.physics.Simulation;
import io.github.k3n0su.wxanticheat.player.PlayerData;

public final class GlideCheck extends Check {

    private static final int TICKS = 6;
    private int streak;

    public GlideCheck(WXAnticheat plugin) {
        super(plugin, CheckType.GLIDE, Trigger.MOVEMENT);
    }

    @Override
    public void onMovement(PlayerData data) {
        var prev = data.movement().previous();
        var cur = data.movement().current();
        var ctx = data.blockContext();
        if (cur == null || prev == null || data.movement().onGround() || data.movement().airTicks() < 3
                || ctx.inLiquid() || ctx.climbable() || ctx.inWeb()) {
            streak = 0;
            return;
        }

        double dy = cur.deltaY();
        if (dy >= 0) {
            streak = 0;
            return;
        }

        double expected = Simulation.expectedFallMotion(prev.deltaY());
        double tolerance = io.github.k3n0su.wxanticheat.physics.UncertaintyHandler.vertical(data, cur.time());
        double deficit = dy - expected;
        observe("deficit", deficit);
        if (deficit > tolerance) {
            streak++;
            if (streak >= TICKS) {
                flag(data, Math.min(1.0, deficit / 0.3),
                        String.format("slow-fall: dy=%.3f expected=%.3f over %d ticks", dy, expected, streak));
            }
        } else {
            streak = 0;
        }
    }
}
