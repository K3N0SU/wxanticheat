package io.github.k3n0su.wxanticheat.physics.collision;

public record BlockContext(
        boolean solidBelow,
        boolean liquidBelow,
        boolean inLiquid,
        boolean climbable,
        boolean adjacentWall,
        boolean inWeb,
        boolean slipperyBelow,
        boolean supported,
        long time) {

    public static final BlockContext UNKNOWN =
            new BlockContext(false, false, false, false, false, false, false, false, 0L);

    public boolean onLiquidSurface() {
        return liquidBelow && !solidBelow;
    }
}
