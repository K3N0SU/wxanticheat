package io.github.k3n0su.wxanticheat.check.combat;

import io.github.k3n0su.wxanticheat.WXAnticheat;
import io.github.k3n0su.wxanticheat.check.Check;
import io.github.k3n0su.wxanticheat.check.CheckType;
import io.github.k3n0su.wxanticheat.check.Trigger;
import io.github.k3n0su.wxanticheat.player.PlayerData;
import io.github.k3n0su.wxanticheat.player.tracker.RotationTracker;

public final class AimAssistCheck extends Check {

    private static final float SNAP = 12.0f;
    private static final float MICRO = 0.6f;

    public AimAssistCheck(WXAnticheat plugin) {
        super(plugin, CheckType.AIM_ASSIST, Trigger.ROTATION);
    }

    @Override
    public void onRotation(PlayerData data) {
        if (!data.inCombat(System.currentTimeMillis())) return;

        RotationTracker rot = data.rotation();
        if (rot.yawDeltas().size() < 5) return;

        double snap = rot.yawDeltas().recent(4);
        double m1 = rot.yawDeltas().recent(3);
        double m2 = rot.yawDeltas().recent(2);
        double m3 = rot.yawDeltas().recent(1);
        double m4 = rot.yawDeltas().recent(0);

        boolean snapped = snap > SNAP;
        boolean locked = m1 < MICRO && m2 < MICRO && m3 < MICRO && m4 < MICRO;
        double microSpread = Math.abs(m1 - m4) + Math.abs(m2 - m3);
        observe("snap", snap);
        if (locked) observe("microSpread", microSpread);

        if (snapped && locked && microSpread < 0.15) {
            double severity = 0.45 + 0.3 * Math.min(1.0, snap / 40.0);
            flag(data, Math.min(1.0, severity), String.format(
                    "snap=%.1f° then locked micro=[%.2f,%.2f,%.2f,%.2f]", snap, m1, m2, m3, m4));
        }
    }
}
