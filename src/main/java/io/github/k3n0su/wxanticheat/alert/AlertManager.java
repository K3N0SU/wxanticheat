package io.github.k3n0su.wxanticheat.alert;

import io.github.k3n0su.wxanticheat.WXAnticheat;
import io.github.k3n0su.wxanticheat.confidence.EnforcementTier;
import io.github.k3n0su.wxanticheat.confidence.Violation;
import io.github.k3n0su.wxanticheat.player.PlayerData;
import io.github.k3n0su.wxanticheat.util.Text;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class AlertManager {

    public static final String ALERT_PERMISSION = "wxac.alerts";

    private final WXAnticheat plugin;
    private final Set<UUID> alertViewers = ConcurrentHashMap.newKeySet();
    private volatile boolean consoleViewing;
    private final java.util.Map<String, Long> lastAlert = new ConcurrentHashMap<>();

    public AlertManager(WXAnticheat plugin) {
        this.plugin = plugin;
    }

    public void setViewing(UUID staff, boolean viewing) {
        if (viewing) alertViewers.add(staff);
        else alertViewers.remove(staff);
    }

    public boolean isViewing(UUID staff) {
        return alertViewers.contains(staff);
    }

    public void setConsoleViewing(boolean viewing) {
        this.consoleViewing = viewing;
    }

    public boolean isConsoleViewing() {
        return consoleViewing;
    }

    public void handleQuit(UUID staff) {
        alertViewers.remove(staff);
    }

    public void sendFlagAlert(PlayerData data, Violation v, double overall, EnforcementTier tier, int distinctSystems) {
        long now = System.currentTimeMillis();
        String key = data.uuid() + "|" + v.check().name();
        Long last = lastAlert.get(key);
        if (last != null && now - last < plugin.config().alertThrottleMs()) {
            return;
        }
        lastAlert.put(key, now);

        String prefix = plugin.config().prefix();
        String msg = String.format(
                "%s&f%s &7failed &c%s &7(conf &e%.1f%% &7%s&7, &b%d&7 systems) &8» &7%s",
                prefix, data.name(), v.check().displayName(), overall, tier.label(), distinctSystems, v.detail());
        dispatch(msg);
    }

    public void sendEscalation(PlayerData data, EnforcementTier from, EnforcementTier to,
                               double overall, int distinctSystems) {
        String prefix = plugin.config().prefix();
        String msg = String.format(
                "%s&6&l%s &7escalated &8[%s &7→ &c%s&8] &7conf &e%.1f%% &8| &b%d&7 corroborating systems",
                prefix, data.name(), from.label(), to.label(), overall, distinctSystems);
        dispatch(msg);
    }

    private void dispatch(String legacyMessage) {
        Bukkit.getScheduler().runTask(plugin, () -> {
            var component = Text.color(legacyMessage);
            for (UUID id : alertViewers) {
                Player p = Bukkit.getPlayer(id);
                if (p != null && p.isOnline() && p.hasPermission(ALERT_PERMISSION)) {
                    p.sendMessage(component);
                }
            }
            if (consoleViewing) {
                plugin.getServer().getConsoleSender().sendMessage(component);
            }
        });
    }
}
