package io.github.k3n0su.wxanticheat.player.tracker;

import io.github.k3n0su.wxanticheat.util.DoubleRing;
import io.github.k3n0su.wxanticheat.util.MathUtil;

public final class RotationTracker {

    private static final int HISTORY = 256;

    private final DoubleRing yawDeltas = new DoubleRing(HISTORY);
    private final DoubleRing pitchDeltas = new DoubleRing(HISTORY);
    private final DoubleRing yawAccel = new DoubleRing(HISTORY);
    private final DoubleRing pitchAccel = new DoubleRing(HISTORY);

    private boolean hasLast;
    private float lastYaw, lastPitch;
    private float lastYawDelta, lastPitchDelta;
    private long lastTime;

    public void update(float yaw, float pitch, long time) {
        if (hasLast) {
            float yd = MathUtil.wrapDegrees(yaw - lastYaw);
            float pd = pitch - lastPitch;
            yawDeltas.add(Math.abs(yd));
            pitchDeltas.add(Math.abs(pd));
            yawAccel.add(Math.abs(yd - lastYawDelta));
            pitchAccel.add(Math.abs(pd - lastPitchDelta));
            this.lastYawDelta = yd;
            this.lastPitchDelta = pd;
        }
        this.lastYaw = yaw;
        this.lastPitch = pitch;
        this.lastTime = time;
        this.hasLast = true;
    }

    public float yaw() {
        return lastYaw;
    }

    public float pitch() {
        return lastPitch;
    }

    public float lastYawDelta() {
        return lastYawDelta;
    }

    public float lastPitchDelta() {
        return lastPitchDelta;
    }

    public DoubleRing yawDeltas() {
        return yawDeltas;
    }

    public DoubleRing pitchDeltas() {
        return pitchDeltas;
    }

    public DoubleRing yawAccel() {
        return yawAccel;
    }

    public DoubleRing pitchAccel() {
        return pitchAccel;
    }

    public long yawGcd() {
        double[] arr = yawDeltas.toArrayOldestFirst();
        float[] f = new float[arr.length];
        for (int i = 0; i < arr.length; i++) f[i] = (float) arr[i];
        return MathUtil.rotationGcd(f, f.length);
    }

    public boolean hasData() {
        return hasLast;
    }
}
