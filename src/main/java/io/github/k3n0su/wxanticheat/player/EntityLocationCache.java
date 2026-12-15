package io.github.k3n0su.wxanticheat.player;

import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.util.BoundingBox;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class EntityLocationCache {

    public record Box(UUID world, double minX, double minY, double minZ,
                      double maxX, double maxY, double maxZ, long time) {

        public double distanceTo(double px, double py, double pz) {
            double dx = Math.max(Math.max(minX - px, 0.0), px - maxX);
            double dy = Math.max(Math.max(minY - py, 0.0), py - maxY);
            double dz = Math.max(Math.max(minZ - pz, 0.0), pz - maxZ);
            return Math.sqrt(dx * dx + dy * dy + dz * dz);
        }

        public double centerX() {
            return (minX + maxX) / 2.0;
        }

        public double centerY() {
            return (minY + maxY) / 2.0;
        }

        public double centerZ() {
            return (minZ + maxZ) / 2.0;
        }
    }

    private final ConcurrentHashMap<Integer, Box> boxes = new ConcurrentHashMap<>();

    public void refresh() {
        long now = System.currentTimeMillis();
        boxes.clear();
        for (World world : Bukkit.getWorlds()) {
            UUID wid = world.getUID();
            for (Player p : world.getPlayers()) {
                store(wid, p, now);
            }
            for (LivingEntity e : world.getLivingEntities()) {
                if (!(e instanceof Player)) {
                    store(wid, e, now);
                }
            }
        }
    }

    private void store(UUID wid, Entity e, long now) {
        BoundingBox bb = e.getBoundingBox();
        boxes.put(e.getEntityId(), new Box(wid,
                bb.getMinX(), bb.getMinY(), bb.getMinZ(),
                bb.getMaxX(), bb.getMaxY(), bb.getMaxZ(), now));
    }

    public Box get(int entityId) {
        return boxes.get(entityId);
    }

    public void clear() {
        boxes.clear();
    }
}
