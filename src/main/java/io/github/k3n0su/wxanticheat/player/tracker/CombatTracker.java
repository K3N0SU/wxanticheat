package io.github.k3n0su.wxanticheat.player.tracker;

import io.github.k3n0su.wxanticheat.util.DoubleRing;
import io.github.k3n0su.wxanticheat.util.RingBuffer;
import io.github.k3n0su.wxanticheat.util.TimedRing;

public final class CombatTracker {

    private static final int HISTORY = 128;

    private final TimedRing attackIntervals = new TimedRing(HISTORY);
    private final RingBuffer<Integer> recentTargets = new RingBuffer<>(32);
    private final DoubleRing swingIntervals = new DoubleRing(HISTORY);

    private long lastAttackTime = -1;
    private long lastSwingTime = -1;
    private int lastTargetId = -1;
    private int targetSwitches;
    private int totalAttacks;
    private int totalSwings;
    private long lastAttackTargetTime = -1;

    public void recordAttack(int entityId, long time) {
        if (lastAttackTime >= 0) {
            attackIntervals.add(time - lastAttackTime, time);
        }
        if (lastTargetId != -1 && entityId != lastTargetId) {
            targetSwitches++;
        }
        recentTargets.add(entityId);
        lastTargetId = entityId;
        lastAttackTime = time;
        lastAttackTargetTime = time;
        totalAttacks++;
    }

    public void recordSwing(long time) {
        if (lastSwingTime >= 0) {
            swingIntervals.add(time - lastSwingTime);
        }
        lastSwingTime = time;
        totalSwings++;
    }

    public double[] recentAttackIntervals(long now, long windowMs) {
        return attackIntervals.within(now, windowMs);
    }

    public DoubleRing swingIntervals() {
        return swingIntervals;
    }

    public RingBuffer<Integer> recentTargets() {
        return recentTargets;
    }

    public long lastAttackTime() {
        return lastAttackTime;
    }

    public long lastSwingTime() {
        return lastSwingTime;
    }

    public int lastTargetId() {
        return lastTargetId;
    }

    public int targetSwitches() {
        return targetSwitches;
    }

    public int totalAttacks() {
        return totalAttacks;
    }

    public int totalSwings() {
        return totalSwings;
    }
}
