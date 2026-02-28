package world.bentobox.crystalblockshop.util;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;

import java.util.List;

public final class Text {

    private static final LegacyComponentSerializer LEGACY = LegacyComponentSerializer.legacyAmpersand();

    private Text() {}

    public static Component component(String legacyAmpersand) {
        if (legacyAmpersand == null) return Component.empty();
        return LEGACY.deserialize(legacyAmpersand);
    }

    public static List<Component> lore(List<String> legacyLines) {
        if (legacyLines == null) return List.of();
        return legacyLines.stream().map(Text::component).toList();
    }
}