package io.github.k3n0su.wxanticheat.physics;

import io.github.k3n0su.wxanticheat.player.PlayerData;
import io.github.k3n0su.wxanticheat.player.tracker.MovementSnapshot;

public final class PredictionEngine {

    public double horizontalResidual(PlayerData data, long now) {
        MovementSnapshot cur = data.movement().current();
        if (cur == null) return 0.0;

        PlayerState state = new PlayerState(
                cur.x(), cur.y(), cur.z(), cur.deltaX(), cur.deltaY(), cur.deltaZ(),
                data.movement().wasOnGround(), data.action().sprinting(), data.action().sneaking(),
                data.blockContext().inLiquid(), data.lastYaw());

        double allowed = Simulation.maxHorizontalSpeed(state) + UncertaintyHandler.horizontal(data, now);
        return cur.horizontalDistance() - allowed;
    }

    public double verticalResidual(PlayerData data, long now) {
        MovementSnapshot cur = data.movement().current();
        MovementSnapshot prev = data.movement().previous();
        if (cur == null || prev == null) return 0.0;
        if (data.movement().onGround() || data.movement().wasOnGround()) return 0.0;

        double tolerance = UncertaintyHandler.vertical(data, now);
        double expected = Simulation.expectedFallMotion(prev.deltaY());
        return Math.abs(cur.deltaY() - expected) - tolerance;
    }
}
