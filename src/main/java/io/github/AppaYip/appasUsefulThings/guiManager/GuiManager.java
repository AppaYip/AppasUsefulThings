package io.github.AppaYip.appasUsefulThings.guiManager;

import io.github.AppaYip.appasUsefulThings.AppasUsefulThings;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.*;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import java.util.*;

/**
 * Manages GUI registration, opening, closing, and event routing.
 */
@SuppressWarnings("unused")
public final class GuiManager implements Listener {

    private final Map<String, Gui> guis = new HashMap<>();

    /**
     * The currently active session for each player.
     */
    private final Map<UUID, GuiSession> openSessions = new HashMap<>();

    /**
     * Maps inventory instances to their sessions.
     *
     * <p>An identity map is used because sessions are associated with the
     * exact inventory instance that was opened.</p>
     */
    private final Map<Inventory, GuiSession> sessionsByInventory = new IdentityHashMap<>();

    /**
     * This class should not be instantiated by another plugin.
     * Use {@link AppasUsefulThings#getGuiManager()} instead.
     */
    @ApiStatus.Internal
    public GuiManager() {}


    /* Registration */

    /**
     * Registers a GUI.
     *
     * @param gui The GUI to register.
     */
    public void registerGui(@NotNull Gui gui) {
        registerGui(gui, false);
    }

    /**
     * Registers a GUI.
     *
     * @param gui The GUI to register.
     * @param overwrite Whether an existing GUI with the same ID should be replaced.
     */
    public void registerGui(@NotNull Gui gui, boolean overwrite) {
        Objects.requireNonNull(gui);

        String id = Objects.requireNonNull(gui.getId());

        if (id.isBlank()) {
            throw new IllegalArgumentException("GUI ID cannot be blank");
        }

        if (overwrite) {
            guis.put(id, gui);
            return;
        }

        if (guis.putIfAbsent(id, gui) != null) {
            throw new IllegalStateException(
                    "GUI with ID '%s' is already registered in this instance of GuiManager".formatted(id)
            );
        }
    }

    /**
     * Unregisters a GUI.
     *
     * <p>This does not close sessions that are already using the GUI.</p>
     *
     * @param gui The GUI to unregister.
     */
    public void unregisterGui(@NotNull Gui gui) {
        Objects.requireNonNull(gui);
        guis.remove(gui.getId(), gui);
    }

    /**
     * Gets a registered GUI.
     *
     * @param id The GUI ID.
     * @return The registered GUI, if one exists.
     */
    public @NotNull Optional<Gui> getGui(@NotNull String id) {
        return Optional.ofNullable(guis.get(Objects.requireNonNull(id)));
    }


    /* Opening */

    /**
     * Opens a GUI for a player.
     *
     * <p>A new inventory and session are created for the player.</p>
     *
     * @param player The player.
     * @param gui The GUI definition.
     * @return The newly created session.
     */
    public @NotNull GuiSession open(
            @NotNull Player player,
            @NotNull Gui gui
    ) {
        Objects.requireNonNull(player);
        Objects.requireNonNull(gui);

        if (!player.isOnline()) {
            throw new IllegalStateException("Cannot open a GUI for an offline player");
        }

        Inventory inventory = createInventory(gui);

        GuiSession session = new GuiSession(gui, player, inventory);

        UUID uuid = player.getUniqueId();

        // Register the session before opening the inventory.
        // InventoryOpenEvent is fired during openInventory().
        openSessions.put(uuid, session);
        sessionsByInventory.put(inventory, session);

        try {
            InventoryView view = player.openInventory(inventory);

            if (view == null || view.getTopInventory() != inventory) {
                removeSession(session);
                throw new IllegalStateException(
                        "Could not open GUI '%s' for player '%s'".formatted(gui.getId(), player.getName())
                );
            }
        } catch (RuntimeException exception) {
            removeSession(session);
            throw exception;
        }

        return session;
    }

    /**
     * Opens a registered GUI for a player.
     *
     * @param player The player.
     * @param guiId The GUI ID.
     * @return The newly created session.
     */
    public @NotNull GuiSession open(
            @NotNull Player player,
            @NotNull String guiId
    ) {
        return open(player, getRegisteredGui(guiId));
    }

    /**
     * Opens a GUI for multiple players.
     *
     * <p>Each player receives an independent inventory and session.
     * Duplicate players are ignored.</p>
     *
     * @param players The players.
     * @param gui The GUI definition.
     * @return The sessions created for the players.
     */
    public @NotNull List<GuiSession> open(
            @NotNull Collection<Player> players,
            @NotNull Gui gui
    ) {
        Objects.requireNonNull(players);
        Objects.requireNonNull(gui);

        List<GuiSession> sessions = new ArrayList<>();
        Set<UUID> openedPlayers = new HashSet<>();

        for (Player player : players) {
            Objects.requireNonNull(player);

            if (openedPlayers.add(player.getUniqueId())) {
                sessions.add(open(player, gui));
            }
        }

        return List.copyOf(sessions);
    }

