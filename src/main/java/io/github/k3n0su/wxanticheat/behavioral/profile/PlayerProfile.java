package io.github.k3n0su.wxanticheat.behavioral.profile;

import io.github.k3n0su.wxanticheat.util.DoubleRing;

public final class PlayerProfile {

    private static final int CAP = 128;

    private final DoubleRing reactionTimes = new DoubleRing(CAP);
    private final DoubleRing hitAngles = new DoubleRing(CAP);

    private int lastTargetId = Integer.MIN_VALUE;
    private long lastAttackTime = -1;

    public void addReaction(double ms) {
        if (ms > 0 && ms < 2000) reactionTimes.add(ms);
    }

    public void onAttackForReaction(int targetId, long time) {
        if (lastTargetId != Integer.MIN_VALUE && targetId != lastTargetId && lastAttackTime > 0) {
            addReaction(time - lastAttackTime);
        }
        lastTargetId = targetId;
        lastAttackTime = time;
    }

    public void addHitAngle(double deg) {
        hitAngles.add(deg);
    }

    public DoubleRing reactionTimes() {
        return reactionTimes;
    }

    public DoubleRing hitAngles() {
        return hitAngles;
    }
}
