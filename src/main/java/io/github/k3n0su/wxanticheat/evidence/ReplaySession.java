package io.github.k3n0su.wxanticheat.evidence;

import java.util.ArrayList;
import java.util.List;

public final class ReplaySession {

    private ReplaySession() {
    }

    public static List<String> renderTimeline(EvidenceBundle bundle, int maxLines) {
        List<String> lines = new ArrayList<>();
        List<StateSnapshot> frames = bundle.frames();
        if (frames.isEmpty()) {
            lines.add("(no frames recorded)");
            return lines;
        }
        long start = frames.get(0).time();
        int step = Math.max(1, frames.size() / maxLines);
        StateSnapshot prev = null;
        for (int i = 0; i < frames.size(); i += step) {
            StateSnapshot f = frames.get(i);
            long rel = f.time() - start;
            double yawDelta = prev == null ? 0 : Math.abs(f.yaw() - prev.yaw());
            String flag = f.flaggedCheck() != null ? " <<FLAG " + f.flaggedCheck() + ">>" : "";
            lines.add(String.format(
                    "+%4dms  pos(%.2f,%.2f,%.2f) yawΔ%.2f hSpd%.3f dY%.3f %s ping%d%s",
                    rel, f.x(), f.y(), f.z(), yawDelta, f.horizontalSpeed(), f.deltaY(),
                    f.onGround() ? "G" : "A", f.ping(), flag));
            prev = f;
        }
        return lines;
    }
}
