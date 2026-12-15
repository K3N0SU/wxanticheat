package io.github.k3n0su.wxanticheat.check;

import io.github.k3n0su.wxanticheat.WXAnticheat;
import io.github.k3n0su.wxanticheat.check.combat.*;
import io.github.k3n0su.wxanticheat.check.movement.*;
import io.github.k3n0su.wxanticheat.packet.ActionType;
import io.github.k3n0su.wxanticheat.player.PlayerData;

import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class CheckManager {

    private final WXAnticheat plugin;

    private final Map<CheckType, Check> byType = new EnumMap<>(CheckType.class);
    private final List<Check> movementChecks = new ArrayList<>();
    private final List<Check> rotationChecks = new ArrayList<>();
    private final List<Check> attackChecks = new ArrayList<>();
    private final List<Check> actionChecks = new ArrayList<>();

    public CheckManager(WXAnticheat plugin) {
        this.plugin = plugin;
    }

    public void registerDefaults() {
        register(new ReachCheck(plugin));
        register(new KillAuraCheck(plugin));
        register(new AimAssistCheck(plugin));
        register(new SilentAimCheck(plugin));
        register(new TriggerBotCheck(plugin));
        register(new RotationSpoofCheck(plugin));
        register(new AntiKnockbackCheck(plugin));
        register(new VelocityCheck(plugin));
        register(new CriticalsCheck(plugin));
        register(new ShieldMacroCheck(plugin));
        register(new WTapMacroCheck(plugin));
        register(new SprintResetCheck(plugin));

        register(new SpeedCheck(plugin));
        register(new FlyCheck(plugin));
        register(new AirWalkCheck(plugin));
        register(new GlideCheck(plugin));
        register(new StrafeCheck(plugin));
        register(new SpiderCheck(plugin));
        register(new JesusCheck(plugin));
        register(new NoFallCheck(plugin));
        register(new NoSlowCheck(plugin));
        register(new StepCheck(plugin));
        register(new TimerCheck(plugin));
        register(new BlinkCheck(plugin));
        register(new TeleportExploitCheck(plugin));
        register(new ElytraCheck(plugin));
    }

    public void register(Check check) {
        check.setEnabled(plugin.config().checkEnabled(check.type()));
        check.setWeight(plugin.config().checkWeight(check.type()));

        byType.put(check.type(), check);
        if (check.triggers().contains(Trigger.MOVEMENT)) movementChecks.add(check);
        if (check.triggers().contains(Trigger.ROTATION)) rotationChecks.add(check);
        if (check.triggers().contains(Trigger.ATTACK)) attackChecks.add(check);
        if (check.triggers().contains(Trigger.ACTION)) actionChecks.add(check);
    }

    public void runMovement(PlayerData data) {
        for (int i = 0; i < movementChecks.size(); i++) {
            Check c = movementChecks.get(i);
            if (c.enabled()) c.onMovement(data);
        }
    }

    public void runRotation(PlayerData data) {
        for (int i = 0; i < rotationChecks.size(); i++) {
            Check c = rotationChecks.get(i);
            if (c.enabled()) c.onRotation(data);
        }
    }

    public void runAttack(PlayerData data, AttackContext attack) {
        for (int i = 0; i < attackChecks.size(); i++) {
            Check c = attackChecks.get(i);
            if (c.enabled()) c.onAttack(data, attack);
        }
    }

    public void runAction(PlayerData data, ActionType action) {
        for (int i = 0; i < actionChecks.size(); i++) {
            Check c = actionChecks.get(i);
            if (c.enabled()) c.onAction(data, action);
        }
    }

    public Check byType(CheckType type) {
        return byType.get(type);
    }

    public Check byName(String name) {
        String lower = name.toLowerCase(Locale.ROOT);
        for (Check c : byType.values()) {
            if (c.type().displayName().toLowerCase(Locale.ROOT).equals(lower)) return c;
        }
        return null;
    }

    public Collection<Check> all() {
        return byType.values();
    }

    public void reloadConfig() {
        for (Check c : byType.values()) {
            c.setEnabled(plugin.config().checkEnabled(c.type()));
            c.setWeight(plugin.config().checkWeight(c.type()));
        }
    }
}
