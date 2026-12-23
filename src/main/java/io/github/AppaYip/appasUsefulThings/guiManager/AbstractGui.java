package io.github.AppaYip.appasUsefulThings.guiManager;

import net.kyori.adventure.text.Component;
import org.bukkit.inventory.Inventory;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

/**
 * Base implementation of a GUI.
 *
 * <P>Provides common properties shared by GUI implementation.</P>
 */
public abstract class AbstractGui implements Gui {
    private final String id;
    private final Inventory inventory;
    private final Component title;


    /**
     * Makes a GUI.
     *
     * @param id The internal ID of the GUI.
     * @param inventory The inventory of the GUI.
     * @param title The title of the GUI.
     */
    protected AbstractGui(@NotNull String id, @NotNull Inventory inventory, @NotNull Component title) {
       Objects.requireNonNull(id);
        if (id.isBlank()) throw new IllegalArgumentException("GUI ID cannot be blank");

       this.id = id;
       this.inventory = Objects.requireNonNull(inventory);
       this.title = Objects.requireNonNull(title);
    }

    /**
     * Makes a GUI but with the name being an empty component.
     *
     * @param id The internal ID of the GUI.
     * @param inventory The inventory of the GUI.
     */
    protected AbstractGui(@NotNull String id, @NotNull Inventory inventory) {
        this(id, inventory, Component.empty());
    }


    @Override
    public final @NotNull String getId() {
        return id;
    }

    @Override
    public final @NotNull Inventory getInventory() {
        return inventory;
    }

    @Override
    public final @NotNull Component getTitle() {
        return title;
    }
}
