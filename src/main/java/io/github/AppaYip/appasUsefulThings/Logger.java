package io.github.AppaYip.appasUsefulThings;

import com.google.common.base.Preconditions;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

@SuppressWarnings("unused")
public final class Logger {
    private final JavaPlugin plugin;
    private final LogLevel logLevel;
    private final Component prefix;

    private Logger(Builder builder) {
        this.plugin = builder.plugin;
        this.logLevel = builder.logLevel;

        if (builder.prefix != null) {
            this.prefix = builder.prefix;
            return;
        }

        String loggerPrefix = this.plugin.getPluginMeta().getLoggerPrefix();
        this.prefix = loggerPrefix != null
                ? Component.text(loggerPrefix)
                : Component.empty();
    }

    public static Builder builder() {
        return new Builder();
    }


    public static class Builder {
        private JavaPlugin plugin;
        private LogLevel logLevel = LogLevel.INFO;
        private Component prefix;

        public @NotNull Builder setPrefix(@NotNull Component prefix) {
            this.prefix = Preconditions.checkNotNull(prefix);
            return this;
        }

        public @NotNull Builder setDefaultLogLevel(@NotNull LogLevel logLevel) {
            this.logLevel = Preconditions.checkNotNull(logLevel);
            return this;
        }

        public @NotNull Logger build(@NotNull JavaPlugin plugin) {
            this.plugin = Preconditions.checkNotNull(plugin);
            return new Logger(this);
        }
    }


    /**
     * Logs a message using the default log level.
     * @param message The message to send to console.
     */
    public void log(@NotNull String message) {
        log(Component.text(message));
    }

    /**
     * Logs a message using the default log level.
     * @param message The message to send to console.
     */
    public void log(@NotNull Component message) {
        log(this.logLevel, message);
    }

    /**
     * Logs a message using a specific log level.
     * @param level The level to log at.
     * @param message The message to send to console.
     */
    public void log(@NotNull LogLevel level, @NotNull String message) {
        log(level, Component.text(message));
    }

    /**
     * Logs a message to console using a specific log level.
     * @param logLevel The log level to log at.
     * @param message The message to send to console.
     */
    public void log(@NotNull LogLevel logLevel, @NotNull Component message) {
        Component full = Component.empty()
                .append(prefix)
                .append(Component.space())
                .append(message.colorIfAbsent(NamedTextColor.WHITE));

        switch (logLevel) {
            case INFO -> Bukkit.getConsoleSender().sendMessage(full); // TODO: Find a better way then this shit.
            case WARN -> this.plugin.getComponentLogger().warn(message);
            case ERROR -> this.plugin.getComponentLogger().error(message);
        }
    }
    public enum LogLevel { INFO, WARN, ERROR }
}
