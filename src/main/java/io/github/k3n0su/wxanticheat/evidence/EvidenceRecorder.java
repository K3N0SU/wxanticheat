package io.github.k3n0su.wxanticheat.evidence;

import io.github.k3n0su.wxanticheat.confidence.Violation;
import io.github.k3n0su.wxanticheat.util.RingBuffer;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class EvidenceRecorder {

    private static final int WINDOW = 200;

    private final RingBuffer<StateSnapshot> frames = new RingBuffer<>(WINDOW);
    private final UUID playerId;
    private final String playerName;

    public EvidenceRecorder(UUID playerId, String playerName) {
        this.playerId = playerId;
        this.playerName = playerName;
    }

    public void record(StateSnapshot frame) {
        frames.add(frame);
    }

    public void tagLastFrame(String check, double severity) {
        StateSnapshot last = frames.newest();
        if (last != null) {
            frames.add(last.withFlag(check, severity));
        }
    }

    public EvidenceBundle capture(String id, String triggerCheck, double overallConfidence,
                                  String tier, long now, List<Violation> recentViolations) {
        List<StateSnapshot> snapshot = frames.toListOldestFirst();
        return new EvidenceBundle(id, playerId, playerName, triggerCheck, overallConfidence, tier,
                now, snapshot, new ArrayList<>(recentViolations));
    }

    public int frameCount() {
        return frames.size();
    }
}
