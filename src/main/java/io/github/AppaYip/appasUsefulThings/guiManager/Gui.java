package io.github.AppaYip.appasUsefulThings.guiManager;

import lombok.NonNull;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.jetbrains.annotations.NotNull;


/**
 * Base implementation of a GUI.
 *
 * <P>Provides common properties shared by GUI implementation.</P>
 */
@SuppressWarnings("unused")
public interface Gui {

    @NotNull
    String getId();

    /**
     * @return The inventory for the gui. The title will be ignored. See {@link #getTitle()}
     */
    @NotNull
    Inventory getInventory();

    /**
     * Gets the title for the inventory.
     * This **will** override the inventories existing title upon open.
     *
     * @return The inventories title.
     */
    @NotNull
    default Component getTitle() {
        return Component.empty();
    }
}
