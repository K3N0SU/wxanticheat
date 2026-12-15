package io.github.k3n0su.wxanticheat.check.combat;

import io.github.k3n0su.wxanticheat.WXAnticheat;
import io.github.k3n0su.wxanticheat.check.Check;
import io.github.k3n0su.wxanticheat.check.CheckType;
import io.github.k3n0su.wxanticheat.check.Trigger;
import io.github.k3n0su.wxanticheat.player.PlayerData;

public final class AntiKnockbackCheck extends Check {

    private long armedUntil = -1;
    private int observedTicks;

    public AntiKnockbackCheck(WXAnticheat plugin) {
        super(plugin, CheckType.ANTI_KNOCKBACK, Trigger.MOVEMENT);
    }

    @Override
    public void onMovement(PlayerData data) {
        long now = System.currentTimeMillis();

        if (data.inVelocityGrace(now)) {
            if (armedUntil < 0) {
                armedUntil = now + 350;
                observedTicks = 0;
            }
        }

        if (armedUntil > 0 && now <= armedUntil) {
            observedTicks++;
            double horizontal = data.movement().horizontalDistance();
            if (observedTicks >= 2 && horizontal < 0.03) {
                flag(data, 0.5, String.format("post-KB horizontal=%.4f (expected motion)", horizontal));
            }
        } else if (armedUntil > 0 && now > armedUntil) {
            armedUntil = -1;
        }
    }
}
