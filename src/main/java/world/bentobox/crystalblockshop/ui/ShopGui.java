package world.bentobox.crystalblockshop.ui;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import world.bentobox.crystalblockshop.CrystalBlockShopPlugin;
import world.bentobox.crystalblockshop.shop.ShopItem;
import world.bentobox.crystalblockshop.util.Text;

import java.util.*;

public class ShopGui implements Listener {

    private static final int SIZE = 54; // 6*9
    private static final int BACK_SLOT = 49;

    private final CrystalBlockShopPlugin plugin;

    // Trzymamy kontekst otwartego GUI per gracz
    private final Map<UUID, View> views = new HashMap<>();

    private record View(Type type, String categoryId) {
        enum Type { MAIN, CATEGORY }
    }

    public ShopGui(CrystalBlockShopPlugin plugin) {
        this.plugin = plugin;
    }

    public void openMain(Player player) {
        Component title = Text.component(plugin.getConfig().getString("shop.title", "&b&lSklep"));
        Inventory inv = Bukkit.createInventory(null, SIZE, title);

        Set<Integer> usedSlots = new HashSet<>();

        // static-buttons
        ConfigurationSection staticSec = plugin.getConfig().getConfigurationSection("shop.static-buttons");
        if (staticSec != null) {
            for (String key : staticSec.getKeys(false)) {
                String base = "shop.static-buttons." + key;

                if (!plugin.getConfig().getBoolean(base + ".enabled", false)) continue;

                int slot = resolveSlot(
                        plugin.getConfig().getInt(base + ".row", 1),
                        plugin.getConfig().getInt(base + ".col", 1)
                );
                if (!isValidSlot(slot, usedSlots, key)) continue;

                String name = plugin.getConfig().getString(base + ".name", key);
                String iconName = plugin.getConfig().getString(base + ".icon", "STONE");
                List<String> lore = plugin.getConfig().getStringList(base + ".lore");

                Material icon = Material.matchMaterial(iconName);
                if (icon == null) icon = Material.STONE;

                inv.setItem(slot, makeItem(icon, name, lore));
                usedSlots.add(slot);
            }
        }

        // categories
        ConfigurationSection cats = plugin.getConfig().getConfigurationSection("shop.categories");
        if (cats != null) {
            for (String id : cats.getKeys(false)) {
                String base = "shop.categories." + id;

                int slot = resolveSlot(
                        plugin.getConfig().getInt(base + ".row", 1),
                        plugin.getConfig().getInt(base + ".col", 1)
                );
                if (!isValidSlot(slot, usedSlots, id)) continue;

                String name = plugin.getConfig().getString(base + ".name", id);
                String iconName = plugin.getConfig().getString(base + ".icon", "STONE");
                List<String> lore = plugin.getConfig().getStringList(base + ".lore");

                Material icon = Material.matchMaterial(iconName);
                if (icon == null) icon = Material.STONE;

                inv.setItem(slot, makeItem(icon, name, lore));
                usedSlots.add(slot);
            }
        }

        views.put(player.getUniqueId(), new View(View.Type.MAIN, null));
        player.openInventory(inv);
    }

