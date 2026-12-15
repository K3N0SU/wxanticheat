package io.github.k3n0su.wxanticheat.player.tracker;

import io.github.k3n0su.wxanticheat.util.MathUtil;
import io.github.k3n0su.wxanticheat.util.RingBuffer;

public final class MovementTracker {

    private static final int HISTORY = 120;

    private final RingBuffer<MovementSnapshot> history = new RingBuffer<>(HISTORY);

    private boolean hasLast;
    private double lastX, lastY, lastZ;
    private boolean onGround;
    private boolean lastOnGround;
    private int airTicks;
    private int groundTicks;
    private double lastHorizontalDistance;
    private double lastDeltaY;

    public void update(double x, double y, double z, boolean onGround, boolean hasPosition, long time) {
        double dx = hasLast ? x - lastX : 0.0;
        double dy = hasLast ? y - lastY : 0.0;
        double dz = hasLast ? z - lastZ : 0.0;
        double horizontal = MathUtil.hypot2d(dx, dz);

        MovementSnapshot snap = new MovementSnapshot(x, y, z, dx, dy, dz, horizontal, onGround, hasPosition, time);
        history.add(snap);

        this.lastOnGround = this.onGround;
        this.onGround = onGround;
        if (onGround) {
            groundTicks++;
            airTicks = 0;
        } else {
            airTicks++;
            groundTicks = 0;
        }

        if (hasPosition) {
            this.lastHorizontalDistance = horizontal;
            this.lastDeltaY = dy;
            this.lastX = x;
            this.lastY = y;
            this.lastZ = z;
            this.hasLast = true;
        }
    }

    public MovementSnapshot current() {
        return history.newest();
    }

    public MovementSnapshot previous() {
        return history.recent(1);
    }

    public RingBuffer<MovementSnapshot> history() {
        return history;
    }

    public boolean onGround() {
        return onGround;
    }

    public boolean wasOnGround() {
        return lastOnGround;
    }

    public int airTicks() {
        return airTicks;
    }

    public int groundTicks() {
        return groundTicks;
    }

    public double horizontalDistance() {
        return lastHorizontalDistance;
    }

    public double deltaY() {
        return lastDeltaY;
    }
}
