package io.github.AppaYip.appasUsefulThings;

import com.google.common.base.Preconditions;
import io.github.AppaYip.appasUsefulThings.betterPowerTools.BetterPowerTools;
import io.github.AppaYip.appasUsefulThings.cooldownManager.CooldownManager;
import io.github.AppaYip.appasUsefulThings.guiManager.GuiManager;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

public final class AppasUsefulThings {
    @NotNull private final JavaPlugin plugin;

    private CooldownManager cooldownManager;
    private GuiManager guiManager;
    private BetterPowerTools betterPowerTools;

    public AppasUsefulThings(@NotNull JavaPlugin plugin) {
        Preconditions.checkNotNull(plugin);
        this.plugin = plugin;
    }


    public @NotNull CooldownManager getCooldownManager() {
        if (cooldownManager == null) {
            cooldownManager = new CooldownManager(plugin);
        }

        return cooldownManager;
    }

    public @NotNull GuiManager getGuiManager() {
        if (guiManager == null) {
            guiManager = new GuiManager();
        }

        return guiManager;
    }

    public @NotNull BetterPowerTools getBetterPowerTools() {
        if (betterPowerTools == null) {
            betterPowerTools = new BetterPowerTools(plugin);
        }

        return betterPowerTools;
    }
}
