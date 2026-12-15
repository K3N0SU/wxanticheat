package io.github.k3n0su.wxanticheat.check.movement;

import io.github.k3n0su.wxanticheat.WXAnticheat;
import io.github.k3n0su.wxanticheat.check.Check;
import io.github.k3n0su.wxanticheat.check.CheckType;
import io.github.k3n0su.wxanticheat.check.Trigger;
import io.github.k3n0su.wxanticheat.player.PlayerData;

public final class AirWalkCheck extends Check {

    private static final int TICKS = 8;
    private static final double FLAT = 0.03;
    private static final double MOVING = 0.12;

    private int streak;

    public AirWalkCheck(WXAnticheat plugin) {
        super(plugin, CheckType.AIRWALK, Trigger.MOVEMENT);
    }

    @Override
    public void onMovement(PlayerData data) {
        var ctx = data.blockContext();
        if (data.movement().onGround() || data.movement().airTicks() < 4
                || ctx.inLiquid() || ctx.climbable() || ctx.inWeb()) {
            streak = 0;
            return;
        }
        double dy = data.movement().deltaY();
        double horizontal = data.movement().horizontalDistance();
        observe("dy", dy);
        observe("horizontal", horizontal);

        if (Math.abs(dy) < FLAT && horizontal > MOVING) {
            streak++;
            if (streak >= TICKS) {
                flag(data, Math.min(1.0, 0.45 + (streak - TICKS) * 0.03),
                        String.format("airborne traverse %d ticks h=%.3f dy=%.4f", streak, horizontal, dy));
                data.requestSetback();
            }
        } else {
            streak = 0;
        }
    }
}
