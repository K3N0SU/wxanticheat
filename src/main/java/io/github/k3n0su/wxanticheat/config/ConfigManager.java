package io.github.k3n0su.wxanticheat.config;

import io.github.k3n0su.wxanticheat.check.Category;
import io.github.k3n0su.wxanticheat.check.CheckType;
import io.github.k3n0su.wxanticheat.confidence.EnforcementTier;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;

public final class ConfigManager {

    private final JavaPlugin plugin;

    private FileConfiguration config;
    private FileConfiguration checks;
    private FileConfiguration behavioral;
    private FileConfiguration messages;

    public ConfigManager(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public void load() {
        saveDefault("config.yml");
        saveDefault("checks.yml");
        saveDefault("behavioral.yml");
        saveDefault("messages.yml");

        config = plugin.getConfig();         checks = loadFile("checks.yml");
        behavioral = loadFile("behavioral.yml");
        messages = loadFile("messages.yml");
    }

    public java.util.List<String> validate() {
        return validate(config, checks, behavioral);
    }

    public static java.util.List<String> validate(FileConfiguration config, FileConfiguration checks,
                                                  FileConfiguration behavioral) {
        java.util.List<String> problems = new java.util.ArrayList<>();
        double punishAt = config.getDouble("enforcement.punish-at-confidence", 99.0);
        if (punishAt < 0 || punishAt > 100) {
            problems.add("enforcement.punish-at-confidence must be between 0 and 100, got " + punishAt);
        }
        if (config.getBoolean("enforcement.enabled", false)
                && config.getStringList("enforcement.commands").isEmpty()) {
            problems.add("enforcement.enabled is true but enforcement.commands is empty");
        }
        double previous = 0;
        for (String tier : new String[]{"alert", "strong", "high", "extreme"}) {
            String path = "confidence.tiers." + tier;
            double value = config.getDouble(path, Double.NaN);
            if (Double.isNaN(value)) {
                continue;
            }
            if (value <= 0 || value > 100) {
                problems.add(path + " must be in (0, 100], got " + value);
            } else if (value <= previous) {
                problems.add(path + " (" + value + ") must be higher than the tier below it (" + previous + ")");
            }
            previous = Math.max(previous, value);
        }
        for (String category : new String[]{"combat", "movement", "behavioral"}) {
            double decay = config.getDouble("confidence.decay." + category, 1.0);
            if (decay < 0) {
                problems.add("confidence.decay." + category + " must not be negative, got " + decay);
            }
        }
        int systems = config.getInt("confidence.correlation.min-distinct-systems", 3);
        if (systems < 1) {
            problems.add("confidence.correlation.min-distinct-systems must be at least 1, got " + systems);
        }
        int categories = config.getInt("confidence.correlation.min-distinct-categories", 2);
        if (categories < 1 || categories > 3) {
            problems.add("confidence.correlation.min-distinct-categories must be 1, 2 or 3, got " + categories);
        }
        if (config.getLong("confidence.correlation.min-sustain-millis", 120_000L) < 0) {
            problems.add("confidence.correlation.min-sustain-millis must not be negative");
        }
        for (String path : new String[]{"confidence.alert-tier", "confidence.evidence-tier"}) {
            String raw = config.getString(path);
            if (raw == null) {
                continue;
            }
            try {
                EnforcementTier.valueOf(raw.toUpperCase(java.util.Locale.ROOT));
            } catch (IllegalArgumentException e) {
                problems.add(path + " is not a tier name: " + raw);
            }
        }
        if (config.getInt("performance.worker-threads", 0) < 0) {
            problems.add("performance.worker-threads must be 0 (auto) or positive");
        }
        for (String key : new String[]{"join-grace-millis", "teleport-grace-millis", "velocity-grace-millis",
                "world-change-grace-millis"}) {
            if (config.getLong("exemptions." + key, 0L) < 0) {
                problems.add("exemptions." + key + " must not be negative");
            }
        }
        if (config.getLong("alerts.throttle-millis", 1500L) < 0) {
            problems.add("alerts.throttle-millis must not be negative");
        }
        var section = checks.getConfigurationSection("checks");
        if (section != null) {
            java.util.Set<String> known = new java.util.HashSet<>();
            for (CheckType type : CheckType.values()) {
                known.add(type.configKey());
            }
            for (String key : section.getKeys(false)) {
                if (!known.contains(key)) {
                    problems.add("checks." + key + " is not a known check");
                } else if (section.getDouble(key + ".weight", 0.0) < 0) {
                    problems.add("checks." + key + ".weight must not be negative");
                }
            }
        }
        double sensitivity = behavioral.getDouble("behavioral.sensitivity", 1.0);
        if (sensitivity <= 0) {
            problems.add("behavioral.sensitivity must be positive, got " + sensitivity);
        }
        double maxSeverity = behavioral.getDouble("behavioral.max-severity-per-analysis", 0.6);
        if (maxSeverity <= 0 || maxSeverity > 1) {
            problems.add("behavioral.max-severity-per-analysis must be in (0, 1], got " + maxSeverity);
        }
        if (behavioral.getInt("behavioral.min-samples", 64) < 8) {
            problems.add("behavioral.min-samples must be at least 8");
        }
        return problems;
    }

    public void reload() {
        plugin.reloadConfig();
        load();
    }

    private void saveDefault(String name) {
        File f = new File(plugin.getDataFolder(), name);
        if (!f.exists()) {
            plugin.saveResource(name, false);
        }
    }

    private FileConfiguration loadFile(String name) {
        return YamlConfiguration.loadConfiguration(new File(plugin.getDataFolder(), name));
    }

    public boolean enforcementEnabled() {
        return config.getBoolean("enforcement.enabled", false);
    }

    public java.util.List<String> punishmentCommands() {
        return config.getStringList("enforcement.commands");
    }

    public double punishAtConfidence() {
        return config.getDouble("enforcement.punish-at-confidence", 99.0);
    }

    public boolean requireCorrelation() {
        return config.getBoolean("enforcement.require-correlation", true);
    }

    public boolean punishOnce() {
        return config.getBoolean("enforcement.punish-once", true);
    }

    public boolean broadcastOnPunish() {
        return config.getBoolean("enforcement.broadcast", true);
    }

    public String broadcastMessage() {
        return config.getString("enforcement.broadcast-message",
                "&8[&cWX&8] &f%player% &7was punished &8(&econfidence %confidence%%&8).");
    }

    public double tierThreshold(EnforcementTier tier) {
        String key = switch (tier) {
            case ALERT -> "alert";
            case STRONG -> "strong";
            case HIGH -> "high";
            case EXTREME -> "extreme";
            default -> null;
        };
        if (key == null) return tier.minScore();
        return config.getDouble("confidence.tiers." + key, tier.minScore());
    }

    public EnforcementTier tierFor(double score) {
        EnforcementTier result = EnforcementTier.MONITORING;
        for (EnforcementTier t : EnforcementTier.values()) {
            if (t == EnforcementTier.MONITORING) continue;
            if (score >= tierThreshold(t)) result = t;
        }
        return result;
    }

    public boolean cancelFly() {
        return config.getBoolean("prevention.cancel-fly", true);
    }


    public int workerThreads() {
        int configured = config.getInt("performance.worker-threads", 0);
        if (configured > 0) return configured;
        return Math.max(1, Runtime.getRuntime().availableProcessors() - 2);
    }

    public double decay(Category category) {
        return switch (category) {
            case COMBAT -> config.getDouble("confidence.decay.combat", 1.5);
            case MOVEMENT -> config.getDouble("confidence.decay.movement", 1.5);
            case BEHAVIORAL -> config.getDouble("confidence.decay.behavioral", 0.75);
        };
    }

    public int minDistinctSystems() {
        return config.getInt("confidence.correlation.min-distinct-systems", 3);
    }

    public int minDistinctCategories() {
        return config.getInt("confidence.correlation.min-distinct-categories", 2);
    }

    public long minSustainMillis() {
        return config.getLong("confidence.correlation.min-sustain-millis", 120_000L);
    }

    public EnforcementTier alertTier() {
        return tier("confidence.alert-tier", EnforcementTier.ALERT);
    }

    public EnforcementTier evidenceCaptureTier() {
        return tier("confidence.evidence-tier", EnforcementTier.STRONG);
    }

    private EnforcementTier tier(String path, EnforcementTier def) {
        String raw = config.getString(path, def.name());
        try {
            return EnforcementTier.valueOf(raw.toUpperCase(java.util.Locale.ROOT));
        } catch (IllegalArgumentException e) {
            return def;
        }
    }

    public long alertThrottleMs() {
        return config.getLong("alerts.throttle-millis", 1500L);
    }

    public long joinGraceMs() {
        return config.getLong("exemptions.join-grace-millis", 5000L);
    }

    public long teleportGraceMs() {
        return config.getLong("exemptions.teleport-grace-millis", 2000L);
    }

    public long velocityGraceMs() {
        return config.getLong("exemptions.velocity-grace-millis", 1500L);
    }

    public long worldChangeGraceMs() {
        return config.getLong("exemptions.world-change-grace-millis", 4000L);
    }


    public boolean exemptCreative() {
        return config.getBoolean("exemptions.exempt-creative", true);
    }

    public boolean exemptSpectator() {
        return config.getBoolean("exemptions.exempt-spectator", true);
    }

    public boolean exemptOp() {
        return config.getBoolean("exemptions.exempt-op", true);
    }

    public boolean exemptFlying() {
        return config.getBoolean("exemptions.exempt-flying", true);
    }

    public boolean checkEnabled(CheckType type) {
        return checks.getBoolean("checks." + type.configKey() + ".enabled", type.enabledByDefault());
    }

    public double checkWeight(CheckType type) {
        return checks.getDouble("checks." + type.configKey() + ".weight", type.defaultWeight());
    }

    public int behavioralMinSamples() {
        return behavioral.getInt("behavioral.min-samples", 64);
    }

    public long behavioralAnalysisCooldownMs() {
        return behavioral.getLong("behavioral.analysis-cooldown-millis", 3000L);
    }

    public double behavioralSensitivity() {
        return behavioral.getDouble("behavioral.sensitivity", 1.0);
    }

    public double behavioralMaxSeverity() {
        return behavioral.getDouble("behavioral.max-severity-per-analysis", 0.6);
    }

    public double modelBias() {
        return behavioral.getDouble("model.bias", -3.5);
    }

    public java.util.Map<String, Double> modelWeights() {
        java.util.Map<String, Double> map = new java.util.HashMap<>();
        var section = behavioral.getConfigurationSection("model.weights");
        if (section != null) {
            for (String key : section.getKeys(false)) {
                map.put(key, section.getDouble(key));
            }
        }
        return map;
    }

    public boolean logFeatures() {
        return behavioral.getBoolean("model.log-features", false);
    }

    public String prefix() {
        return messages.getString("prefix", "&8[&cWX&8] &r");
    }

    public String message(String key, String def) {
        return messages.getString("messages." + key, def);
    }
}
