package world.bentobox.crystalblockshop.bukkit;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import world.bentobox.crystalblockshop.CrystalBlockShopPlugin;

public class SklepBukkitCommand implements CommandExecutor {

    private final CrystalBlockShopPlugin plugin;

    public SklepBukkitCommand(CrystalBlockShopPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

        if (!(sender instanceof Player p)) {
            sender.sendMessage("§cTa komenda jest tylko dla gracza.");
            return true;
        }

        if (plugin.getShopGui() == null) {
            sender.sendMessage("§cSklep nie jest jeszcze gotowy.");
            return true;
        }

        plugin.getShopGui().openMain(p);
        return true;
    }
}