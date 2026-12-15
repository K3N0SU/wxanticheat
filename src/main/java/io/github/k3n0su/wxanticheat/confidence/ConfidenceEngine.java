package io.github.k3n0su.wxanticheat.confidence;

import io.github.k3n0su.wxanticheat.WXAnticheat;
import io.github.k3n0su.wxanticheat.api.event.FlagEvent;
import io.github.k3n0su.wxanticheat.api.event.ViolationEvent;
import io.github.k3n0su.wxanticheat.check.Category;
import io.github.k3n0su.wxanticheat.check.Check;
import io.github.k3n0su.wxanticheat.evidence.EvidenceBundle;
import io.github.k3n0su.wxanticheat.player.PlayerData;
import org.bukkit.Bukkit;

import java.util.ArrayList;

public final class ConfidenceEngine {

    private final WXAnticheat plugin;
    private volatile EvidenceCorrelator correlator;

    public ConfidenceEngine(WXAnticheat plugin, EvidenceCorrelator correlator) {
        this.plugin = plugin;
        this.correlator = correlator;
    }

    public EvidenceCorrelator correlator() {
        return correlator;
    }

    public void setCorrelator(EvidenceCorrelator correlator) {
        this.correlator = correlator;
    }

    public void report(PlayerData data, Check check, double severity, String detail) {
        if (severity <= 0.0) return;

        long now = System.currentTimeMillis();
        Category category = check.category();
        double contribution = severity * check.weight();

        ConfidenceState state = data.confidence();
        state.addToCategory(category, contribution, now);
        Violation v = new Violation(check.type(), severity, contribution, detail, now);
        state.recordViolation(v);

        double overall = state.overall(now);

                data.evidenceRecorder().tagLastFrame(check.type().displayName(), severity);

                plugin.logManager().onFlag(data, v, overall);

                fireFlagEvent(data, check, severity, overall, detail);

        EnforcementTier previous = state.tier();
        EnforcementTier current = plugin.config().tierFor(overall);
                if (current.atLeast(plugin.config().alertTier())) {
            plugin.alertManager().sendFlagAlert(data, v, overall, current,
                    correlator.distinctSystems(state));
        }

        if (current.ordinal() > previous.ordinal()) {
            state.setTier(current);
            onEscalation(data, previous, current, overall, now);
        } else if (current.ordinal() < previous.ordinal()) {
                        state.setTier(current);
        }

                        plugin.punishmentHandler().tryPunish(data, overall, correlator, now);
    }

    private void onEscalation(PlayerData data, EnforcementTier from, EnforcementTier to,
                              double overall, long now) {
        int systems = correlator.distinctSystems(data.confidence());
        plugin.alertManager().sendEscalation(data, from, to, overall, systems);
        fireViolationEvent(data, from, to, overall, systems);

        if (to.atLeast(plugin.config().evidenceCaptureTier())) {
            captureEvidence(data, to, overall, now);
        }
                    }

    private void captureEvidence(PlayerData data, EnforcementTier tier, double overall, long now) {
        String trigger = data.confidence().history().isEmpty()
                ? "unknown"
                : data.confidence().history().peekLast().check().displayName();
        EvidenceBundle bundle = data.evidenceRecorder().capture(
                now + "_" + data.name(), trigger, overall, tier.label(), now,
                new ArrayList<>(data.confidence().history()));
        String id = plugin.evidenceStore().save(bundle);         if (id != null) {
            plugin.logManager().debug("Captured evidence " + id + " for " + data.name());
        }
    }

    private void fireFlagEvent(PlayerData data, Check check, double severity, double overall, String detail) {
        Bukkit.getScheduler().runTask(plugin, () -> Bukkit.getPluginManager().callEvent(
                new FlagEvent(data.uuid(), data.bukkitPlayer(), check.type(), severity, overall, detail)));
    }

    private void fireViolationEvent(PlayerData data, EnforcementTier from, EnforcementTier to,
                                    double overall, int systems) {
        Bukkit.getScheduler().runTask(plugin, () -> Bukkit.getPluginManager().callEvent(
                new ViolationEvent(data.uuid(), data.bukkitPlayer(), from, to, overall, systems)));
    }
}
