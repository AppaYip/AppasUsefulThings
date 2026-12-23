package io.github.AppaYip.appasUsefulThings.betterPowerTools.event;

import org.bukkit.NamespacedKey;

public final class PowerToolEventTypes {
    private PowerToolEventTypes() {
        throw new UnsupportedOperationException("Utility Class");
    }

    public static final PowerToolEventType<Void> LEFT =
            () -> NamespacedKey.minecraft("left");

    public static final PowerToolEventType<Void> RIGHT =
            () -> NamespacedKey.minecraft("right");

    public static final PowerToolEventType<Void> DROP =
            () -> NamespacedKey.minecraft("drop");

    public static final PowerToolEventType<Void> SWAP_MAIN_TO_OFFHAND =
            () -> NamespacedKey.minecraft("swap_main_to_offhand");

    public static final PowerToolEventType<Void> SWAP_OFFHAND_TO_MAIN =
            () -> NamespacedKey.minecraft("swap_offhand_to_main");
}
