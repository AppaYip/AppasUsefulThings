package io.github.AppaYip.appasUsefulThings.betterPowerTools.tool;

import io.github.AppaYip.appasUsefulThings.betterPowerTools.event.PowerToolContext;
import org.jetbrains.annotations.NotNull;

@FunctionalInterface
public interface PowerToolCallback {
    /**
     * Executes the power tool's callback
     *
     * @return true if the underlying Bukkit event should be canceled
     */
    boolean execute(@NotNull PowerToolContext<?> context);
}
