package io.github.k3n0su.wxanticheat.check.combat;

import io.github.k3n0su.wxanticheat.WXAnticheat;
import io.github.k3n0su.wxanticheat.check.AttackContext;
import io.github.k3n0su.wxanticheat.check.Check;
import io.github.k3n0su.wxanticheat.check.CheckType;
import io.github.k3n0su.wxanticheat.check.Trigger;
import io.github.k3n0su.wxanticheat.player.PlayerData;

public final class SilentAimCheck extends Check {

    private static final double OFF_TARGET_ALLOW = 8.0;

    public SilentAimCheck(WXAnticheat plugin) {
        super(plugin, CheckType.SILENT_AIM, Trigger.ATTACK);
    }

    @Override
    public void onAttack(PlayerData data, AttackContext attack) {
        if (!attack.targetWasValid()) return;

        double off = attack.offTargetAngle();
        observe("offTarget", off);
        if (off > OFF_TARGET_ALLOW) {
            double severity = Math.min(1.0, (off - OFF_TARGET_ALLOW) / 40.0);
            flag(data, severity, String.format(
                    "hit %.1f° outside hitbox (centre %.1f°, box ±%.1f°, dist %.2f)",
                    off, attack.angleToTarget(), attack.targetAngularRadius(), attack.reachDistance()));
        }
    }
}
