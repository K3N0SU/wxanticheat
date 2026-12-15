package io.github.k3n0su.wxanticheat.check.movement;

import io.github.k3n0su.wxanticheat.WXAnticheat;
import io.github.k3n0su.wxanticheat.check.Check;
import io.github.k3n0su.wxanticheat.check.CheckType;
import io.github.k3n0su.wxanticheat.check.Trigger;
import io.github.k3n0su.wxanticheat.player.PlayerData;

public final class NoSlowCheck extends Check {

    private static final double SLOWED_MAX = 0.13;
    private int streak;

    public NoSlowCheck(WXAnticheat plugin) {
        super(plugin, CheckType.NOSLOW, Trigger.MOVEMENT);
    }

    @Override
    public void onMovement(PlayerData data) {
        if (!data.usingItemActual() || !data.movement().onGround()) {
            streak = 0;
            return;
        }
        double horizontal = data.movement().horizontalDistance();
        observe("horizontal", horizontal);
        double limit = SLOWED_MAX + Math.min(0.06, data.latency().ping() / 1000.0 * 0.2);

        if (horizontal > limit) {
            streak++;
            if (streak >= 3) {
                flag(data, Math.min(1.0, (horizontal - limit) / 0.1),
                        String.format("moving %.3f b/t while using item (limit %.3f)", horizontal, limit));
            }
        } else {
            streak = 0;
        }
    }
}
