package io.github.k3n0su.wxanticheat.behavioral.analyzer;

import io.github.k3n0su.wxanticheat.WXAnticheat;
import io.github.k3n0su.wxanticheat.behavioral.feature.FeatureVector;
import io.github.k3n0su.wxanticheat.behavioral.feature.MacroFeatureExtractor;
import io.github.k3n0su.wxanticheat.behavioral.model.BehaviorModel;
import io.github.k3n0su.wxanticheat.check.CheckType;
import io.github.k3n0su.wxanticheat.player.PlayerData;

public final class MacroAnalyzer extends BehavioralCheck {

    public MacroAnalyzer(WXAnticheat plugin, BehaviorModel model) {
        super(plugin, CheckType.MACRO_BEHAVIOR, model);
    }

    @Override
    public void analyze(PlayerData data) {
        FeatureVector fv = MacroFeatureExtractor.extract(data, plugin.config().behavioralMinSamples());
        evaluate(data, fv, "macro-profile");
    }
}
