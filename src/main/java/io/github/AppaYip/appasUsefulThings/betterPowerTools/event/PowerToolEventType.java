package io.github.AppaYip.appasUsefulThings.betterPowerTools.event;

import org.bukkit.NamespacedKey;
import org.jetbrains.annotations.NotNull;

public interface PowerToolEventType<T> {
    @NotNull NamespacedKey getKey();
}
