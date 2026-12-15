package io.github.k3n0su.wxanticheat.packet;

public enum ActionType {
    START_SPRINTING,
    STOP_SPRINTING,
    START_SNEAKING,
    STOP_SNEAKING,
    START_USE_ITEM,
    RELEASE_USE_ITEM,
    START_FLYING_ELYTRA;

    public boolean isSprintTransition() {
        return this == START_SPRINTING || this == STOP_SPRINTING;
    }

    public boolean isUseTransition() {
        return this == START_USE_ITEM || this == RELEASE_USE_ITEM;
    }
}
