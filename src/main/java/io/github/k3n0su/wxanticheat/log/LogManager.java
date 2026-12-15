package io.github.k3n0su.wxanticheat.log;

import io.github.k3n0su.wxanticheat.WXAnticheat;
import io.github.k3n0su.wxanticheat.confidence.Violation;
import io.github.k3n0su.wxanticheat.player.PlayerData;
import io.github.k3n0su.wxanticheat.util.Text;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class LogManager {

    private final WXAnticheat plugin;
    private final Map<UUID, UUID> verboseWatchers = new ConcurrentHashMap<>();
    private volatile boolean debug;

    public LogManager(WXAnticheat plugin) {
        this.plugin = plugin;
        this.debug = plugin.getConfig().getBoolean("debug", false);
    }

    public void setDebug(boolean debug) {
        this.debug = debug;
    }

    public boolean debug() {
        return debug;
    }

    public void debug(String message) {
        if (debug) {
            plugin.getLogger().info("[DEBUG] " + message);
        }
    }

    public void watch(UUID observer, UUID target) {
        verboseWatchers.put(observer, target);
    }

    public void unwatch(UUID observer) {
        verboseWatchers.remove(observer);
    }

    public UUID watchedBy(UUID observer) {
        return verboseWatchers.get(observer);
    }

    public void onFlag(PlayerData data, Violation v, double overall) {
        if (verboseWatchers.isEmpty()) return;
        UUID target = data.uuid();
        String line = String.format("&7[verbose] &f%s &8» &e%s &7sev=%.2f conf=%.1f &8| &7%s",
                data.name(), v.check().displayName(), v.severity(), overall, v.detail());
        Bukkit.getScheduler().runTask(plugin, () -> {
            for (Map.Entry<UUID, UUID> e : verboseWatchers.entrySet()) {
                if (!e.getValue().equals(target)) continue;
                Player obs = Bukkit.getPlayer(e.getKey());
                if (obs != null && obs.isOnline()) {
                    obs.sendMessage(Text.color(line));
                }
            }
        });
    }
}
