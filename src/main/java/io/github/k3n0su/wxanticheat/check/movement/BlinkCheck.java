package io.github.k3n0su.wxanticheat.check.movement;

import io.github.k3n0su.wxanticheat.WXAnticheat;
import io.github.k3n0su.wxanticheat.check.Check;
import io.github.k3n0su.wxanticheat.check.CheckType;
import io.github.k3n0su.wxanticheat.check.Trigger;
import io.github.k3n0su.wxanticheat.player.PlayerData;
import io.github.k3n0su.wxanticheat.player.tracker.MovementSnapshot;

public final class BlinkCheck extends Check {

    private static final long GAP_MS = 700;
    private long lastPacketTime = -1;

    public BlinkCheck(WXAnticheat plugin) {
        super(plugin, CheckType.BLINK, Trigger.MOVEMENT);
    }

    @Override
    public void onMovement(PlayerData data) {
        MovementSnapshot cur = data.movement().current();
        if (cur == null) return;
        long now = cur.time();
        if (lastPacketTime < 0) {
            lastPacketTime = now;
            return;
        }
        long gap = now - lastPacketTime;
        lastPacketTime = now;
        observe("gapMs", gap);

        long allowed = GAP_MS + data.latency().maxRecentPing();
        if (gap > allowed) {
            double jump = cur.horizontalDistance();
            if (jump > 1.0) {
                double severity = Math.min(1.0, (gap - allowed) / 1500.0 + 0.3);
                flag(data, severity, String.format("packet gap=%dms then jump=%.2f", gap, jump));
            }
        }
    }
}
