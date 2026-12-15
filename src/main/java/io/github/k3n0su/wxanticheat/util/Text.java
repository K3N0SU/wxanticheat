package io.github.k3n0su.wxanticheat.util;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;

public final class Text {

    private static final LegacyComponentSerializer LEGACY = LegacyComponentSerializer.legacyAmpersand();

    private Text() {
    }

    public static Component color(String legacy) {
        return LEGACY.deserialize(legacy == null ? "" : legacy);
    }
}
