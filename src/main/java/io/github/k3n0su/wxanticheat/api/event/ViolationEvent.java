package io.github.k3n0su.wxanticheat.api.event;

import io.github.k3n0su.wxanticheat.confidence.EnforcementTier;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public final class ViolationEvent extends Event {

    private static final HandlerList HANDLERS = new HandlerList();

    private final UUID playerId;
    private final Player player;
    private final EnforcementTier previousTier;
    private final EnforcementTier newTier;
    private final double confidence;
    private final int distinctSystems;

    public ViolationEvent(UUID playerId, Player player, EnforcementTier previousTier,
                          EnforcementTier newTier, double confidence, int distinctSystems) {
        this.playerId = playerId;
        this.player = player;
        this.previousTier = previousTier;
        this.newTier = newTier;
        this.confidence = confidence;
        this.distinctSystems = distinctSystems;
    }

    public UUID getPlayerId() {
        return playerId;
    }

    public Player getPlayer() {
        return player;
    }

    public EnforcementTier getPreviousTier() {
        return previousTier;
    }

    public EnforcementTier getNewTier() {
        return newTier;
    }

    public double getConfidence() {
        return confidence;
    }

    public int getDistinctSystems() {
        return distinctSystems;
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
