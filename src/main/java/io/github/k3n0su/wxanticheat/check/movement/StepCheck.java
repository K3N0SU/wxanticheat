package io.github.k3n0su.wxanticheat.check.movement;

import io.github.k3n0su.wxanticheat.WXAnticheat;
import io.github.k3n0su.wxanticheat.check.Check;
import io.github.k3n0su.wxanticheat.check.CheckType;
import io.github.k3n0su.wxanticheat.check.Trigger;
import io.github.k3n0su.wxanticheat.player.PlayerData;

public final class StepCheck extends Check {

    private static final double VANILLA_STEP = 0.6;
    private static final double TOLERANCE = 0.05;

    public StepCheck(WXAnticheat plugin) {
        super(plugin, CheckType.STEP, Trigger.MOVEMENT);
    }

    @Override
    public void onMovement(PlayerData data) {
        boolean grounded = data.movement().onGround() && data.movement().wasOnGround();
        if (!grounded) return;

        double dy = data.movement().deltaY();
        observe("stepDy", dy);
        if (dy > VANILLA_STEP + TOLERANCE) {
            double severity = Math.min(1.0, (dy - VANILLA_STEP) / 1.0);
            flag(data, severity, String.format("stepped %.3f blocks while grounded (max %.2f)",
                    dy, VANILLA_STEP));
        }
    }
}