    public void openCategory(Player player, String categoryId) {
        Component title = Text.component("&b&lSklep &7» &f" + categoryId);
        Inventory inv = Bukkit.createInventory(null, SIZE, title);

        // items
        List<ShopItem> items = loadCategoryItems(categoryId);
        for (ShopItem item : items) {
            ItemStack stack = makeItem(item.material(), item.name(), mergeItemLore(item));
            stack.setAmount(Math.max(1, item.amount()));
            if (item.slot() >= 0 && item.slot() < SIZE) {
                inv.setItem(item.slot(), stack);
            }
        }

        // back
        inv.setItem(BACK_SLOT, makeItem(Material.BARRIER, "&cPowrót", List.of("&7Wróć do kategorii")));

        views.put(player.getUniqueId(), new View(View.Type.CATEGORY, categoryId));
        player.openInventory(inv);
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onClick(InventoryClickEvent e) {
        if (!(e.getWhoClicked() instanceof Player player)) return;

        View view = views.get(player.getUniqueId());
        if (view == null) return; // nie nasze

        e.setCancelled(true);

        int slot = e.getRawSlot();
        if (slot < 0 || slot >= SIZE) return;

        if (view.type() == View.Type.MAIN) {
            handleMainClick(player, slot);
            return;
        }

        if (view.type() == View.Type.CATEGORY) {
            if (slot == BACK_SLOT) {
                openMain(player);
                return;
            }
            handleCategoryClick(player, view.categoryId(), slot, e.isLeftClick(), e.isRightClick());
        }
    }

    @EventHandler
    public void onClose(InventoryCloseEvent e) {
        if (e.getPlayer() instanceof Player p) {
            // jak zamknie GUI, usuwamy kontekst
            // (jeśli chcesz “pamiętać” ostatnią kategorię, to tego nie kasuj)
            views.remove(p.getUniqueId());
        }
    }

    private void handleMainClick(Player player, int slot) {
        // static buttons: klik = info (na razie)
        if (isSlotFromSection("shop.static-buttons", slot)) {
            player.sendMessage("§7Funkcja wkrótce dostępna.");
            return;
        }

        // categories: znajdź po slocie i otwórz
        ConfigurationSection cats = plugin.getConfig().getConfigurationSection("shop.categories");
        if (cats == null) return;

        for (String id : cats.getKeys(false)) {
            String base = "shop.categories." + id;
            int s = resolveSlot(
                    plugin.getConfig().getInt(base + ".row", 1),
                    plugin.getConfig().getInt(base + ".col", 1)
            );
            if (s == slot) {
                openCategory(player, id);
                return;
            }
        }
    }

    private void handleCategoryClick(Player player, String categoryId, int slot, boolean left, boolean right) {
        List<ShopItem> items = loadCategoryItems(categoryId);
        for (ShopItem item : items) {
            if (item.slot() != slot) continue;

            if (left) plugin.getShopService().buy(player, item);
            else if (right) plugin.getShopService().sell(player, item);
            return;
        }
    }

    private boolean isSlotFromSection(String sectionPath, int slot) {
        ConfigurationSection sec = plugin.getConfig().getConfigurationSection(sectionPath);
        if (sec == null) return false;
        for (String key : sec.getKeys(false)) {
            String base = sectionPath + "." + key;
            if (!plugin.getConfig().getBoolean(base + ".enabled", false)) continue;
            int s = resolveSlot(
                    plugin.getConfig().getInt(base + ".row", 1),
                    plugin.getConfig().getInt(base + ".col", 1)
            );
            if (s == slot) return true;
        }
        return false;
    }

    private ItemStack makeItem(Material material, String name, List<String> lore) {
        ItemStack it = new ItemStack(material);
        ItemMeta meta = it.getItemMeta();
        meta.displayName(Text.component(name));
        if (lore != null && !lore.isEmpty()) meta.lore(Text.lore(lore));
        it.setItemMeta(meta);
        return it;
    }

    private List<String> mergeItemLore(ShopItem item) {
        List<String> lore = new ArrayList<>();
        if (item.lore() != null) lore.addAll(item.lore());
        lore.add("");
        lore.add("&aLPM: Kup &7za &e" + item.buyPrice());
        lore.add("&cPPM: Sprzedaj &7za &e" + item.sellPrice());
        return lore;
    }

    private List<ShopItem> loadCategoryItems(String categoryId) {
        String base = "shop.categories." + categoryId + ".items";
        ConfigurationSection sec = plugin.getConfig().getConfigurationSection(base);
        if (sec == null) return List.of();

        List<ShopItem> list = new ArrayList<>();

        for (String id : sec.getKeys(false)) {
            String path = base + "." + id;

            int row = plugin.getConfig().getInt(path + ".row", 1);
            int col = plugin.getConfig().getInt(path + ".col", 1);
            int slot = resolveSlot(row, col);
            if (slot < 0 || slot >= SIZE) {
                plugin.getLogger().warning("Item '" + categoryId + ":" + id + "' ma zły slot. Pomijam.");
                continue;
            }

            String materialName = plugin.getConfig().getString(path + ".material", "STONE");
            Material mat = Material.matchMaterial(materialName);
            if (mat == null) mat = Material.STONE;

            int amount = plugin.getConfig().getInt(path + ".amount", 1);
            String name = plugin.getConfig().getString(path + ".name", "&f" + id);
            List<String> lore = plugin.getConfig().getStringList(path + ".lore");

            long buy = plugin.getConfig().getLong(path + ".buy", 0);
            long sell = plugin.getConfig().getLong(path + ".sell", 0);

            list.add(new ShopItem(id, mat, amount, name, lore, buy, sell, slot));
        }

        return list;
    }

    private int resolveSlot(int row, int col) {
        if (row < 1 || row > 6 || col < 1 || col > 9) return -1;
        return ((row - 1) * 9) + (col - 1);
    }

    private boolean isValidSlot(int slot, Set<Integer> used, String id) {
        if (slot < 0 || slot >= SIZE) {
            plugin.getLogger().warning("Element '" + id + "' ma niepoprawny slot.");
            return false;
        }
        if (used.contains(slot)) {
            plugin.getLogger().warning("Slot konflikt dla '" + id + "' (już zajęty).");
            return false;
        }
        return true;
    }
}