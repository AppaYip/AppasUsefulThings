package io.github.AppaYip.appasUsefulThings.cooldownManager;

import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

/**
 * Provides utilities for storing and tracking entity cooldowns.
 *
 * <p>Cooldowns are managed per {@link CooldownManager} instance.</p>
 *
 * <p>This manager is not thread-safe. All operations must be
 * performed on the server's main thread.</p>
 */
public final class CooldownManager {
    private static final long CLEANUP_INTERVAL_TICKS = 20L * 60L; // 1 minute.

    private final Map<CooldownKey, Long> cooldowns = new HashMap<>();
    private final Map<String, Cooldown> handles = new HashMap<>();

    public CooldownManager(@NotNull Plugin plugin) {
        Objects.requireNonNull(plugin);

        plugin.getServer().getScheduler().runTaskTimer(
                plugin,
                this::cleanupExpired,
                CLEANUP_INTERVAL_TICKS,
                CLEANUP_INTERVAL_TICKS
        );
    }

    /**
     * Gets a named cooldown.
     *
     * <p>Calls with the same ID will return the same cooldown handle.</p>
     *
     * @param id The unique cooldown ID.
     * @return The cooldown handle.
     * @throws IllegalArgumentException if the ID is blank.
     */
    public @NotNull Cooldown cooldown(@NotNull String id) {
        Objects.requireNonNull(id);

        id = id.strip();

        if (id.isEmpty()) {
            throw new IllegalArgumentException("Cooldown ID cannot be blank");
        }

        return handles.computeIfAbsent(id, key -> new Cooldown(this, key));
    }

    /**
     * Sets the expiration deadline for an entity's cooldown.
     *
     * @param id The cooldown ID.
     * @param uuid The entity UUID.
     * @param expiresAtNanos The expiration deadline from System.nanoTime().
     */
    void set(@NotNull String id, @NotNull UUID uuid, long expiresAtNanos) {
        cooldowns.put(new CooldownKey(id, uuid), expiresAtNanos);
    }

    /**
     * Gets the expiration deadline for an entity's cooldown.
     *
     * @param id The cooldown ID.
     * @param uuid The entity UUID.
     * @return The expiration deadline, or null if no cooldown exists.
     */
    @Nullable Long get(@NotNull String id, @NotNull UUID uuid) {
        return cooldowns.get(new CooldownKey(id, uuid));
    }

    /**
     * Removes an entity's cooldown.
     *
     * @param id The cooldown ID.
     * @param uuid The entity UUID.
     */
    void remove(@NotNull String id, @NotNull UUID uuid) {
        cooldowns.remove(new CooldownKey(id, uuid));
    }

    private record CooldownKey(
            String id,
            UUID uuid
    ) {
        private CooldownKey {
            Objects.requireNonNull(id);
            Objects.requireNonNull(uuid);
        }
    }

    private void cleanupExpired() {
        long now = System.nanoTime();

        cooldowns.entrySet().removeIf(
                entry -> entry.getValue() - now <= 0
        );
    }
}
