package io.github.k3n0su.wxanticheat.check.movement;

import io.github.k3n0su.wxanticheat.WXAnticheat;
import io.github.k3n0su.wxanticheat.check.Check;
import io.github.k3n0su.wxanticheat.check.CheckType;
import io.github.k3n0su.wxanticheat.check.Trigger;
import io.github.k3n0su.wxanticheat.player.PlayerData;
import io.github.k3n0su.wxanticheat.player.tracker.MovementSnapshot;

public final class TimerCheck extends Check {

    private static final double EXPECTED_INTERVAL_MS = 50.0;
    private double balance;
    private long lastTime = -1;

    public TimerCheck(WXAnticheat plugin) {
        super(plugin, CheckType.TIMER, Trigger.MOVEMENT);
    }

    @Override
    public void onMovement(PlayerData data) {
        MovementSnapshot cur = data.movement().current();
        if (cur == null) return;
        long now = cur.time();
        if (lastTime < 0) {
            lastTime = now;
            return;
        }
        long elapsed = now - lastTime;
        lastTime = now;
        if (elapsed < 0 || elapsed > 1000) {
            balance = 0;
            return;
        }

        balance += elapsed - EXPECTED_INTERVAL_MS * (data.latency().isLaggy() ? 1.15 : 1.0);
        observe("balance", balance);
        if (balance < -300) {
            double severity = Math.min(1.0, (-balance - 300) / 700.0);
            flag(data, severity, String.format("packet clock surplus balance=%.0fms", balance));
            balance = -150;
        }
        if (balance > 500) balance = 500;
    }
}
