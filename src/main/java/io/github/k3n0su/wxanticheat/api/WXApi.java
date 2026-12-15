package io.github.k3n0su.wxanticheat.api;

import io.github.k3n0su.wxanticheat.WXAnticheat;
import io.github.k3n0su.wxanticheat.confidence.EnforcementTier;
import io.github.k3n0su.wxanticheat.player.PlayerData;
import org.bukkit.entity.Player;

import java.util.UUID;

public final class WXApi {

    private final WXAnticheat plugin;

    public WXApi(WXAnticheat plugin) {
        this.plugin = plugin;
    }

    public double confidence(UUID playerId) {
        PlayerData data = plugin.dataManager().get(playerId);
        return data == null ? 0.0 : data.confidence().overall(System.currentTimeMillis());
    }

    public EnforcementTier tier(UUID playerId) {
        PlayerData data = plugin.dataManager().get(playerId);
        return data == null ? EnforcementTier.MONITORING : data.confidence().tier();
    }

    public int corroboratingSystems(UUID playerId) {
        PlayerData data = plugin.dataManager().get(playerId);
        return data == null ? 0 : data.confidence().contributingSystems().size();
    }

    public boolean isTracked(Player player) {
        return plugin.dataManager().get(player) != null;
    }
}
