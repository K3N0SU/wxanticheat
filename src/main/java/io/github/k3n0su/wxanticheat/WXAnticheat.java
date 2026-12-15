package io.github.k3n0su.wxanticheat;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.event.PacketListenerPriority;
import io.github.k3n0su.wxanticheat.alert.AlertManager;
import io.github.k3n0su.wxanticheat.api.WXApi;
import io.github.k3n0su.wxanticheat.behavioral.BehavioralEngine;
import io.github.k3n0su.wxanticheat.behavioral.FeatureLogger;
import io.github.k3n0su.wxanticheat.check.CheckManager;
import io.github.k3n0su.wxanticheat.command.WXCommand;
import io.github.k3n0su.wxanticheat.config.ConfigManager;
import io.github.k3n0su.wxanticheat.confidence.ConfidenceEngine;
import io.github.k3n0su.wxanticheat.confidence.EvidenceCorrelator;
import io.github.k3n0su.wxanticheat.confidence.PunishmentHandler;
import io.github.k3n0su.wxanticheat.evidence.EvidenceStore;
import io.github.k3n0su.wxanticheat.listener.PlayerConnectionListener;
import io.github.k3n0su.wxanticheat.log.LogManager;
import io.github.k3n0su.wxanticheat.packet.WXPacketListener;
import io.github.k3n0su.wxanticheat.physics.PredictionEngine;
import io.github.k3n0su.wxanticheat.physics.collision.BlockSampler;
import io.github.k3n0su.wxanticheat.player.EntityLocationCache;
import io.github.k3n0su.wxanticheat.player.PlayerData;
import io.github.k3n0su.wxanticheat.player.PlayerDataManager;
import io.github.k3n0su.wxanticheat.util.AsyncExecutor;
import io.github.retrooper.packetevents.factory.spigot.SpigotPacketEventsBuilder;
import org.bukkit.command.PluginCommand;
import org.bukkit.entity.Player;
import org.bukkit.plugin.ServicePriority;
import org.bukkit.plugin.java.JavaPlugin;

public final class WXAnticheat extends JavaPlugin {

    private ConfigManager configManager;
    private AsyncExecutor executor;
    private EntityLocationCache entityCache;
    private PredictionEngine predictionEngine;
    private EvidenceStore evidenceStore;
    private LogManager logManager;
    private AlertManager alertManager;
    private PunishmentHandler punishmentHandler;
    private ConfidenceEngine confidenceEngine;
    private PlayerDataManager dataManager;
    private CheckManager checkManager;
    private BehavioralEngine behavioralEngine;
    private FeatureLogger featureLogger;

    @Override
    public void onLoad() {
        PacketEvents.setAPI(SpigotPacketEventsBuilder.build(this));
        PacketEvents.getAPI().getSettings().checkForUpdates(false);
        PacketEvents.getAPI().load();
    }

    @Override
    public void onEnable() {
                this.configManager = new ConfigManager(this);
        this.configManager.load();
        configManager.validate().forEach(problem -> getLogger().warning("Config: " + problem));
        this.executor = new AsyncExecutor(configManager.workerThreads());
        this.entityCache = new EntityLocationCache();
        this.predictionEngine = new PredictionEngine();
        this.evidenceStore = new EvidenceStore(getDataFolder().toPath(), getLogger());
        this.logManager = new LogManager(this);
        this.alertManager = new AlertManager(this);
        this.punishmentHandler = new PunishmentHandler(this);
        this.featureLogger = new FeatureLogger(getDataFolder().toPath(), getLogger());

                EvidenceCorrelator correlator = new EvidenceCorrelator(
                configManager.minDistinctSystems(),
                configManager.minDistinctCategories(),
                configManager.minSustainMillis());
        this.confidenceEngine = new ConfidenceEngine(this, correlator);

                this.dataManager = new PlayerDataManager(this);
        this.checkManager = new CheckManager(this);
        this.checkManager.registerDefaults();
        this.behavioralEngine = new BehavioralEngine(this);

                PacketEvents.getAPI().init();
        PacketEvents.getAPI().getEventManager().registerListener(
                new WXPacketListener(this), PacketListenerPriority.NORMAL);

                getServer().getPluginManager().registerEvents(new PlayerConnectionListener(this), this);
        getServer().getServicesManager().register(WXApi.class, new WXApi(this), this, ServicePriority.Normal);
        WXCommand command = new WXCommand(this);
        PluginCommand wx = getCommand("wx");
        if (wx != null) {
            wx.setExecutor(command);
            wx.setTabCompleter(command);
        } else {
            getLogger().severe("Command 'wx' is missing from plugin.yml; commands are unavailable.");
        }

                                getServer().getScheduler().runTaskTimer(this, this::tickMainThread, 1L, 1L);
        getServer().getScheduler().runTaskTimer(this, this::samplePings, 20L, 20L);

                for (Player p : getServer().getOnlinePlayers()) {
            dataManager.create(p);
        }

        getLogger().info("WXAnticheat enabled. " + checkManager.all().size()
                + " checks registered. Enforcement="
                + (configManager.enforcementEnabled() ? "ON" : "OFF (alerts only)") + ".");
    }

