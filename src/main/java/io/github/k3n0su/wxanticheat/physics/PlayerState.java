package io.github.k3n0su.wxanticheat.physics;

public record PlayerState(
        double x, double y, double z,
        double motionX, double motionY, double motionZ,
        boolean onGround,
        boolean sprinting,
        boolean sneaking,
        boolean inLiquid,
        float yaw) {
}
