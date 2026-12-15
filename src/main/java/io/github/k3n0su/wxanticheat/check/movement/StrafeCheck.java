package io.github.k3n0su.wxanticheat.check.movement;

import io.github.k3n0su.wxanticheat.WXAnticheat;
import io.github.k3n0su.wxanticheat.check.Check;
import io.github.k3n0su.wxanticheat.check.CheckType;
import io.github.k3n0su.wxanticheat.check.Trigger;
import io.github.k3n0su.wxanticheat.player.PlayerData;
import io.github.k3n0su.wxanticheat.player.tracker.MovementSnapshot;

public final class StrafeCheck extends Check {

    private static final double DIR_CHANGE_DEG = 35.0;

    public StrafeCheck(WXAnticheat plugin) {
        super(plugin, CheckType.STRAFE, Trigger.MOVEMENT);
    }

    @Override
    public void onMovement(PlayerData data) {
        if (data.movement().onGround() || data.movement().airTicks() < 2) return;

        MovementSnapshot cur = data.movement().current();
        MovementSnapshot prev = data.movement().previous();
        if (cur == null || prev == null) return;

        double prevSpeed = Math.hypot(prev.deltaX(), prev.deltaZ());
        double curSpeed = Math.hypot(cur.deltaX(), cur.deltaZ());
        if (prevSpeed < 0.08 || curSpeed < 0.08) return;

        double dot = (prev.deltaX() * cur.deltaX() + prev.deltaZ() * cur.deltaZ()) / (prevSpeed * curSpeed);
        dot = Math.max(-1.0, Math.min(1.0, dot));
        double dirChange = Math.toDegrees(Math.acos(dot));
        observe("dirChange", dirChange);
        observe("speedRatio", curSpeed / prevSpeed);

        if (dirChange > DIR_CHANGE_DEG && curSpeed >= prevSpeed * 0.98) {
            double severity = Math.min(1.0, (dirChange - DIR_CHANGE_DEG) / 90.0 + 0.3);
            flag(data, severity, String.format("air dir-change %.0f° with speed gain (%.3f→%.3f)",
                    dirChange, prevSpeed, curSpeed));
        }
    }
}
