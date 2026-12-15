package io.github.k3n0su.wxanticheat.check.combat;

import io.github.k3n0su.wxanticheat.WXAnticheat;
import io.github.k3n0su.wxanticheat.check.Check;
import io.github.k3n0su.wxanticheat.check.CheckType;
import io.github.k3n0su.wxanticheat.check.Trigger;
import io.github.k3n0su.wxanticheat.player.PlayerData;

public final class RotationSpoofCheck extends Check {

    public RotationSpoofCheck(WXAnticheat plugin) {
        super(plugin, CheckType.ROTATION_SPOOF, Trigger.ROTATION);
    }

    @Override
    public void onRotation(PlayerData data) {
        float pitch = data.lastPitch();

        if (pitch > 90.0001f || pitch < -90.0001f) {
            flag(data, 1.0, "impossible pitch=" + pitch);
            return;
        }

        if (data.rotation().yawDeltas().size() >= 2) {
            double last = data.rotation().yawDeltas().recent(0);
            double prev = data.rotation().yawDeltas().recent(1);
            if (last > 90 && prev > 90) {
                flag(data, 0.8, String.format("yaw teleport %.0f° then %.0f°", prev, last));
            }
        }
    }
}
