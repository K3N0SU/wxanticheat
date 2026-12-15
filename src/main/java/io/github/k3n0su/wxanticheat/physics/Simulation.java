package io.github.k3n0su.wxanticheat.physics;

public final class Simulation {

    public static final double WALK_SPEED = 0.10;
    public static final double SPRINT_MULTIPLIER = 1.30;
    public static final double GROUND_FRICTION = 0.546;
    public static final double AIR_FRICTION = 0.91;
    public static final double GRAVITY = 0.08;
    public static final double JUMP_MOTION = 0.42;
    public static final double TERMINAL_FALL = 3.92;

    private Simulation() {
    }

    public static double maxHorizontalSpeed(PlayerState s) {
        double base = WALK_SPEED;
        if (s.sprinting()) base *= SPRINT_MULTIPLIER;
        double friction = s.onGround() ? GROUND_FRICTION : AIR_FRICTION;
        double steady = base / (1.0 - friction);
        return s.onGround() ? steady : steady * 1.35;
    }

    public static double expectedFallMotion(double currentMotionY) {
        return (currentMotionY - GRAVITY) * AIR_FRICTION;
    }

    public static boolean consistentWithGravity(double prevMotionY, double observedMotionY, double tolerance) {
        double expected = expectedFallMotion(prevMotionY);
        return Math.abs(observedMotionY - expected) <= tolerance;
    }
}
