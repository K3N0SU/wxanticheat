package io.github.k3n0su.wxanticheat.packet;

import com.github.retrooper.packetevents.event.PacketListener;
import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.protocol.world.Location;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientEntityAction;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientInteractEntity;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientPlayerDigging;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientPlayerFlying;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientPong;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerPing;
import io.github.k3n0su.wxanticheat.WXAnticheat;
import io.github.k3n0su.wxanticheat.player.PlayerData;
import org.bukkit.entity.Player;

public final class WXPacketListener implements PacketListener {

    private final WXAnticheat plugin;

    public WXPacketListener(WXAnticheat plugin) {
        this.plugin = plugin;
    }

    @Override
    public void onPacketReceive(PacketReceiveEvent event) {
        if (!(event.getPlayer() instanceof Player player)) return;
        PlayerData data = plugin.dataManager().get(player.getUniqueId());
        if (data == null) return;

        if (!(event.getPacketType() instanceof PacketType.Play.Client type)) return;

        long now = System.currentTimeMillis();
        try {
            handle(event, data, type, now);
        } catch (Throwable t) {
            plugin.logManager().debug("packet decode error (" + type + "): " + t);
        }
    }

    private void handle(PacketReceiveEvent event, PlayerData data, PacketType.Play.Client type, long now) {
        if (type == PacketType.Play.Client.PLAYER_POSITION
                || type == PacketType.Play.Client.PLAYER_POSITION_AND_ROTATION
                || type == PacketType.Play.Client.PLAYER_ROTATION
                || type == PacketType.Play.Client.PLAYER_FLYING) {

            WrapperPlayClientPlayerFlying w = new WrapperPlayClientPlayerFlying(event);
            boolean hasPos = w.hasPositionChanged();
            boolean hasRot = w.hasRotationChanged();
            boolean onGround = w.isOnGround();
            Location loc = w.getLocation();
            double x = loc.getX();
            double y = loc.getY();
            double z = loc.getZ();
            float yaw = loc.getYaw();
            float pitch = loc.getPitch();
            data.submit(() -> data.processFlying(hasPos, x, y, z, hasRot, yaw, pitch, onGround, now));

            int txId = data.network().nextSendId(now);
            if (txId != Integer.MIN_VALUE) {
                event.getUser().sendPacket(new WrapperPlayServerPing(txId));
            }

        } else if (type == PacketType.Play.Client.PONG) {
            int id = new WrapperPlayClientPong(event).getId();
            if (data.network().resolve(id, now)) {
                event.setCancelled(true);
            }

        } else if (type == PacketType.Play.Client.INTERACT_ENTITY) {
            WrapperPlayClientInteractEntity w = new WrapperPlayClientInteractEntity(event);
            if (w.getAction() == WrapperPlayClientInteractEntity.InteractAction.ATTACK) {
                int targetId = w.getEntityId();
                data.submit(() -> data.processAttack(targetId, now));
            }

        } else if (type == PacketType.Play.Client.ANIMATION) {
            data.submit(() -> data.processSwing(now));

        } else if (type == PacketType.Play.Client.ENTITY_ACTION) {
            WrapperPlayClientEntityAction w = new WrapperPlayClientEntityAction(event);
            ActionType mapped = mapEntityAction(w.getAction());
            if (mapped != null) {
                data.submit(() -> data.processAction(mapped, now));
            }

        } else if (type == PacketType.Play.Client.USE_ITEM) {
            data.submit(() -> data.processAction(ActionType.START_USE_ITEM, now));

        } else if (type == PacketType.Play.Client.PLAYER_DIGGING) {
            WrapperPlayClientPlayerDigging w = new WrapperPlayClientPlayerDigging(event);
            if (w.getAction() == com.github.retrooper.packetevents.protocol.player.DiggingAction.RELEASE_USE_ITEM) {
                data.submit(() -> data.processAction(ActionType.RELEASE_USE_ITEM, now));
            }
        }
    }

    private ActionType mapEntityAction(WrapperPlayClientEntityAction.Action action) {
        return switch (action) {
            case START_SPRINTING -> ActionType.START_SPRINTING;
            case STOP_SPRINTING -> ActionType.STOP_SPRINTING;
            case START_SNEAKING -> ActionType.START_SNEAKING;
            case STOP_SNEAKING -> ActionType.STOP_SNEAKING;
            case START_FLYING_WITH_ELYTRA -> ActionType.START_FLYING_ELYTRA;
            default -> null;
        };
    }
}
