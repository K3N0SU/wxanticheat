package io.github.k3n0su.wxanticheat.check.combat;

import io.github.k3n0su.wxanticheat.WXAnticheat;
import io.github.k3n0su.wxanticheat.check.AttackContext;
import io.github.k3n0su.wxanticheat.check.Check;
import io.github.k3n0su.wxanticheat.check.CheckType;
import io.github.k3n0su.wxanticheat.check.Trigger;
import io.github.k3n0su.wxanticheat.player.PlayerData;

public final class ReachCheck extends Check {

    private static final double VANILLA_REACH = 3.0;
    private static final double BASE_TOLERANCE = 0.4;

    public ReachCheck(WXAnticheat plugin) {
        super(plugin, CheckType.REACH, Trigger.ATTACK);
    }

    @Override
    public void onAttack(PlayerData data, AttackContext attack) {
        if (!attack.targetWasValid()) return;
        long now = attack.time();
        if (data.inVelocityGrace(now)) return;

        long compMs = data.network().compensationWindowMs();
        double pingBlocks = Math.min(1.5, compMs / 1000.0 * 3.0);
        double limit = VANILLA_REACH + BASE_TOLERANCE + pingBlocks;

        observe("distance", attack.reachDistance());
        double over = attack.reachDistance() - limit;
        if (over > 0) {
            double severity = Math.min(1.0, over / 1.5);
            flag(data, severity, String.format("reach=%.2f limit=%.2f (comp=%dms)",
                    attack.reachDistance(), limit, compMs));
        }
    }
}
