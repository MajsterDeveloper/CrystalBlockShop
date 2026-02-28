package world.bentobox.crystalblockshop;

import org.bukkit.Bukkit;
import world.bentobox.bentobox.api.addons.Addon;
import world.bentobox.bentobox.api.commands.CompositeCommand;
import world.bentobox.crystalblockshop.commands.IsSklepCommand;
import world.bentobox.crystalblockshop.commands.SklepCommand;
import world.bentobox.crystalblockshop.hooks.EconomyHook;
import world.bentobox.crystalblockshop.shop.ShopService;
import world.bentobox.crystalblockshop.ui.ShopGui;

public class CrystalBlockShop extends Addon {

    private ShopGui shopGui;
    private EconomyHook economyHook;
    private ShopService shopService;

    @Override
    public void onEnable() {
        if (getPlugin() == null || !getPlugin().isEnabled()) {
            Bukkit.getLogger().severe("[CrystalBlockShop] BentoBox is not available or disabled!");
            setState(State.DISABLED);
            return;
        }

        saveDefaultConfig();

        this.economyHook = new EconomyHook();
        this.economyHook.hook();

        this.shopService = new ShopService(this);
        this.shopGui = new ShopGui(this);

        var commands = getPlugin().getCommandsManager();

        // ROOT /sklep
        new SklepCommand(this);
        log("Registered /sklep");

        // /is sklep (pod is/island)
        CompositeCommand isCmd = commands.getCommand("is");
        if (isCmd == null) isCmd = commands.getCommand("island");

        if (isCmd != null) {
            new IsSklepCommand(isCmd, this);
            log("Registered /" + isCmd.getLabel() + " sklep");
        } else {
            logError("Nie znaleziono root komendy 'is' ani 'island' w CommandsManager!");
        }

        log("CrystalBlockShop enabled!");
    }

    @Override
    public void onDisable() {
        shopGui = null;
        economyHook = null;
        shopService = null;
        log("CrystalBlockShop disabled!");
    }

    public ShopGui getShopGui() {
        return shopGui;
    }

    public EconomyHook getEconomyHook() {
        return economyHook;
    }

    public ShopService getShopService() {
        return shopService;
    }
}