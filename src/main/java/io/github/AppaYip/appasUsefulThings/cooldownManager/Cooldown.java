package io.github.AppaYip.appasUsefulThings.cooldownManager;

import org.bukkit.entity.Entity;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

import java.time.Duration;
import java.util.Objects;
import java.util.UUID;

/**
 * Represents a single named cooldown.
 *
 * <p>All cooldown data is managed by the associated {@link CooldownManager}.</p>
 */
public final class Cooldown {
    private final CooldownManager cooldownManager;
    private final String id;

    @ApiStatus.Internal
    Cooldown(@NotNull CooldownManager cooldownManager, @NotNull String id) {
        this.cooldownManager = Objects.requireNonNull(cooldownManager);
        this.id = Objects.requireNonNull(id);
    }

    /**
     * Sets the cooldown of an entity.
     *
     * @param entity The entity.
     * @param duration The duration in milliseconds.
     */
    public void setCooldown(@NotNull Entity entity, long duration) {
        setCooldown(
                Objects.requireNonNull(entity).getUniqueId(),
                Duration.ofMillis(duration)
        );
    }

    /**
     * Sets the cooldown of an entity.
     *
     * @param entity The entity.
     * @param duration The cooldown duration.
     */
    public void setCooldown(@NotNull Entity entity, @NotNull Duration duration) {
        setCooldown(Objects.requireNonNull(entity).getUniqueId(), duration);
    }

    /**
     * Sets the cooldown for a UUID.
     *
     * <p>A duration of zero clears the cooldown.</p>
     *
     * @param uuid The UUID.
     * @param duration The cooldown duration.
     */
    public void setCooldown(@NotNull UUID uuid, @NotNull Duration duration) {
        Objects.requireNonNull(uuid);

        long nanos = validateDuration(duration);

        if (nanos == 0) {
            cooldownManager.remove(id, uuid);
            return;
        }

        cooldownManager.set(id, uuid, System.nanoTime() + nanos);
    }

    /**
     * Attempts to set a cooldown for an entity.
     *
     * @param entity The entity.
     * @param duration The cooldown duration in milliseconds.
     * @return Whether the cooldown was successfully set.
     */
    public boolean trySet(@NotNull Entity entity, long duration) {
        return trySet(
                Objects.requireNonNull(entity).getUniqueId(),
                Duration.ofMillis(duration)
        );
    }

    /**
     * Attempts to set a cooldown for an entity.
     *
     * @param entity The entity.
     * @param duration The cooldown duration.
     * @return Whether the cooldown was successfully set.
     */
    public boolean trySet(@NotNull Entity entity, @NotNull Duration duration) {
        return trySet(Objects.requireNonNull(entity).getUniqueId(), duration);
    }

    /**
     * Attempts to set a cooldown for a UUID.
     *
     * <p>If the UUID already has an active cooldown, no changes are made.</p>
     *
     * @param uuid The UUID.
     * @param duration The cooldown duration.
     * @return Whether the cooldown was successfully set.
     */
    public boolean trySet(@NotNull UUID uuid, @NotNull Duration duration) {
        Objects.requireNonNull(uuid);

        long nanos = validateDuration(duration);

        if (nanos == 0) {
            return false;
        }

        long now = System.nanoTime();
        Long expiresAt = cooldownManager.get(id, uuid);

        if (expiresAt != null && expiresAt - now > 0) {
            return false;
        }

        cooldownManager.set(id, uuid, now + nanos);
        return true;
    }

    /**
     * Checks whether an entity's cooldown is active.
     *
     * @param entity The entity.
     * @return Whether the cooldown is active.
     */
    public boolean isActive(@NotNull Entity entity) {
        return isActive(Objects.requireNonNull(entity).getUniqueId());
    }

    /**
     * Checks whether a UUID's cooldown is active.
     *
     * @param uuid The UUID.
     * @return Whether the cooldown is active.
     */
    public boolean isActive(@NotNull UUID uuid) {
        return !remaining(uuid).isZero();
    }

    /**
     * Gets the remaining time on an entity's cooldown.
     *
     * @param entity The entity.
     * @return The remaining duration, or zero if inactive.
     */
    public @NotNull Duration remaining(@NotNull Entity entity) {
        return remaining(Objects.requireNonNull(entity).getUniqueId());
    }

    /**
     * Gets the remaining time on a UUID's cooldown.
     *
     * @param uuid The UUID.
     * @return The remaining duration, or zero if inactive.
     */
    public @NotNull Duration remaining(@NotNull UUID uuid) {
        Objects.requireNonNull(uuid);

        Long expiresAt = cooldownManager.get(id, uuid);

        if (expiresAt == null) {
            return Duration.ZERO;
        }

        long remaining = expiresAt - System.nanoTime();

        if (remaining <= 0) {
            cooldownManager.remove(id, uuid);
            return Duration.ZERO;
        }

        return Duration.ofNanos(remaining);
    }

    /**
     * Clears an entity's cooldown.
     *
     * @param entity The entity.
     */
    public void clear(@NotNull Entity entity) {
        clear(Objects.requireNonNull(entity).getUniqueId());
    }

    /**
     * Clears a UUID's cooldown.
     *
     * @param uuid The UUID.
     */
    public void clear(@NotNull UUID uuid) {
        cooldownManager.remove(id, Objects.requireNonNull(uuid));
    }

    /**
     * Gets the unique ID of this cooldown.
     *
     * @return The cooldown ID.
     */
    public @NotNull String getId() {
        return id;
    }

    private static long validateDuration(Duration duration) {
        Objects.requireNonNull(duration);

        if (duration.isNegative()) {
            throw new IllegalArgumentException(
                    "Cooldown duration cannot be negative"
            );
        }

        return duration.toNanos();
    }
}
