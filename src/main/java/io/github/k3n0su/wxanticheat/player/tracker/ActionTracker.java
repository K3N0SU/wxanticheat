package io.github.k3n0su.wxanticheat.player.tracker;

import io.github.k3n0su.wxanticheat.packet.ActionType;
import io.github.k3n0su.wxanticheat.util.TimedRing;

public final class ActionTracker {

    private static final int HISTORY = 128;

    private boolean sprinting;
    private boolean sneaking;
    private boolean usingItem;

    private long lastSprintToggle = -1;
    private long lastUseToggle = -1;

    private final TimedRing sprintToggleIntervals = new TimedRing(HISTORY);
    private final TimedRing useToggleIntervals = new TimedRing(HISTORY);

    private int sprintToggles;

    public void record(ActionType type, long time) {
        switch (type) {
            case START_SPRINTING -> { onSprintToggle(time); sprinting = true; }
            case STOP_SPRINTING -> { onSprintToggle(time); sprinting = false; }
            case START_SNEAKING -> sneaking = true;
            case STOP_SNEAKING -> sneaking = false;
            case START_USE_ITEM -> { onUseToggle(time); usingItem = true; }
            case RELEASE_USE_ITEM -> { onUseToggle(time); usingItem = false; }
            case START_FLYING_ELYTRA -> {  }
        }
    }

    private void onSprintToggle(long time) {
        if (lastSprintToggle >= 0) sprintToggleIntervals.add(time - lastSprintToggle, time);
        lastSprintToggle = time;
        sprintToggles++;
    }

    private void onUseToggle(long time) {
        if (lastUseToggle >= 0) useToggleIntervals.add(time - lastUseToggle, time);
        lastUseToggle = time;
    }

    public boolean sprinting() {
        return sprinting;
    }

    public boolean sneaking() {
        return sneaking;
    }

    public boolean usingItem() {
        return usingItem;
    }

    public double[] recentSprintIntervals(long now, long windowMs) {
        return sprintToggleIntervals.within(now, windowMs);
    }

    public double[] recentUseIntervals(long now, long windowMs) {
        return useToggleIntervals.within(now, windowMs);
    }

    public int sprintToggles() {
        return sprintToggles;
    }
}
