package io.github.k3n0su.wxanticheat.player.tracker;

public record MovementSnapshot(
        double x, double y, double z,
        double deltaX, double deltaY, double deltaZ,
        double horizontalDistance,
        boolean onGround,
        boolean hasPosition,
        long time) {

    public double deltaXZ() {
        return horizontalDistance;
    }
}
