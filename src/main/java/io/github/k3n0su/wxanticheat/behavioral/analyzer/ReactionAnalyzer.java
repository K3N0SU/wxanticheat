package io.github.k3n0su.wxanticheat.behavioral.analyzer;

import io.github.k3n0su.wxanticheat.WXAnticheat;
import io.github.k3n0su.wxanticheat.behavioral.feature.FeatureVector;
import io.github.k3n0su.wxanticheat.behavioral.feature.ReactionFeatureExtractor;
import io.github.k3n0su.wxanticheat.behavioral.model.BehaviorModel;
import io.github.k3n0su.wxanticheat.check.CheckType;
import io.github.k3n0su.wxanticheat.player.PlayerData;

public final class ReactionAnalyzer extends BehavioralCheck {

    public ReactionAnalyzer(WXAnticheat plugin, BehaviorModel model) {
        super(plugin, CheckType.REACTION_BEHAVIOR, model);
    }

    @Override
    public void analyze(PlayerData data) {
        FeatureVector fv = ReactionFeatureExtractor.extract(data, plugin.config().behavioralMinSamples() / 2);
        evaluate(data, fv, "reaction-profile");
    }
}
