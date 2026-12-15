package io.github.k3n0su.wxanticheat.check;

public enum CheckType {

    REACH("Reach", Category.COMBAT, true, 6.0),
    KILLAURA("KillAura", Category.COMBAT, true, 7.0),
    AIM_ASSIST("AimAssist", Category.COMBAT, true, 5.0),
    SILENT_AIM("SilentAim", Category.COMBAT, true, 6.0),
    TRIGGERBOT("TriggerBot", Category.COMBAT, true, 6.0),
    ROTATION_SPOOF("RotationSpoof", Category.COMBAT, true, 5.0),
    ANTI_KNOCKBACK("AntiKnockback", Category.COMBAT, false, 6.0),
    VELOCITY("Velocity", Category.COMBAT, false, 5.0),
    CRITICALS("Criticals", Category.COMBAT, true, 4.0),
    SHIELD_MACRO("ShieldMacro", Category.COMBAT, true, 4.0),
    WTAP_MACRO("WTapMacro", Category.COMBAT, true, 4.0),
    SPRINT_RESET("SprintReset", Category.COMBAT, true, 4.0),

    SPEED("Speed", Category.MOVEMENT, true, 6.0),
    FLY("Fly", Category.MOVEMENT, true, 7.0),
    AIRWALK("AirWalk", Category.MOVEMENT, true, 6.0),
    GLIDE("Glide", Category.MOVEMENT, true, 5.0),
    STRAFE("Strafe", Category.MOVEMENT, true, 5.0),
    SPIDER("Spider", Category.MOVEMENT, true, 6.0),
    JESUS("Jesus", Category.MOVEMENT, true, 6.0),
    NOFALL("NoFall", Category.MOVEMENT, true, 7.0),
    NOSLOW("NoSlow", Category.MOVEMENT, true, 5.0),
    STEP("Step", Category.MOVEMENT, true, 5.0),
    TIMER("Timer", Category.MOVEMENT, true, 6.0),
    BLINK("Blink", Category.MOVEMENT, true, 6.0),
    TELEPORT_EXPLOIT("TeleportExploit", Category.MOVEMENT, true, 5.0),
    ELYTRA("Elytra", Category.MOVEMENT, true, 5.0),

    AIM_BEHAVIOR("AimBehavior", Category.BEHAVIORAL, true, 8.0),
    MACRO_BEHAVIOR("MacroBehavior", Category.BEHAVIORAL, true, 8.0),
    REACTION_BEHAVIOR("ReactionBehavior", Category.BEHAVIORAL, true, 7.0);

    private final String displayName;
    private final Category category;
    private final boolean enabledByDefault;
    private final double defaultWeight;

    CheckType(String displayName, Category category, boolean enabledByDefault, double defaultWeight) {
        this.displayName = displayName;
        this.category = category;
        this.enabledByDefault = enabledByDefault;
        this.defaultWeight = defaultWeight;
    }

    public String displayName() {
        return displayName;
    }

    public Category category() {
        return category;
    }

    public boolean enabledByDefault() {
        return enabledByDefault;
    }

    public double defaultWeight() {
        return defaultWeight;
    }

    public String configKey() {
        return displayName.toLowerCase(java.util.Locale.ROOT);
    }
}
