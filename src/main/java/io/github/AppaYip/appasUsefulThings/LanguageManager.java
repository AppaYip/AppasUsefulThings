package io.github.AppaYip.appasUsefulThings;


import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;


/**
 * Provides methods for loading and retrieving Adventure {@link Component}s
 * from a YAML language file containing {@link MiniMessage}-formatted strings.
 * This allows you to use <a href="https://docs.papermc.io/adventure/minimessage/format/">MiniMessages</a> directly in the file.
 * <p>
 * This is not thread safe!
 */
@SuppressWarnings("unused")
public final class LanguageManager {
    private static final MiniMessage MINI_MESSAGE = MiniMessage.miniMessage();

    private final Path filePath;
    private Map<String, String> translations = Map.of();

    /**
     * Gets an instance of {@link LanguageManager}.
     * Upon creation, this reloads the file.
     */
    public LanguageManager(@NotNull Path path) {
        if (!Files.isRegularFile(path)) {
            throw new IllegalArgumentException(
                    "Language file is not a regular file: " + path
            );
        }

        this.filePath = path;
        reload();
    }

    /**
     * Reloads the current file.
     *
     * @throws IllegalStateException if the language file could not be loaded.
     */
    public void reload() {
        YamlConfiguration configuration = new YamlConfiguration();

        try {
            configuration.load(filePath.toFile());
        } catch (IOException | InvalidConfigurationException e) {
            throw new IllegalStateException("Failed to load language file" + filePath, e);
        }


        Map<String, String> loaded = new HashMap<>();
        for (String key : configuration.getKeys(true)) {
            if (configuration.isString(key)) {
                loaded.put(key, configuration.getString(key));
            }
        }

        this.translations = Map.copyOf(loaded);
    }


    /**
     * Gets and deserializes a {@link MiniMessage} from the loaded language file.
     * @param key the YAML key.
     * @param resolvers Tag resolvers used while deserializing the message.
     * @return The value in the file from the key.
     */
    public @NotNull Component get(@NotNull String key, @NotNull TagResolver... resolvers) {
        String value = translations.get(key);

        if (value == null) {
            throw new RuntimeException(String.format("Unknown translation key '%s'", key));
        }

        return MINI_MESSAGE.deserialize(value, resolvers);
    }

    /**
     * Gets and deserializes a {@link MiniMessage} from the loaded language file.
     * @param key the YAML key.
     * @return The value in the file from the key.
     */
    public @NotNull Component get(@NotNull String key) {
        return get(key, TagResolver.empty());
    }
}
