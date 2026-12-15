package io.github.k3n0su.wxanticheat.check.movement;

import io.github.k3n0su.wxanticheat.WXAnticheat;
import io.github.k3n0su.wxanticheat.check.Check;
import io.github.k3n0su.wxanticheat.check.CheckType;
import io.github.k3n0su.wxanticheat.check.Trigger;
import io.github.k3n0su.wxanticheat.physics.collision.BlockContext;
import io.github.k3n0su.wxanticheat.player.PlayerData;

public final class SpiderCheck extends Check {

    private static final int TICKS = 8;
    private int climbStreak;

    public SpiderCheck(WXAnticheat plugin) {
        super(plugin, CheckType.SPIDER, Trigger.MOVEMENT);
    }

    @Override
    public void onMovement(PlayerData data) {
        BlockContext ctx = data.blockContext();
        if (data.movement().onGround() || !ctx.adjacentWall() || ctx.climbable() || ctx.inLiquid()) {
            climbStreak = 0;
            return;
        }
        var cur = data.movement().current();
        var prev = data.movement().previous();
        if (cur == null) {
            climbStreak = 0;
            return;
        }
        double dy = cur.deltaY();
        double prevDy = prev != null ? prev.deltaY() : dy;
        double horizontal = data.movement().horizontalDistance();

        boolean notDecaying = dy >= prevDy - 0.03;
        observe("dy", dy);
        observe("horizontal", horizontal);
        boolean climbing = dy > 0.07 && dy < 0.35 && horizontal < 0.10 && notDecaying;
        if (climbing) {
            climbStreak++;
            if (climbStreak >= TICKS) {
                flag(data, Math.min(1.0, 0.4 + (climbStreak - TICKS) * 0.05),
                        String.format("wall-climb %d ticks dy=%.3f h=%.3f", climbStreak, dy, horizontal));
            }
        } else {
            climbStreak = 0;
        }
    }
}
