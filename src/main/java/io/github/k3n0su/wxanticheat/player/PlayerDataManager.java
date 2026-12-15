package io.github.k3n0su.wxanticheat.player;

import io.github.k3n0su.wxanticheat.WXAnticheat;
import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class PlayerDataManager {

    private final WXAnticheat plugin;
    private final ConcurrentHashMap<UUID, PlayerData> data = new ConcurrentHashMap<>();

    public PlayerDataManager(WXAnticheat plugin) {
        this.plugin = plugin;
    }

    public PlayerData create(Player player) {
        PlayerData d = new PlayerData(plugin, player);
        data.put(player.getUniqueId(), d);
        return d;
    }

    public PlayerData get(UUID uuid) {
        return data.get(uuid);
    }

    public PlayerData get(Player player) {
        return player == null ? null : data.get(player.getUniqueId());
    }

    public void remove(UUID uuid) {
        PlayerData d = data.remove(uuid);
        if (d != null) {
            d.invalidate();
            plugin.punishmentHandler().reset(uuid);
        }
    }

    public Collection<PlayerData> all() {
        return data.values();
    }

    public int size() {
        return data.size();
    }

    public void clear() {
        data.values().forEach(PlayerData::invalidate);
        data.clear();
    }
}
