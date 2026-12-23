package io.github.AppaYip.appasUsefulThings.betterPowerTools.event;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public record PowerToolContext<T> (
        @NotNull Player player,
        @NotNull ItemStack item,
        @NotNull PowerToolEventType<T> type,
        @Nullable T eventData
) {}
