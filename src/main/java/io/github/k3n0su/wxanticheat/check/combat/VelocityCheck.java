package io.github.k3n0su.wxanticheat.check.combat;

import io.github.k3n0su.wxanticheat.WXAnticheat;
import io.github.k3n0su.wxanticheat.check.Check;
import io.github.k3n0su.wxanticheat.check.CheckType;
import io.github.k3n0su.wxanticheat.check.Trigger;
import io.github.k3n0su.wxanticheat.player.PlayerData;

public final class VelocityCheck extends Check {

    private long armedUntil = -1;
    private boolean sawVerticalResponse;

    public VelocityCheck(WXAnticheat plugin) {
        super(plugin, CheckType.VELOCITY, Trigger.MOVEMENT);
    }

    @Override
    public void onMovement(PlayerData data) {
        long now = System.currentTimeMillis();

        if (data.inVelocityGrace(now) && armedUntil < 0) {
            armedUntil = now + 400;
            sawVerticalResponse = false;
        }

        if (armedUntil > 0 && now <= armedUntil) {
            if (data.movement().deltaY() > 0.05) {
                sawVerticalResponse = true;
            }
        } else if (armedUntil > 0 && now > armedUntil) {
            if (!sawVerticalResponse && data.movement().airTicks() > 0) {
                flag(data, 0.4, "no vertical response to applied knockback");
            }
            armedUntil = -1;
        }
    }
}
