package io.github.k3n0su.wxanticheat.evidence;

import io.github.k3n0su.wxanticheat.confidence.Violation;

import java.util.List;
import java.util.UUID;

public final class EvidenceBundle {

    private final String id;
    private final UUID playerId;
    private final String playerName;
    private final String triggerCheck;
    private final double overallConfidence;
    private final String tier;
    private final long captureTime;
    private final List<StateSnapshot> frames;
    private final List<Violation> recentViolations;

    public EvidenceBundle(String id, UUID playerId, String playerName, String triggerCheck,
                          double overallConfidence, String tier, long captureTime,
                          List<StateSnapshot> frames, List<Violation> recentViolations) {
        this.id = id;
        this.playerId = playerId;
        this.playerName = playerName;
        this.triggerCheck = triggerCheck;
        this.overallConfidence = overallConfidence;
        this.tier = tier;
        this.captureTime = captureTime;
        this.frames = frames;
        this.recentViolations = recentViolations;
    }

    public String id() {
        return id;
    }

    public UUID playerId() {
        return playerId;
    }

    public String playerName() {
        return playerName;
    }

    public String triggerCheck() {
        return triggerCheck;
    }

    public double overallConfidence() {
        return overallConfidence;
    }

    public String tier() {
        return tier;
    }

    public long captureTime() {
        return captureTime;
    }

    public List<StateSnapshot> frames() {
        return frames;
    }

    public List<Violation> recentViolations() {
        return recentViolations;
    }

    public String toJson() {
        StringBuilder sb = new StringBuilder(2048);
        sb.append('{');
        kv(sb, "id", id).append(',');
        kv(sb, "player", playerName).append(',');
        kv(sb, "uuid", playerId.toString()).append(',');
        kv(sb, "triggerCheck", triggerCheck).append(',');
        kv(sb, "tier", tier).append(',');
        sb.append("\"overallConfidence\":").append(round(overallConfidence)).append(',');
        sb.append("\"captureTime\":").append(captureTime).append(',');

        sb.append("\"violations\":[");
        for (int i = 0; i < recentViolations.size(); i++) {
            Violation v = recentViolations.get(i);
            if (i > 0) sb.append(',');
            sb.append('{');
            kv(sb, "check", v.check().displayName()).append(',');
            sb.append("\"severity\":").append(round(v.severity())).append(',');
            sb.append("\"contribution\":").append(round(v.contribution())).append(',');
            kv(sb, "detail", v.detail()).append(',');
            sb.append("\"time\":").append(v.time());
            sb.append('}');
        }
        sb.append("],");

        sb.append("\"frames\":[");
        for (int i = 0; i < frames.size(); i++) {
            StateSnapshot f = frames.get(i);
            if (i > 0) sb.append(',');
            sb.append('{');
            sb.append("\"t\":").append(f.time()).append(',');
            sb.append("\"x\":").append(round(f.x())).append(',');
            sb.append("\"y\":").append(round(f.y())).append(',');
            sb.append("\"z\":").append(round(f.z())).append(',');
            sb.append("\"yaw\":").append(round(f.yaw())).append(',');
            sb.append("\"pitch\":").append(round(f.pitch())).append(',');
            sb.append("\"hSpeed\":").append(round(f.horizontalSpeed())).append(',');
            sb.append("\"dY\":").append(round(f.deltaY())).append(',');
            sb.append("\"ground\":").append(f.onGround()).append(',');
            sb.append("\"sprint\":").append(f.sprinting()).append(',');
            sb.append("\"ping\":").append(f.ping());
            if (f.flaggedCheck() != null) {
                sb.append(',');
                kv(sb, "flag", f.flaggedCheck()).append(',');
                sb.append("\"sev\":").append(round(f.severity()));
            }
            sb.append('}');
        }
        sb.append("]}");
        return sb.toString();
    }

    private static StringBuilder kv(StringBuilder sb, String k, String v) {
        sb.append('"').append(k).append("\":\"").append(escape(v)).append('"');
        return sb;
    }

    private static String escape(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", " ");
    }

    private static double round(double v) {
        return Math.round(v * 10000.0) / 10000.0;
    }
}
