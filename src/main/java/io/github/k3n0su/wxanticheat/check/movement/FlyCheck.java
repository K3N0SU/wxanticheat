package io.github.k3n0su.wxanticheat.check.movement;

import io.github.k3n0su.wxanticheat.WXAnticheat;
import io.github.k3n0su.wxanticheat.check.Check;
import io.github.k3n0su.wxanticheat.check.CheckType;
import io.github.k3n0su.wxanticheat.check.Trigger;
import io.github.k3n0su.wxanticheat.physics.Simulation;
import io.github.k3n0su.wxanticheat.player.PlayerData;
import io.github.k3n0su.wxanticheat.player.tracker.MovementSnapshot;

public final class FlyCheck extends Check {

    private static final double SURPLUS_TOLERANCE = 0.04;
    private static final int CONFIRM = 4;

    private int streak;

    public FlyCheck(WXAnticheat plugin) {
        super(plugin, CheckType.FLY, Trigger.MOVEMENT);
    }

    @Override
    public void onMovement(PlayerData data) {
        long now = System.currentTimeMillis();
        var ctx = data.blockContext();

        if (data.movement().onGround() || data.movement().wasOnGround()
                || data.movement().airTicks() < 2
                || data.verticalExempt() || data.inVelocityGrace(now)
                || ctx.inLiquid() || ctx.climbable() || ctx.inWeb()) {
            streak = 0;
            return;
        }

        MovementSnapshot cur = data.movement().current();
        MovementSnapshot prev = data.movement().previous();
        if (cur == null || prev == null) {
            streak = 0;
            return;
        }

        double expected = Simulation.expectedFallMotion(prev.deltaY());
        double surplus = cur.deltaY() - expected;
        observe("surplus", surplus);

        if (surplus > SURPLUS_TOLERANCE) {
            streak++;
            if (streak >= CONFIRM) {
                double severity = Math.min(1.0, 0.5 + (streak - CONFIRM) * 0.05);
                flag(data, severity, String.format(
                        "anti-gravity: dy=%.3f expected=%.3f surplus=%.3f x%d",
                        cur.deltaY(), expected, surplus, streak));
                data.requestSetback();
            }
        } else {
            streak = 0;
        }
    }
}
