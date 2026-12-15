package io.github.AppaYip.appasUsefulThings;

import io.github.AppaYip.appasUsefulThings.cooldownManager.CooldownManager;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

public final class AppasUsefulThings {
    private final JavaPlugin plugin;

    @NotNull private final CooldownManager cooldownManager;

    public @NotNull CooldownManager getCooldownManager() {
        return cooldownManager;
    }

    public AppasUsefulThings(JavaPlugin plugin) {
        this.plugin = plugin;
        this.cooldownManager = new CooldownManager(plugin);
    }

}