    @Override
    public void onDisable() {
        if (dataManager != null) dataManager.clear();
        if (executor != null) executor.shutdown();
        if (entityCache != null) entityCache.clear();
        try {
            PacketEvents.getAPI().terminate();
        } catch (Throwable ignored) {
                    }
        getLogger().info("WXAnticheat disabled.");
    }

    private void tickMainThread() {
        entityCache.refresh();
        for (Player p : getServer().getOnlinePlayers()) {
            PlayerData data = dataManager.get(p);
            if (data != null) {
                try {
                    data.setBlockContext(BlockSampler.sample(p));
                    boolean verticalExempt = p.isGliding() || p.isRiptiding() || p.isInsideVehicle()
                            || p.hasPotionEffect(org.bukkit.potion.PotionEffectType.LEVITATION)
                            || p.hasPotionEffect(org.bukkit.potion.PotionEffectType.SLOW_FALLING)
                            || p.hasPotionEffect(org.bukkit.potion.PotionEffectType.JUMP_BOOST);
                    data.updateState(p.getGameMode(), p.isFlying(), p.isOp(), verticalExempt,
                            p.isHandRaised());
                } catch (Throwable ignored) {
                                    }
            }
        }
    }

    private void samplePings() {
        for (Player p : getServer().getOnlinePlayers()) {
            PlayerData data = dataManager.get(p);
            if (data != null) {
                try {
                    data.setPing(p.getPing());
                } catch (Throwable ignored) {
                                    }
            }
        }
    }

    public void reload() {
        configManager.reload();
        configManager.validate().forEach(problem -> getLogger().warning("Config: " + problem));
        confidenceEngine.setCorrelator(new EvidenceCorrelator(
                configManager.minDistinctSystems(),
                configManager.minDistinctCategories(),
                configManager.minSustainMillis()));
        checkManager.reloadConfig();
        logManager.setDebug(getConfig().getBoolean("debug", false));
    }

    public ConfigManager config() {
        return configManager;
    }

    public AsyncExecutor executor() {
        return executor;
    }

    public EntityLocationCache entityCache() {
        return entityCache;
    }

    public PredictionEngine predictionEngine() {
        return predictionEngine;
    }

    public EvidenceStore evidenceStore() {
        return evidenceStore;
    }

    public LogManager logManager() {
        return logManager;
    }

    public AlertManager alertManager() {
        return alertManager;
    }

    public PunishmentHandler punishmentHandler() {
        return punishmentHandler;
    }

    public ConfidenceEngine confidenceEngine() {
        return confidenceEngine;
    }

    public PlayerDataManager dataManager() {
        return dataManager;
    }

    public CheckManager checkManager() {
        return checkManager;
    }

    public BehavioralEngine behavioralEngine() {
        return behavioralEngine;
    }

    public FeatureLogger featureLogger() {
        return featureLogger;
    }
}
