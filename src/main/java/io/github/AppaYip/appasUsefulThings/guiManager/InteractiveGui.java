package io.github.AppaYip.appasUsefulThings.guiManager;

import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.jetbrains.annotations.NotNull;

/**
 * Handles inventory events for a GUI.
 *
 * <p>Events passed to this interface are already bound to the GUI session.
 * Implementations do not need to check whether an event belongs to their GUI.</p>
 */
@SuppressWarnings("unused")
public interface InteractiveGui extends Gui {

    default void onOpen(
            @NotNull GuiSession session,
            @NotNull InventoryOpenEvent event
    ) {}

    default void onClose(
            @NotNull GuiSession session,
            @NotNull InventoryCloseEvent event
    ) {}

    default void onInventoryClick(
            @NotNull GuiSession session,
            @NotNull InventoryClickEvent event
    ) {}

    default void onInventoryDrag(
            @NotNull GuiSession session,
            @NotNull InventoryDragEvent event
    ) {}
}