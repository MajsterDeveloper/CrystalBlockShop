package world.bentobox.crystalblockshop;

import org.bukkit.Bukkit;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;
import world.bentobox.bentobox.BentoBox;
import world.bentobox.bentobox.api.commands.CompositeCommand;
import world.bentobox.crystalblockshop.bukkit.SklepBukkitCommand;
import world.bentobox.crystalblockshop.commands.IsSklepCommand;
import world.bentobox.crystalblockshop.hooks.EconomyHook;
import world.bentobox.crystalblockshop.shop.ShopService;
import world.bentobox.crystalblockshop.ui.ShopGui;

public class CrystalBlockShopPlugin extends JavaPlugin {

    private EconomyHook economyHook;
    private ShopService shopService;
    private ShopGui shopGui;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        // hooks/services
        this.economyHook = new EconomyHook();
        this.economyHook.hook();

        this.shopService = new ShopService(this);

        this.shopGui = new ShopGui(this);
        Bukkit.getPluginManager().registerEvents(shopGui, this);

        // /sklep (Bukkit)
        PluginCommand cmd = getCommand("sklep");
        if (cmd == null) {
            getLogger().severe("Brak komendy 'sklep' w plugin.yml!");
        } else {
            cmd.setExecutor(new SklepBukkitCommand(this));
        }

        // /is sklep (BentoBox) — rejestrujemy tick później, żeby mieć pewność że BentoBox wstał
        Bukkit.getScheduler().runTask(this, this::registerIsSubcommand);

        getLogger().info("CrystalBlockShop enabled! (/sklep, /is sklep)");
    }

    private void registerIsSubcommand() {
        if (Bukkit.getPluginManager().getPlugin("BentoBox") == null) {
            getLogger().severe("BentoBox nie jest zainstalowany!");
            return;
        }

        BentoBox bb = BentoBox.getInstance();
        if (bb == null || !bb.isEnabled()) {
            getLogger().severe("BentoBox jest niedostępny lub wyłączony!");
            return;
        }

        var commands = bb.getCommandsManager();
        CompositeCommand isCmd = commands.getCommand("is");
        if (isCmd == null) isCmd = commands.getCommand("island");

        if (isCmd != null) {
            new IsSklepCommand(isCmd, this);
            getLogger().info("Registered /" + isCmd.getLabel() + " sklep");
        } else {
            getLogger().severe("Nie znaleziono root komendy 'is' ani 'island' w CommandsManager!");
        }
    }

    public EconomyHook getEconomyHook() {
        return economyHook;
    }

    public ShopService getShopService() {
        return shopService;
    }

    public ShopGui getShopGui() {
        return shopGui;
    }
}