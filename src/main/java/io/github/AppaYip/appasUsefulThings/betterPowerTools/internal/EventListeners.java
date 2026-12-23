package io.github.AppaYip.appasUsefulThings.betterPowerTools.internal;

import io.github.AppaYip.appasUsefulThings.betterPowerTools.BetterPowerTools;
import io.github.AppaYip.appasUsefulThings.betterPowerTools.event.PowerToolEventType;
import io.github.AppaYip.appasUsefulThings.betterPowerTools.event.PowerToolEventTypes;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

public class EventListeners implements Listener {
    private final BetterPowerTools betterPowerTools;

    @ApiStatus.Internal
    public EventListeners(@NotNull JavaPlugin plugin, @NotNull BetterPowerTools betterPowerTools) {
        plugin.getServer().getPluginManager().registerEvents(this, plugin);
        this.betterPowerTools = betterPowerTools;
    }

    @EventHandler(ignoreCancelled = true)
    public void onInteract(PlayerInteractEvent event) {
        PowerToolEventType<Void> type;

        // We don't want to fire events for offhands.
        if (event.getHand() != EquipmentSlot.HAND) {
            return;
        }

        ItemStack item = event.getItem();
        if (item == null) {
            return;
        }

        // This looks so ugly but every time I try to make it look better, it just isn't worth it.
        if (event.getAction().isRightClick()) {
            type = PowerToolEventTypes.RIGHT;
        } else if (event.getAction().isLeftClick()) {
            type = PowerToolEventTypes.LEFT;
        } else {
            return;
        }

        boolean cancel = this.betterPowerTools.dispatch(
                event.getPlayer(),
                item,
                type,
                null
        );

        if (cancel) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onSwapHand(PlayerSwapHandItemsEvent event) {
        ItemStack mainItem = event.getMainHandItem();
        ItemStack offItem = event.getOffHandItem();
        boolean canceled = false;

        if (!mainItem.isEmpty() && betterPowerTools.hasPowerTool(mainItem)) {
            canceled = betterPowerTools.dispatch(
                    event.getPlayer(),
                    mainItem,
                    PowerToolEventTypes.SWAP_MAIN_TO_OFFHAND,
                    null
            );
        }

        if (!offItem.isEmpty() && betterPowerTools.hasPowerTool(offItem)) {
            canceled = betterPowerTools.dispatch(
                    event.getPlayer(),
                    offItem,
                    PowerToolEventTypes.SWAP_OFFHAND_TO_MAIN,
                    null
            );
        }

        event.setCancelled(canceled);
    }

    @EventHandler(ignoreCancelled = true)
    public void onDrop(PlayerDropItemEvent event) {
        boolean cancel = this.betterPowerTools.dispatch(
                event.getPlayer(),
                event.getItemDrop().getItemStack(),
                PowerToolEventTypes.DROP,
                null
        );

        if (cancel) {
            event.setCancelled(true);
        }
    }
}
