package io.github.k3n0su.wxanticheat.player.tracker;

import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.concurrent.atomic.AtomicInteger;

public final class NetworkTracker {

    private static final int ID_BASE = 0x5758_0000;
    private static final long MIN_SEND_INTERVAL_MS = 100;

    private record Pending(int id, long sentAt) {
    }

    private final ConcurrentLinkedDeque<Pending> pending = new ConcurrentLinkedDeque<>();
    private final AtomicInteger idGen = new AtomicInteger(ID_BASE);
    private final LatencyTracker latency;

    private volatile long transactionPingMs;
    private volatile long lastSend;

    public NetworkTracker(LatencyTracker latency) {
        this.latency = latency;
    }

    public boolean isOurs(int id) {
        return id >= ID_BASE && id < ID_BASE + 0x10000;
    }

    public int nextSendId(long now) {
        if (now - lastSend < MIN_SEND_INTERVAL_MS) return Integer.MIN_VALUE;
        lastSend = now;
        int id = idGen.incrementAndGet();
        if (id >= ID_BASE + 0x10000) {
            idGen.set(ID_BASE);
            id = ID_BASE;
        }
        pending.add(new Pending(id, now));
        if (pending.size() > 64) pending.pollFirst();
        return id;
    }

    public boolean resolve(int id, long now) {
        if (!isOurs(id)) return false;
        for (Pending p : pending) {
            if (p.id() == id) {
                transactionPingMs = now - p.sentAt();
                pending.remove(p);
                return true;
            }
        }
        return false;
    }

    public long transactionPing() {
        return transactionPingMs;
    }

    public long compensationWindowMs() {
        long tx = transactionPingMs;
        return tx > 0 ? tx : latency.ping();
    }
}
