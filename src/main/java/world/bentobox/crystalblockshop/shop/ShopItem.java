package world.bentobox.crystalblockshop.shop;

import org.bukkit.Material;

import java.util.List;

public record ShopItem(
        String id,
        Material material,
        int amount,
        String name,
        List<String> lore,
        long buyPrice,
        long sellPrice,
        int slot
) {}