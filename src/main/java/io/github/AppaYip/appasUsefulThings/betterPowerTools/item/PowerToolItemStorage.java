package io.github.AppaYip.appasUsefulThings.betterPowerTools.item;


import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

import java.util.Locale;
import java.util.Optional;

public class PowerToolItemStorage {
    private final NamespacedKey key;

    public PowerToolItemStorage(@NotNull JavaPlugin plugin) {
        this.key = new  NamespacedKey(plugin, "BetterPowerTools");
    }

    /**
     * Stores power tool ID on ItemStack using PDC.
     * The provided ItemStack is mutated.
     * @param itemStack The item.
     * @param id The id.
     */
    public void bindId(@NotNull ItemStack itemStack, @NotNull String id) {
        if (id.isBlank()) {
            throw new IllegalArgumentException("id cannot be empty");
        }

        itemStack.editMeta(meta ->
                meta.getPersistentDataContainer().set(key, PersistentDataType.STRING, id.toLowerCase(Locale.ROOT)));
    }

    /**
     * Gets the callback id.
     * @return The callback id.
     */
    public Optional<String> getId(@NotNull ItemStack itemStack) {
        return Optional.ofNullable(
                itemStack.getPersistentDataContainer().get(key, PersistentDataType.STRING)
        );
    }

    /**
     * @param itemStack The ItemStack.
     * @return whether the ItemStack ahs a callback id.
     */
    public boolean hasId(@NotNull ItemStack itemStack) {
        return itemStack.getPersistentDataContainer().has(key, PersistentDataType.STRING);
    }

    /**
     * Removes the callback id from an item.
     * @param itemStack The item.
     */
    public void clearId(@NotNull ItemStack itemStack) {
        itemStack.editMeta(meta ->
                meta.getPersistentDataContainer().remove(key));
    }
}
