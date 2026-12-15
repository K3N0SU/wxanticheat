package io.github.k3n0su.wxanticheat.physics;

import io.github.k3n0su.wxanticheat.player.PlayerData;

public final class UncertaintyHandler {

    public static double horizontal(PlayerData data, long now) {
        double base = 0.08;
        int ping = data.latency().ping();
        base += Math.min(0.20, ping / 1000.0 * 0.6);
        if (data.inVelocityGrace(now)) base += 0.50;
        return base;
    }

    public static double vertical(PlayerData data, long now) {
        double base = 0.06;
        if (data.inVelocityGrace(now)) base += 0.40;
        int ping = data.latency().ping();
        base += Math.min(0.15, ping / 1000.0 * 0.4);
        return base;
    }
}
