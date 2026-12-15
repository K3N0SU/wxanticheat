package io.github.k3n0su.wxanticheat.behavioral;

import io.github.k3n0su.wxanticheat.WXAnticheat;
import io.github.k3n0su.wxanticheat.behavioral.analyzer.AimAnalyzer;
import io.github.k3n0su.wxanticheat.behavioral.analyzer.BehavioralCheck;
import io.github.k3n0su.wxanticheat.behavioral.analyzer.MacroAnalyzer;
import io.github.k3n0su.wxanticheat.behavioral.analyzer.ReactionAnalyzer;
import io.github.k3n0su.wxanticheat.behavioral.model.BehaviorModel;
import io.github.k3n0su.wxanticheat.behavioral.model.LogisticModel;
import io.github.k3n0su.wxanticheat.check.AttackContext;
import io.github.k3n0su.wxanticheat.packet.ActionType;
import io.github.k3n0su.wxanticheat.player.PlayerData;

import java.util.List;

public final class BehavioralEngine {

    private final WXAnticheat plugin;
    private final BehaviorModel model;
    private final List<BehavioralCheck> analyzers;

    public BehavioralEngine(WXAnticheat plugin) {
        this.plugin = plugin;
        this.model = LogisticModel.load(
                plugin.getDataFolder().toPath().resolve("model.json"),
                plugin.config().modelWeights(), plugin.config().modelBias(), plugin.getLogger());
        this.analyzers = List.of(
                new AimAnalyzer(plugin, model),
                new MacroAnalyzer(plugin, model),
                new ReactionAnalyzer(plugin, model));
        for (BehavioralCheck c : analyzers) {
            plugin.checkManager().register(c);
        }
    }

    public void onMovement(PlayerData data, long now) {
        maybeAnalyze(data, now);
    }

    public void onAttack(PlayerData data, AttackContext ctx, long now) {
        data.profile().onAttackForReaction(ctx.targetEntityId(), now);
        if (ctx.targetWasValid()) {
            data.profile().addHitAngle(ctx.angleToTarget());
        }
        maybeAnalyze(data, now);
    }

    public void onAction(PlayerData data, ActionType type, long now) {
        maybeAnalyze(data, now);
    }

    private void maybeAnalyze(PlayerData data, long now) {
        if (now - data.lastBehavioralAnalysis() < plugin.config().behavioralAnalysisCooldownMs()) {
            return;
        }
        if (data.isExempt(now)) return;
        data.setLastBehavioralAnalysis(now);
        for (BehavioralCheck c : analyzers) {
            if (c.enabled()) {
                c.analyze(data);
            }
        }
    }

    public BehaviorModel model() {
        return model;
    }
}
