package io.github.k3n0su.wxanticheat.confidence;

import io.github.k3n0su.wxanticheat.WXAnticheat;
import io.github.k3n0su.wxanticheat.player.PlayerData;
import org.bukkit.Bukkit;

import java.util.List;

public final class PunishmentHandler {

    private final WXAnticheat plugin;
    private final java.util.Set<java.util.UUID> alreadyPunished = java.util.concurrent.ConcurrentHashMap.newKeySet();

    public PunishmentHandler(WXAnticheat plugin) {
        this.plugin = plugin;
    }

    public boolean enabled() {
        return plugin.config().enforcementEnabled();
    }

    public boolean tryPunish(PlayerData data, double overall, EvidenceCorrelator correlator, long now) {
        if (!enabled()) return false;
        if (plugin.config().punishOnce() && alreadyPunished.contains(data.uuid())) return false;
        if (overall < plugin.config().punishAtConfidence()) return false;
        if (plugin.config().requireCorrelation() && !correlator.allowsEnforcement(data.confidence(), now)) {
            return false;
        }

        alreadyPunished.add(data.uuid());
        List<String> commands = plugin.config().punishmentCommands();
        String name = data.name();
        String uuid = data.uuid().toString();
        String conf = String.format("%.1f", overall);
        int systems = correlator.distinctSystems(data.confidence());

        Bukkit.getScheduler().runTask(plugin, () -> {
            for (String raw : commands) {
                String cmd = raw.replace("%player%", name)
                        .replace("%confidence%", conf)
                        .replace("%uuid%", uuid);
                Bukkit.dispatchCommand(Bukkit.getConsoleSender(), cmd);
            }
            if (plugin.config().broadcastOnPunish()) {
                String msg = plugin.config().broadcastMessage()
                        .replace("%player%", name)
                        .replace("%confidence%", conf)
                        .replace("%uuid%", uuid);
                var component = io.github.k3n0su.wxanticheat.util.Text.color(msg);
                Bukkit.getOnlinePlayers().forEach(p -> {
                    if (p.hasPermission(io.github.k3n0su.wxanticheat.alert.AlertManager.ALERT_PERMISSION)) {
                        p.sendMessage(component);
                    }
                });
            }
            plugin.getLogger().warning("Enforcement executed against " + name
                    + " (confidence " + conf + "%, " + systems + " systems).");
        });
        return true;
    }

    public void reset(java.util.UUID playerId) {
        alreadyPunished.remove(playerId);
    }
}
