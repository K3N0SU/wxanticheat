package io.github.k3n0su.wxanticheat.player.tracker;

public final class LatencyTracker {

    private volatile int pingMs;
    private volatile int maxRecentPingMs;
    private long lastPingUpdate;

    public void setPing(int pingMs, long now) {
        this.pingMs = Math.max(0, pingMs);
        if (pingMs > maxRecentPingMs) maxRecentPingMs = pingMs;
        if (now - lastPingUpdate > 5_000) {
            maxRecentPingMs = Math.max(pingMs, (int) (maxRecentPingMs * 0.5));
            lastPingUpdate = now;
        }
    }

    public int ping() {
        return pingMs;
    }

    public int maxRecentPing() {
        return maxRecentPingMs;
    }

    public boolean isLaggy() {
        return pingMs > 250;
    }
}
