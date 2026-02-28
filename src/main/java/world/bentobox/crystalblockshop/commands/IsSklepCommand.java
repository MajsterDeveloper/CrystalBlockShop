package world.bentobox.crystalblockshop.commands;

import org.eclipse.jdt.annotation.NonNull;
import world.bentobox.bentobox.api.commands.CompositeCommand;
import world.bentobox.bentobox.api.user.User;
import world.bentobox.crystalblockshop.CrystalBlockShopPlugin;

import java.util.List;

public class IsSklepCommand extends CompositeCommand {

    private final CrystalBlockShopPlugin plugin;

    public IsSklepCommand(@NonNull CompositeCommand parent, @NonNull CrystalBlockShopPlugin plugin) {
        super(parent, "sklep");
        this.plugin = plugin;
    }

    @Override
    public void setup() {
        setOnlyPlayer(true);
        setPermission("crystalblockshop.sklep");
        setDescription("Otwiera sklep");
        setParametersHelp("");
    }

    @Override
    public boolean execute(User user, String label, List<String> args) {
        if (plugin.getShopGui() == null) {
            user.sendMessage("§cSklep nie jest gotowy.");
            return true;
        }
        plugin.getShopGui().openMain(user.getPlayer());
        return true;
    }
}