package world.bentobox.crystalblockshop.hooks;

import org.bukkit.Bukkit;
import org.bukkit.plugin.RegisteredServiceProvider;
import world.bentobox.crystalblockeconomy.api.EconomyApi;
import world.bentobox.crystalblockeconomy.economy.AccountType;

import java.util.UUID;

public class EconomyHook {

    private volatile EconomyApi api;

    public void hook() {
        RegisteredServiceProvider<EconomyApi> rsp =
                Bukkit.getServicesManager().getRegistration(EconomyApi.class);
        this.api = (rsp != null) ? rsp.getProvider() : null;
    }

    public boolean isHooked() {
        return api != null;
    }

    public long getCash(UUID player) {
        EconomyApi a = api;
        if (a == null) return 0L;
        return a.getBalance(player, AccountType.CASH);
    }

    public boolean withdrawCash(UUID player, long amount) {
        if (amount <= 0) return true;
        EconomyApi a = api;
        if (a == null) return false;
        return a.withdraw(player, AccountType.CASH, amount);
    }

    public boolean depositCash(UUID player, long amount) {
        if (amount <= 0) return true;
        EconomyApi a = api;
        if (a == null) return false;
        a.deposit(player, AccountType.CASH, amount);
        return true;
    }
}