package io.github.k3n0su.wxanticheat.check;

public record AttackContext(
        int targetEntityId,
        double reachDistance,
        double angleToTarget,
        double targetAngularRadius,
        boolean targetWasValid,
        long time) {

    public double offTargetAngle() {
        return Math.max(0.0, angleToTarget - targetAngularRadius);
    }
}
