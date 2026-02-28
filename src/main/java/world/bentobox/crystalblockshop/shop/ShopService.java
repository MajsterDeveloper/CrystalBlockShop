package world.bentobox.crystalblockshop.shop;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import world.bentobox.crystalblockshop.CrystalBlockShopPlugin;

public class ShopService {

    private final CrystalBlockShopPlugin plugin;

    public ShopService(CrystalBlockShopPlugin plugin) {
        this.plugin = plugin;
    }

    public boolean buy(Player player, ShopItem item) {
        if (item.buyPrice() <= 0) {
            player.sendMessage("§cTego przedmiotu nie da się kupić.");
            return false;
        }

        var eco = plugin.getEconomyHook();
        if (eco == null || !eco.isHooked()) {
            player.sendMessage("§cEkonomia nie jest podpięta.");
            return false;
        }

        long cash = eco.getCash(player.getUniqueId());
        if (cash < item.buyPrice()) {
            player.sendMessage("§cNie masz wystarczająco gotówki. §7Brakuje: §e" + (item.buyPrice() - cash));
            return false;
        }

        ItemStack stack = new ItemStack(item.material(), Math.max(1, item.amount()));
        if (player.getInventory().firstEmpty() == -1) {
            player.sendMessage("§cBrak miejsca w ekwipunku.");
            return false;
        }

        if (!eco.withdrawCash(player.getUniqueId(), item.buyPrice())) {
            player.sendMessage("§cNie udało się pobrać gotówki (spróbuj ponownie).");
            return false;
        }

        player.getInventory().addItem(stack);
        player.sendMessage("§aKupiono §f" + stack.getAmount() + "x §aza §e" + item.buyPrice());
        return true;
    }

    public boolean sell(Player player, ShopItem item) {
        if (item.sellPrice() <= 0) {
            player.sendMessage("§cTego przedmiotu nie da się sprzedać.");
            return false;
        }

        ItemStack toRemove = new ItemStack(item.material(), Math.max(1, item.amount()));
        if (!player.getInventory().containsAtLeast(toRemove, toRemove.getAmount())) {
            player.sendMessage("§cNie masz wymaganej ilości do sprzedaży.");
            return false;
        }

        player.getInventory().removeItem(toRemove);

        var eco = plugin.getEconomyHook();
        if (eco == null || !eco.isHooked()) {
            player.sendMessage("§cEkonomia nie jest podpięta.");
            return false;
        }

        eco.depositCash(player.getUniqueId(), item.sellPrice());
        player.sendMessage("§aSprzedano §f" + toRemove.getAmount() + "x §aza §e" + item.sellPrice());
        return true;
    }
}