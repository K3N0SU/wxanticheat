package io.github.k3n0su.wxanticheat.physics.collision;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;

public final class BlockSampler {

    private BlockSampler() {
    }

    public static BlockContext sample(Player player) {
        Location loc = player.getLocation();
        World world = loc.getWorld();
        if (world == null) return BlockContext.UNKNOWN;

        int x = loc.getBlockX();
        int y = loc.getBlockY();
        int z = loc.getBlockZ();
        if (!world.isChunkLoaded(x >> 4, z >> 4)) return BlockContext.UNKNOWN;

        Block below = world.getBlockAt(x, y - 1, z);
        Block feet = world.getBlockAt(x, y, z);
        Block head = world.getBlockAt(x, y + 1, z);

        boolean solidBelow = below.getType().isSolid();
        boolean liquidBelow = below.isLiquid();
        boolean slipperyBelow = isSlippery(below.getType());
        boolean inLiquid = feet.isLiquid() || head.isLiquid();
        boolean climbable = isClimbable(feet.getType()) || isClimbable(head.getType());
        boolean inWeb = isWeb(feet.getType()) || isWeb(head.getType());

        boolean wall = isSolid(world, x + 1, y, z) || isSolid(world, x - 1, y, z)
                || isSolid(world, x, y, z + 1) || isSolid(world, x, y, z - 1)
                || isSolid(world, x + 1, y + 1, z) || isSolid(world, x - 1, y + 1, z)
                || isSolid(world, x, y + 1, z + 1) || isSolid(world, x, y + 1, z - 1);

        boolean supported = supportedUnderHitbox(world, loc.getX(), loc.getY(), loc.getZ());

        return new BlockContext(solidBelow, liquidBelow, inLiquid, climbable, wall, inWeb,
                slipperyBelow, supported, System.currentTimeMillis());
    }

    private static boolean supportedUnderHitbox(World world, double px, double py, double pz) {
        int checkY = (int) Math.floor(py - 0.02);
        double r = 0.31;
        double[][] corners = {{px - r, pz - r}, {px - r, pz + r}, {px + r, pz - r}, {px + r, pz + r}};
        for (double[] c : corners) {
            Material m = world.getBlockAt((int) Math.floor(c[0]), checkY, (int) Math.floor(c[1])).getType();
            if (m.isSolid()) return true;
        }
        return false;
    }

    private static boolean isSlippery(Material m) {
        return m == Material.ICE || m == Material.PACKED_ICE
                || m == Material.BLUE_ICE || m == Material.FROSTED_ICE;
    }

    private static boolean isSolid(World world, int x, int y, int z) {
        return world.getBlockAt(x, y, z).getType().isSolid();
    }

    private static boolean isClimbable(Material m) {
        return switch (m) {
            case LADDER, VINE, SCAFFOLDING, WEEPING_VINES, WEEPING_VINES_PLANT,
                 TWISTING_VINES, TWISTING_VINES_PLANT -> true;
            default -> false;
        };
    }

    private static boolean isWeb(Material m) {
        return m == Material.COBWEB || m == Material.POWDER_SNOW;
    }
}
