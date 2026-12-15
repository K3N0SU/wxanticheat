package io.github.k3n0su.wxanticheat.check.movement;

import io.github.k3n0su.wxanticheat.WXAnticheat;
import io.github.k3n0su.wxanticheat.check.Check;
import io.github.k3n0su.wxanticheat.check.CheckType;
import io.github.k3n0su.wxanticheat.check.Trigger;
import io.github.k3n0su.wxanticheat.physics.collision.BlockContext;
import io.github.k3n0su.wxanticheat.player.PlayerData;
import io.github.k3n0su.wxanticheat.player.tracker.MovementSnapshot;

public final class NoFallCheck extends Check {

    private double fallDistance;
    private int streak;

    public NoFallCheck(WXAnticheat plugin) {
        super(plugin, CheckType.NOFALL, Trigger.MOVEMENT);
    }

    @Override
    public void onMovement(PlayerData data) {
        BlockContext ctx = data.blockContext();
        MovementSnapshot cur = data.movement().current();
        if (cur == null) return;

        if (ctx == BlockContext.UNKNOWN || ctx.time() == 0L) {
            fallDistance = 0;
            streak = 0;
            return;
        }

        boolean claimsGround = data.movement().onGround();
        long now = cur.time();

        if (ctx.supported() || ctx.inLiquid() || ctx.climbable() || ctx.inWeb()
                || data.verticalExempt() || data.inVelocityGrace(now)) {
            fallDistance = 0;
            streak = 0;
            return;
        }

        double dy = cur.deltaY();
        if (dy < 0) fallDistance += -dy;

        if (claimsGround || dy < -0.1) {
            plugin.logManager().debug(String.format(
                    "[NoFall] %s claimsGround=%b supported=%b dy=%.3f fall=%.1f",
                    data.name(), claimsGround, ctx.supported(), dy, fallDistance));
        }

        if (claimsGround) {
            observe("dyOnGround", dy);
            observe("fallOnGround", fallDistance);
        }
        boolean impossible = claimsGround && (dy < -0.10 || fallDistance > 1.5);
        if (impossible) {
            double severity = Math.min(1.0, 0.6 + Math.min(0.4, fallDistance / 8.0));
            flag(data, severity, String.format(
                    "onGround=true while airborne: fall=%.1f dy=%.3f", fallDistance, dy));
        }
    }
}
