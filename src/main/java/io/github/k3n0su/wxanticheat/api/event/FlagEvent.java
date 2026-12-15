package io.github.k3n0su.wxanticheat.api.event;

import io.github.k3n0su.wxanticheat.check.CheckType;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public final class FlagEvent extends Event {

    private static final HandlerList HANDLERS = new HandlerList();

    private final UUID playerId;
    private final Player player;
    private final CheckType check;
    private final double severity;
    private final double overallConfidence;
    private final String detail;

    public FlagEvent(UUID playerId, Player player, CheckType check, double severity,
                     double overallConfidence, String detail) {
        this.playerId = playerId;
        this.player = player;
        this.check = check;
        this.severity = severity;
        this.overallConfidence = overallConfidence;
        this.detail = detail;
    }

    public UUID getPlayerId() {
        return playerId;
    }

    public Player getPlayer() {
        return player;
    }

    public CheckType getCheck() {
        return check;
    }

    public double getSeverity() {
        return severity;
    }

    public double getOverallConfidence() {
        return overallConfidence;
    }

    public String getDetail() {
        return detail;
    }

    @NotNull
    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
}
