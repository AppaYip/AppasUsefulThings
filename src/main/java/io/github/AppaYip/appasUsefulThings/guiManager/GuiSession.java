package io.github.AppaYip.appasUsefulThings.guiManager;

import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

/**
 * Represents a player's individual instance of an opened GUI.
 */
public final class GuiSession {
    private final Gui gui;
    private final Player player;
    private final Inventory inventory;

    GuiSession(
            @NotNull Gui gui,
            @NotNull Player player,
            @NotNull Inventory inventory
    ) {
        this.gui = Objects.requireNonNull(gui);
        this.player = Objects.requireNonNull(player);
        this.inventory = Objects.requireNonNull(inventory);
    }

    /**
     * @return The GUI definition associated with this session.
     */
    public @NotNull Gui getGui() {
        return gui;
    }

    /**
     * @return The player associated with this session.
     */
    public @NotNull Player getPlayer() {
        return player;
    }

    /**
     * @return This session's individual inventory.
     */
    public @NotNull Inventory getInventory() {
        return inventory;
    }
}