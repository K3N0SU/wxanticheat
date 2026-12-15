package io.github.k3n0su.wxanticheat.evidence;

public record StateSnapshot(
        long time,
        double x, double y, double z,
        float yaw, float pitch,
        double horizontalSpeed,
        double deltaY,
        boolean onGround,
        boolean sprinting,
        int ping,
        String flaggedCheck,
        double severity) {

    public static StateSnapshot of(long time, double x, double y, double z, float yaw, float pitch,
                                   double horizontalSpeed, double deltaY, boolean onGround,
                                   boolean sprinting, int ping) {
        return new StateSnapshot(time, x, y, z, yaw, pitch, horizontalSpeed, deltaY, onGround,
                sprinting, ping, null, 0.0);
    }

    public StateSnapshot withFlag(String check, double severity) {
        return new StateSnapshot(time, x, y, z, yaw, pitch, horizontalSpeed, deltaY, onGround,
                sprinting, ping, check, severity);
    }
}
