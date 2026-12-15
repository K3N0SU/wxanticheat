package io.github.k3n0su.wxanticheat.check.combat;

import io.github.k3n0su.wxanticheat.WXAnticheat;
import io.github.k3n0su.wxanticheat.check.AttackContext;
import io.github.k3n0su.wxanticheat.check.Check;
import io.github.k3n0su.wxanticheat.check.CheckType;
import io.github.k3n0su.wxanticheat.check.Trigger;
import io.github.k3n0su.wxanticheat.player.PlayerData;

public final class KillAuraCheck extends Check {

    private static final double TIGHT_ANGLE = 4.0;
    private static final long FAST_SWITCH_MS = 120;

    private long lastSwitchTime = -1;
    private int lastTargetId = Integer.MIN_VALUE;

    public KillAuraCheck(WXAnticheat plugin) {
        super(plugin, CheckType.KILLAURA, Trigger.ATTACK);
    }

    @Override
    public void onAttack(PlayerData data, AttackContext attack) {
        if (!attack.targetWasValid()) return;
        long now = attack.time();

        boolean switched = lastTargetId != Integer.MIN_VALUE && attack.targetEntityId() != lastTargetId;
        if (switched && lastSwitchTime > 0) {
            long gap = now - lastSwitchTime;
            observe("switchGap", gap);
            observe("switchAngle", attack.angleToTarget());
            if (gap < FAST_SWITCH_MS && attack.angleToTarget() < TIGHT_ANGLE) {
                double severity = 0.4
                        + 0.3 * (1.0 - gap / (double) FAST_SWITCH_MS)
                        + 0.3 * (1.0 - attack.angleToTarget() / TIGHT_ANGLE);
                flag(data, Math.min(1.0, severity), String.format(
                        "multi-target precise hit: switch=%dms angle=%.2f°", gap, attack.angleToTarget()));
            }
        }

        if (switched) lastSwitchTime = now;
        lastTargetId = attack.targetEntityId();
    }
}
