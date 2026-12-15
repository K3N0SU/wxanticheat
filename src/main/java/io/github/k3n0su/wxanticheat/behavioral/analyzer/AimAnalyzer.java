package io.github.k3n0su.wxanticheat.behavioral.analyzer;

import io.github.k3n0su.wxanticheat.WXAnticheat;
import io.github.k3n0su.wxanticheat.behavioral.feature.AimFeatureExtractor;
import io.github.k3n0su.wxanticheat.behavioral.feature.FeatureVector;
import io.github.k3n0su.wxanticheat.behavioral.model.BehaviorModel;
import io.github.k3n0su.wxanticheat.check.CheckType;
import io.github.k3n0su.wxanticheat.player.PlayerData;

public final class AimAnalyzer extends BehavioralCheck {

    public AimAnalyzer(WXAnticheat plugin, BehaviorModel model) {
        super(plugin, CheckType.AIM_BEHAVIOR, model);
    }

    @Override
    public void analyze(PlayerData data) {
        if (!data.inCombat(System.currentTimeMillis())) return;
        FeatureVector fv = AimFeatureExtractor.extract(data, plugin.config().behavioralMinSamples());
        evaluate(data, fv, "aim-profile");
    }
}
