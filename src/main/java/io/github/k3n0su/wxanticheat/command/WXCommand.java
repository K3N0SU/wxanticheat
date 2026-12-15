package io.github.k3n0su.wxanticheat.command;

import io.github.k3n0su.wxanticheat.WXAnticheat;
import io.github.k3n0su.wxanticheat.check.Category;
import io.github.k3n0su.wxanticheat.check.Check;
import io.github.k3n0su.wxanticheat.confidence.ConfidenceState;
import io.github.k3n0su.wxanticheat.confidence.Violation;
import io.github.k3n0su.wxanticheat.evidence.EvidenceBundle;
import io.github.k3n0su.wxanticheat.evidence.ReplaySession;
import io.github.k3n0su.wxanticheat.player.PlayerData;
import io.github.k3n0su.wxanticheat.util.Text;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public final class WXCommand implements CommandExecutor, TabCompleter {

    private static final String ADMIN = "wxac.admin";
    private static final String ALERTS = "wxac.alerts";

    private final WXAnticheat plugin;

    public WXCommand(WXAnticheat plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command,
                             @NotNull String label, @NotNull String[] args) {
        if (args.length == 0) {
            help(sender);
            return true;
        }
        String sub = args[0].toLowerCase(Locale.ROOT);
        switch (sub) {
            case "alerts" -> handleAlerts(sender);
            case "verbose" -> handleVerbose(sender, args);
            case "profile" -> handleProfile(sender, args);
            case "replay" -> handleReplay(sender, args);
            case "check" -> handleCheck(sender, args);
            case "reload" -> handleReload(sender);
            case "debug" -> handleDebug(sender);
            default -> help(sender);
        }
        return true;
    }

    private void handleAlerts(CommandSender sender) {
                if (!(sender instanceof Player player)) {
            boolean now = !plugin.alertManager().isConsoleViewing();
            plugin.alertManager().setConsoleViewing(now);
            msg(sender, "&7Console alerts " + (now ? "&aenabled" : "&cdisabled") + "&7.");
            return;
        }
        if (!player.hasPermission(ALERTS)) {
            msg(sender, plugin.config().message("no-permission", "&cYou do not have permission."));
            return;
        }
        boolean now = !plugin.alertManager().isViewing(player.getUniqueId());
        plugin.alertManager().setViewing(player.getUniqueId(), now);
        msg(sender, "&7Alerts " + (now ? "&aenabled" : "&cdisabled") + "&7.");
    }

    private void handleVerbose(CommandSender sender, String[] args) {
        if (!requireAdmin(sender)) return;
        if (!(sender instanceof Player player)) {
            msg(sender, "&cOnly players can use verbose mode.");
            return;
        }
        if (args.length >= 2 && args[1].equalsIgnoreCase("off")) {
            plugin.logManager().unwatch(player.getUniqueId());
            msg(sender, "&7Verbose watching cleared.");
            return;
        }
        if (args.length < 2) {
            msg(sender, "&cUsage: /wx verbose <player|off>");
            return;
        }
        Player target = Bukkit.getPlayerExact(args[1]);
        if (target == null) {
            msg(sender, "&cPlayer not found.");
            return;
        }
        plugin.logManager().watch(player.getUniqueId(), target.getUniqueId());
        msg(sender, "&7Now watching &f" + target.getName() + "&7 in verbose.");
    }

    private void handleProfile(CommandSender sender, String[] args) {
        if (!requireAdmin(sender)) return;
        if (args.length < 2) {
            msg(sender, "&cUsage: /wx profile <player>");
            return;
        }
        Player target = Bukkit.getPlayerExact(args[1]);
        PlayerData data = target == null ? null : plugin.dataManager().get(target);
        if (data == null) {
            msg(sender, "&cNo data for that player.");
            return;
        }
        long now = System.currentTimeMillis();
        ConfidenceState c = data.confidence();
        msg(sender, "&8&m----- &r&cWX Profile&8: &f" + data.name() + " &8&m-----");
        msg(sender, String.format("&7Overall confidence: &e%.1f%% &8(&7%s&8)",
                c.overall(now), c.tier().label()));
        msg(sender, String.format("&7  Combat &f%.1f &8| &7Movement &f%.1f &8| &7Behavioral &f%.1f",
                c.categoryScore(Category.COMBAT, now),
                c.categoryScore(Category.MOVEMENT, now),
                c.categoryScore(Category.BEHAVIORAL, now)));
        msg(sender, "&7Corroborating systems: &b" + c.contributingSystems().size()
                + " &8| &7Ping: &f" + data.latency().ping() + "ms");
        msg(sender, "&7Recent violations:");
        List<Violation> history = new ArrayList<>(c.history());
        int start = Math.max(0, history.size() - 8);
        for (int i = history.size() - 1; i >= start; i--) {
            Violation v = history.get(i);
            msg(sender, String.format("  &8• &c%s &7sev=%.2f &8» &7%s",
                    v.check().displayName(), v.severity(), v.detail()));
        }
        if (history.isEmpty()) msg(sender, "  &8(none)");
    }

    private void handleReplay(CommandSender sender, String[] args) {
        if (!requireAdmin(sender)) return;
        if (args.length >= 2 && args[1].equalsIgnoreCase("list")) {
            List<String> ids = plugin.evidenceStore().list(15);
            msg(sender, "&7Recent evidence (" + ids.size() + "):");
            for (String id : ids) msg(sender, "  &8• &f" + id);
            if (ids.isEmpty()) msg(sender, "  &8(none captured yet)");
            return;
        }
        if (args.length >= 3 && args[1].equalsIgnoreCase("view")) {
            String id = args[2];
            EvidenceBundle bundle = plugin.evidenceStore().loadBundle(id);
            if (bundle == null) {
                msg(sender, "&cEvidence not found: &f" + id
                        + " &7(use &f/wx replay list&7 to see valid ids)");
                return;
            }
            msg(sender, "&8&m----- &r&cReplay&8: &f" + bundle.playerName()
                    + " &8(" + bundle.triggerCheck() + ") &8&m-----");
            for (String line : ReplaySession.renderTimeline(bundle, 25)) {
                msg(sender, "&7" + line);
            }
            return;
        }
        msg(sender, "&cUsage: /wx replay <list|view <id>>");
    }

    private void handleCheck(CommandSender sender, String[] args) {
        if (!requireAdmin(sender)) return;
        if (args.length >= 2 && args[1].equalsIgnoreCase("list")) {
            msg(sender, "&7Checks (&aenabled&7/&cdisabled&7):");
            String list = plugin.checkManager().all().stream()
                    .sorted((a, b) -> a.type().displayName().compareTo(b.type().displayName()))
                    .map(ch -> (ch.enabled() ? "&a" : "&c") + ch.type().displayName())
                    .collect(Collectors.joining("&7, "));
            msg(sender, "  " + list);
            return;
        }
        if (args.length >= 3 && (args[1].equalsIgnoreCase("enable") || args[1].equalsIgnoreCase("disable"))) {
            Check check = plugin.checkManager().byName(args[2]);
            if (check == null) {
                msg(sender, "&cUnknown check: " + args[2]);
                return;
            }
            boolean enable = args[1].equalsIgnoreCase("enable");
            check.setEnabled(enable);
            msg(sender, "&7Check &f" + check.type().displayName() + "&7 "
                    + (enable ? "&aenabled" : "&cdisabled") + "&7 (runtime only; edit checks.yml to persist).");
            return;
        }
        msg(sender, "&cUsage: /wx check <list|enable <name>|disable <name>>");
    }

    private void handleReload(CommandSender sender) {
        if (!requireAdmin(sender)) return;
        plugin.reload();
        msg(sender, plugin.config().message("reloaded", "&aConfiguration reloaded."));
    }

    private void handleDebug(CommandSender sender) {
        if (!requireAdmin(sender)) return;
        var ex = plugin.executor();
        msg(sender, "&8&m----- &r&cWX Debug&8 &8&m-----");
        msg(sender, "&7Tracked players: &f" + plugin.dataManager().size());
        msg(sender, "&7Worker queue depth: &f" + ex.queueDepth()
                + " &8| &7submitted &f" + ex.submitted() + " &8| &7completed &f" + ex.completed()
                + " &8| &7rejected &f" + ex.rejected());
        msg(sender, "&7Checks registered: &f" + plugin.checkManager().all().size());
        msg(sender, "&7Enforcement: " + (plugin.config().enforcementEnabled() ? "&cON" : "&aOFF (alerts only)"));
        msg(sender, "&7Behavioral model: &f" + plugin.behavioralEngine().model().name());
    }

    private void help(CommandSender sender) {
        msg(sender, "&8&m----- &r&cWXAnticheat&8 &8&m-----");
        msg(sender, "&c/wx alerts &8- &7toggle staff alerts");
        msg(sender, "&c/wx verbose <player|off> &8- &7watch detailed flags");
        msg(sender, "&c/wx profile <player> &8- &7confidence + violations");
        msg(sender, "&c/wx replay <list|view <id>> &8- &7review evidence");
        msg(sender, "&c/wx check <list|enable|disable> &8- &7manage checks");
        msg(sender, "&c/wx reload &8- &7reload config");
        msg(sender, "&c/wx debug &8- &7performance metrics");
    }

    private boolean requireAdmin(CommandSender sender) {
        if (!sender.hasPermission(ADMIN)) {
            msg(sender, plugin.config().message("no-permission", "&cYou do not have permission."));
            return false;
        }
        return true;
    }

    private void msg(CommandSender sender, String legacy) {
        sender.sendMessage(Text.color(legacy));
    }

    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command,
                                       @NotNull String alias, @NotNull String[] args) {
        if (args.length == 1) {
            return filter(List.of("alerts", "verbose", "profile", "replay", "check", "reload", "debug"), args[0]);
        }
        String sub = args[0].toLowerCase(Locale.ROOT);
        if (args.length == 2) {
            switch (sub) {
                case "verbose", "profile" -> {
                    List<String> names = Bukkit.getOnlinePlayers().stream()
                            .map(Player::getName).collect(Collectors.toList());
                    if (sub.equals("verbose")) names.add("off");
                    return filter(names, args[1]);
                }
                case "replay" -> {
                    return filter(List.of("list", "view"), args[1]);
                }
                case "check" -> {
                    return filter(List.of("list", "enable", "disable"), args[1]);
                }
                default -> {
                    return List.of();
                }
            }
        }
        if (args.length == 3) {
            if (sub.equals("check") && (args[1].equalsIgnoreCase("enable") || args[1].equalsIgnoreCase("disable"))) {
                return filter(plugin.checkManager().all().stream()
                        .map(c -> c.type().displayName()).collect(Collectors.toList()), args[2]);
            }
            if (sub.equals("replay") && args[1].equalsIgnoreCase("view")) {
                return filter(plugin.evidenceStore().list(15), args[2]);
            }
        }
        return List.of();
    }

    private List<String> filter(List<String> options, String prefix) {
        String p = prefix.toLowerCase(Locale.ROOT);
        return options.stream().filter(o -> o.toLowerCase(Locale.ROOT).startsWith(p)).collect(Collectors.toList());
    }
}
