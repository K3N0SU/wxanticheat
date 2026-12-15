package io.github.k3n0su.wxanticheat.check;

import io.github.k3n0su.wxanticheat.WXAnticheat;
import io.github.k3n0su.wxanticheat.packet.ActionType;
import io.github.k3n0su.wxanticheat.player.PlayerData;

import java.util.EnumSet;

public abstract class Check {

    protected final WXAnticheat plugin;
    private final CheckType type;
    private final EnumSet<Trigger> triggers;
    private double weight;
    private boolean enabled;

    protected Check(WXAnticheat plugin, CheckType type, Trigger... triggers) {
        this.plugin = plugin;
        this.type = type;
        this.triggers = triggers.length == 0
                ? EnumSet.noneOf(Trigger.class)
                : EnumSet.copyOf(java.util.Arrays.asList(triggers));
        this.weight = type.defaultWeight();
        this.enabled = type.enabledByDefault();
    }

    public EnumSet<Trigger> triggers() {
        return triggers;
    }

    public void onMovement(PlayerData data) {
    }

    public void onRotation(PlayerData data) {
    }

    public void onAttack(PlayerData data, AttackContext attack) {
    }

    public void onAction(PlayerData data, ActionType action) {
    }

    protected final void flag(PlayerData data, double severity, String detail) {
        if (!enabled) return;
        double clamped = severity < 0 ? 0 : (severity > 1 ? 1 : severity);
        plugin.confidenceEngine().report(data, this, clamped, detail);
    }

    protected final void observe(String metric, double value) {
    }

    public CheckType type() {
        return type;
    }

    public Category category() {
        return type.category();
    }

    public String name() {
        return type.displayName();
    }

    public double weight() {
        return weight;
    }

    public void setWeight(double weight) {
        this.weight = weight;
    }

    public boolean enabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }
}
