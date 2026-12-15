package io.github.k3n0su.wxanticheat.behavioral.analyzer;

import io.github.k3n0su.wxanticheat.WXAnticheat;
import io.github.k3n0su.wxanticheat.behavioral.feature.FeatureVector;
import io.github.k3n0su.wxanticheat.behavioral.model.BehaviorModel;
import io.github.k3n0su.wxanticheat.check.Check;
import io.github.k3n0su.wxanticheat.check.CheckType;
import io.github.k3n0su.wxanticheat.player.PlayerData;

public abstract class BehavioralCheck extends Check {

    protected final BehaviorModel model;

    protected BehavioralCheck(WXAnticheat plugin, CheckType type, BehaviorModel model) {
        super(plugin, type);
        this.model = model;
    }

    public abstract void analyze(PlayerData data);

    protected void evaluate(PlayerData data, FeatureVector fv, String label) {
        if (!fv.hasSufficientData() || fv.isEmpty()) return;
        double score = model.score(fv);

        if (plugin.config().logFeatures()) {
            plugin.featureLogger().log(label, data.name(), fv, score);
        }

        if (score < 0.5) return;

        double cap = plugin.config().behavioralMaxSeverity();
        double severity = Math.min(score, cap);
        flag(data, severity, label + " score=" + String.format("%.2f", score) + " [" + fv + "]");
    }
}