    /**
     * Opens a registered GUI for multiple players.
     *
     * @param players The players.
     * @param guiId The GUI ID.
     * @return The sessions created for the players.
     */
    public @NotNull List<GuiSession> open(
            @NotNull Collection<Player> players,
            @NotNull String guiId
    ) {
        return open(players, getRegisteredGui(guiId));
    }


    /* Closing and session access */

    /**
     * Closes the player's currently managed GUI.
     *
     * @param player The player.
     */
    public void close(@NotNull Player player) {
        Objects.requireNonNull(player);

        GuiSession session = openSessions.get(player.getUniqueId());

        if (session == null) {
            return;
        }

        if (player.getOpenInventory().getTopInventory() == session.getInventory()) {
            player.closeInventory();
        } else {
            removeSession(session);
        }
    }

    /**
     * Closes a particular session if it is still active.
     *
     * @param session The session to close.
     */
    public void close(@NotNull GuiSession session) {
        Objects.requireNonNull(session);

        if (openSessions.get(session.getPlayer().getUniqueId()) == session) {
            close(session.getPlayer());
        }
    }

    /**
     * Checks whether a player currently has a managed GUI open.
     *
     * @param player The player.
     * @return Whether the player has a managed GUI open.
     */
    public boolean isOpen(@NotNull Player player) {
        Objects.requireNonNull(player);

        GuiSession session = openSessions.get(player.getUniqueId());

        return session
                != null
                && player.getOpenInventory().getTopInventory() == session.getInventory();
    }

    /**
     * Gets the player's currently managed session.
     *
     * @param player The player.
     * @return The player's session, if one exists.
     */
    public @NotNull Optional<GuiSession> getSession(@NotNull Player player) {
        Objects.requireNonNull(player);
        return Optional.ofNullable(openSessions.get(player.getUniqueId()));
    }

    /**
     * Removes a session from the manager.
     */
    private void removeSession(@NotNull GuiSession session) {
        sessionsByInventory.remove(session.getInventory(), session);
        openSessions.remove(session.getPlayer().getUniqueId(), session);
    }


    /* Inventory creation */

    /**
     * Creates an independent inventory using a GUI's template inventory.
     */
    private @NotNull Inventory createInventory(@NotNull Gui gui) {
        Inventory template = gui.getInventory();

        Inventory inventory;

        if (template.getType() == InventoryType.CHEST) {
            inventory = Bukkit.createInventory(
                    null,
                    template.getSize(),
                    gui.getTitle()
            );
        } else {
            inventory = Bukkit.createInventory(
                    null,
                    template.getType(),
                    gui.getTitle()
            );
        }

        if (inventory.getSize() != template.getSize()) {
            throw new IllegalArgumentException(
                    "Could not clone inventory: source and destination sizes differ"
            );
        }

        ItemStack[] contents = template.getContents();
        ItemStack[] copiedContents = new ItemStack[contents.length];

        for (int i = 0; i < contents.length; i++) {
            ItemStack item = contents[i];

            if (item != null) {
                copiedContents[i] = item.clone();
            }
        }

        inventory.setContents(copiedContents);

        return inventory;
    }

    private @NotNull Gui getRegisteredGui(@NotNull String guiId) {
        Objects.requireNonNull(guiId);

        Gui gui = guis.get(guiId);

        if (gui == null) {
            throw new IllegalStateException(
                    "No GUI with ID '%s' is registered in this instance of GuiManager".formatted(guiId)
            );
        }

        return gui;
    }


    /* Events */

    @EventHandler
    private void onInventoryOpen(InventoryOpenEvent event) {
        GuiSession session = sessionsByInventory.get(event.getView().getTopInventory());

        if (session == null) {
            return;
        }

        if (session.getGui() instanceof InteractiveGui gui) {
            gui.onOpen(session, event);
        }
    }

    @EventHandler
    private void onInventoryClose(InventoryCloseEvent event) {
        GuiSession session = sessionsByInventory.get(event.getView().getTopInventory());

        if (session == null) {
            return;
        }

        try {
            if (session.getGui() instanceof InteractiveGui gui) {
                gui.onClose(session, event);
            }
        } finally {
            removeSession(session);
        }
    }

    @EventHandler
    private void onInventoryClick(InventoryClickEvent event) {
        GuiSession session = sessionsByInventory.get(event.getView().getTopInventory());

        if (session == null) {
            return;
        }

        if (session.getGui() instanceof InteractiveGui gui) {
            gui.onInventoryClick(session, event);
        }
    }

    @EventHandler
    private void onInventoryDrag(InventoryDragEvent event) {
        GuiSession session = sessionsByInventory.get(event.getView().getTopInventory());

        if (session == null) {
            return;
        }

        if (session.getGui() instanceof InteractiveGui gui) {
            gui.onInventoryDrag(session, event);
        }
    }

    @EventHandler
    private void onPlayerQuit(PlayerQuitEvent event) {
        GuiSession session = openSessions.get(event.getPlayer().getUniqueId());

        if (session != null) {
            removeSession(session);
        }
    }
}