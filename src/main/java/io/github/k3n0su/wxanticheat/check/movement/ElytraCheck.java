package io.github.k3n0su.wxanticheat.check.movement;

import io.github.k3n0su.wxanticheat.WXAnticheat;
import io.github.k3n0su.wxanticheat.check.Check;
import io.github.k3n0su.wxanticheat.check.CheckType;
import io.github.k3n0su.wxanticheat.check.Trigger;
import io.github.k3n0su.wxanticheat.player.PlayerData;

public final class ElytraCheck extends Check {

    private static final double EXTREME_HSPEED = 1.8;
    private static final int TICKS = 8;
    private int streak;

    public ElytraCheck(WXAnticheat plugin) {
        super(plugin, CheckType.ELYTRA, Trigger.MOVEMENT);
    }

    @Override
    public void onMovement(PlayerData data) {
        if (data.movement().onGround()) {
            streak = 0;
            return;
        }
        double horizontal = data.movement().horizontalDistance();
        double dy = data.movement().deltaY();
        observe("horizontal", horizontal);

        if (horizontal > EXTREME_HSPEED && dy > -0.4) {
            streak++;
            if (streak >= TICKS) {
                flag(data, Math.min(1.0, (horizontal - EXTREME_HSPEED) / 1.0 + 0.3),
                        String.format("flat glide h=%.2f dy=%.3f over %d ticks", horizontal, dy, streak));
            }
        } else {
            streak = 0;
        }
    }
}
