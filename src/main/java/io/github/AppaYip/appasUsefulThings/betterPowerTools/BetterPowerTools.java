package io.github.AppaYip.appasUsefulThings.betterPowerTools;

import io.github.AppaYip.appasUsefulThings.AppasUsefulThings;
import io.github.AppaYip.appasUsefulThings.betterPowerTools.event.PowerToolContext;
import io.github.AppaYip.appasUsefulThings.betterPowerTools.event.PowerToolEventType;
import io.github.AppaYip.appasUsefulThings.betterPowerTools.internal.EventListeners;
import io.github.AppaYip.appasUsefulThings.betterPowerTools.item.PowerToolItemStorage;
import io.github.AppaYip.appasUsefulThings.betterPowerTools.settings.PlayerSettingsManager;
import io.github.AppaYip.appasUsefulThings.betterPowerTools.tool.PowerToolCallback;
import io.github.AppaYip.appasUsefulThings.betterPowerTools.tool.PowerToolRegistry;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

/**
 * Main entry for Better Power Tools.
 *
 * <p>This class provides convenience methods for registering power tools,
 * binding them to items, managing player settings, and executing registered
 * callbacks.</p>
 *
 * <p>For advanced functionality, the underlying managers can be accessed
 * through their respective getter methods.</p>
 */
@SuppressWarnings("unused")
public class BetterPowerTools {
    @NotNull private final PowerToolRegistry powerToolRegistry;
    @NotNull private final PowerToolItemStorage itemStorage;
    @NotNull private final PlayerSettingsManager playerSettingsManager;


    /**
     * Gets an instance of BetterPowerTools.
     * This is internal and should not be called by another plugin.
     * If you want an instance, use {@link AppasUsefulThings#getBetterPowerTools()}.
     *
     * @param plugin An instance of a JavaPlugin.
     */
    @ApiStatus.Internal
    public BetterPowerTools(@NotNull JavaPlugin plugin) {
        this.powerToolRegistry = new PowerToolRegistry();
        this.itemStorage = new PowerToolItemStorage(plugin);
        this.playerSettingsManager = new PlayerSettingsManager(plugin);
        new EventListeners(plugin, this);
    }

    public @NotNull PlayerSettingsManager getPlayerSettingsManager() {
        return playerSettingsManager;
    }

    public @NotNull PowerToolItemStorage getItemStorage() {
        return itemStorage;
    }

    public @NotNull PowerToolRegistry getPowerToolRegistry() {
        return powerToolRegistry;
    }



    /* Player Settings */

    /**
     * Checks if the player has Better Power Tools enabled.
     *
     * @param player The player.
     * @return Whether the play can use Power Tools.
     */
    public boolean isEnabled(@NotNull Player player) {
        return playerSettingsManager.isEnabled(player);
    }

    /**
     * Toggles the player's state for using Power Tools.
     * If this returns false, power tool events **will not** fire for the player.
     *
     * @param player The player.
     * @return Whether the player can use Power Tools.
     */
    public boolean toggle(@NotNull Player player) {
        return playerSettingsManager.toggle(player);
    }

    /**
     * Sets the player's state for using Power Tools.
     *
     * @param player The player.
     * @param state The state.
     */
    public void setEnabled(@NotNull Player player, boolean state) {
        playerSettingsManager.setEnabled(player, state);
    }

    /* ItemManager */

    /**
     * Binds an ItemStack to a PowerToolCallback id.
     * This will modify the inputted ItemStack.
     *
     * @param itemStack The ItemStack.
     * @param id The id.
     */
    public void bind(@NotNull ItemStack itemStack, @NotNull String id) {
        itemStorage.bindId(itemStack, id);
    }

    /**
     * Removes a PowerToolCallback id from an ItemStack.
     * This will modify the inputted ItemStack.
     *
     * @param itemStack The ItemStack.
     */
    public void clear(@NotNull ItemStack itemStack) {
        itemStorage.clearId(itemStack);
    }

    /**
     * Gets the PowerToolCallback id from an ItemStack.
     *
     * @param itemStack The ItemStack.
     * @return Items aren't guaranteed to have an id bound to them, so this returns an optional.
     */
    public Optional<String> getId(@NotNull ItemStack itemStack) {
        return itemStorage.getId(itemStack);
    }

    /**
     * Checks whether the provided ItemStack has a PowerToolCallback id.
     *
     * @param itemStack The ItemStack.
     * @return Whether the ItemStack has an id.
     */
    public boolean hasPowerTool(@NotNull ItemStack itemStack) {
        return itemStorage.hasId(itemStack);
    }

    /* PowerToolCallback Register */

    /**
     * Registers a new PowerToolCallback.
     *
     * @param id The id.
     * @param tool The PowerToolCallback Call Back.
     * @throws IllegalStateException If there is an existing PowerToolCallback registered under the id.
     */
    public void register(@NotNull String id, @NotNull PowerToolCallback tool) {
        powerToolRegistry.registerIfAbsent(id, tool);
    }

    /**
     * Unregisters a PowerToolCallback.
     *
     * @param id The id.
     */
    public void unregister(@NotNull String id) {
        powerToolRegistry.unregister(id);
    }

    /**
     * Gets the PowerTools callback.
     * This is mostly for internal usage.
     *
     * @param id The id.
     * @return There is no guaranteed a callback will exist under the id, so we return an optional.
     */
    public Optional<PowerToolCallback> get(@NotNull String id) {
        return powerToolRegistry.get(id);
    }

    /**
     * Checks if a PowerToolCallback callback exists.
     *
     * @param id The id.
     * @return Whether a PowerToolCallback callback exists.
     */
    public boolean exists(@NotNull String id) {
        return powerToolRegistry.exists(id);
    }

    /* Event Handler */

    /**
     * This is mostly for Internal usage.
     *
     * @param player The player using the PowerToolCallback.
     * @param item The PowerToolCallback.
     * @param type The type of PowerToolCallback.
     * @param eventData Extra Data
     * @return Whether the Bukkit event should be canceled.
     */
    public <T> boolean dispatch (
            @NotNull Player player,
            @NotNull ItemStack item,
            @NotNull PowerToolEventType<T> type,
            @Nullable T eventData
    ) {
        if (!playerSettingsManager.isEnabled(player)) {
            return false;
        }

        Optional<String> id = itemStorage.getId(item);
        if (id.isEmpty()) {
            return false;
        }

        Optional<PowerToolCallback> tool = powerToolRegistry.get(id.get());
        if (tool.isEmpty()) {
            return false;
        }


        PowerToolContext<T> ctx =
                new PowerToolContext<>(player, item, type, eventData);

        return tool.get().execute(ctx);
    }
}
