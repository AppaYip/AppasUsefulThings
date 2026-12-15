
package io.github.AppaYip.appasUsefulThings.items;

import net.kyori.adventure.text.Component;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.components.CustomModelDataComponent;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * A utility class for creating and configuring ItemStacks.
 */
public final class ItemBuilder {

    private ItemBuilder() {
        throw new UnsupportedOperationException("Utility class");
    }

    /**
     * Creates an item using the provided configuration.
     *
     * @param material The material of the item.
     * @param consumer The item configuration.
     * @return The built item.
     * @throws IllegalArgumentException if material is not an item.
     */
    public static @NotNull ItemStack of(
            @NotNull Material material,
            @NotNull Consumer<Item> consumer
    ) {
        Objects.requireNonNull(material);
        Objects.requireNonNull(consumer);

        if (!material.isItem()) {
            throw new IllegalArgumentException(
                    "Material %s cannot be used as an ItemStack.".formatted(material)
            );
        }

        return new Item(material)
                .apply(consumer)
                .build();
    }


    public static final class Item {
        private final Material material;

        private Component name;
        private int amount = 1;
        private final List<Component> lore = new ArrayList<>();

        // Miscellaneous properties
        private boolean unbreakable;
        private Integer damage;
        private boolean hideTooltip;
        private boolean unsafeEnchantments;

        private final Appearance appearance = new Appearance();
        private final Enchantments enchantments = new Enchantments();


        private Item(@NotNull Material material) {
            this.material = Objects.requireNonNull(material);
        }

        private Item apply(@NotNull Consumer<Item> consumer) {
            Objects.requireNonNull(consumer).accept(this);
            return this;
        }


        /**
         * Sets the item's display name.
         *
         * @param name The name.
         */
        public @NotNull Item name(@NotNull String name) {
            this.name = Component.text(Objects.requireNonNull(name));
            return this;
        }

        /**
         * Sets the item's display name.
         *
         * @param name The name.
         */
        public @NotNull Item name(@NotNull Component name) {
            this.name = Objects.requireNonNull(name);
            return this;
        }


        /**
         * Sets the item's amount.
         *
         * @param amount The amount.
         * @throws IllegalArgumentException if the amount is less than one.
         */
        public @NotNull Item amount(int amount) {
            if (amount < 1) {
                throw new IllegalArgumentException("Amount must be at least 1");
            }

            this.amount = amount;
            return this;
        }


        /**
         * Adds lore lines to the item.
         *
         * @param lore The lore lines.
         */
        public @NotNull Item lore(@NotNull String... lore) {
            Objects.requireNonNull(lore);

            for (String line : lore) {
                Objects.requireNonNull(line);
            }

            for (String line : lore) {
                this.lore.add(Component.text(line));
            }

            return this;
        }

        /**
         * Adds lore lines to the item.
         *
         * @param lines The lore components.
         */
        public @NotNull Item lore(@NotNull Component... lines) {
            Objects.requireNonNull(lines);

            for (Component line : lines) {
                Objects.requireNonNull(line);
            }

            this.lore.addAll(List.of(lines));
            return this;
        }


        /**
         * Configures the item's appearance.
         *
         * @param consumer The appearance configuration.
         */
        public @NotNull Item appearance(@NotNull Consumer<Appearance> consumer) {
            Objects.requireNonNull(consumer).accept(this.appearance);
            return this;
        }

        /**
         * Configures the item's enchantments.
         *
         * @param consumer The enchantment configuration.
         */
        public @NotNull Item enchantments(@NotNull Consumer<Enchantments> consumer) {
            Objects.requireNonNull(consumer).accept(this.enchantments);
            return this;
        }


        /**
         * Makes the item unbreakable.
         */
        public @NotNull Item unbreakable() {
            this.unbreakable = true;
            return this;
        }

        /**
         * Sets the item's damage.
         *
         * @param damage The damage amount.
         * @throws IllegalArgumentException if damage is negative.
         */
        public @NotNull Item damage(int damage) {
            if (damage < 0) {
                throw new IllegalArgumentException("Damage cannot be negative");
            }

            this.damage = damage;
            return this;
        }

        /**
         * Hides the item's tooltip.
         */
        public @NotNull Item hideTooltip() {
            this.hideTooltip = true;
            return this;
        }

        /**
         * Allows enchantments that would normally be considered unsafe.
         *
         * <p>This allows enchantments to bypass normal compatibility
         * and level restrictions.</p>
         */
        public @NotNull Item allowUnsafeEnchantments() {
            this.unsafeEnchantments = true;
            return this;
        }


        /**
         * Builds the configured item.
         *
         * @return The resulting ItemStack.
         */
        public @NotNull ItemStack build() {
            ItemStack item = new ItemStack(this.material);
            ItemMeta meta = item.getItemMeta();

            applyBasicProperties(meta);
            applyBasicAppearance(meta);
            applyMiscProperties(meta);

            item.setItemMeta(meta);
            item.setAmount(this.amount);

            return item;
        }


        private void applyBasicProperties(@NotNull ItemMeta meta) {
            if (this.name != null) {
                meta.displayName(this.name);
            }

            if (!this.lore.isEmpty()) {
                meta.lore(this.lore);
            }
        }


        @SuppressWarnings("UnstableApiUsage")
        private void applyBasicAppearance(@NotNull ItemMeta meta) {
            if (this.appearance.itemFlags.length > 0) {
                meta.addItemFlags(this.appearance.itemFlags);
            }

            if (!this.appearance.modelData.hasData()) {
                return;
            }

            CustomModelDataComponent customModelData =
                    meta.getCustomModelDataComponent();

            customModelData.setFloats(this.appearance.modelData.floats);
            customModelData.setFlags(this.appearance.modelData.flags);
            customModelData.setStrings(this.appearance.modelData.strings);
            customModelData.setColors(this.appearance.modelData.colors);

            meta.setCustomModelDataComponent(customModelData);
        }


        private void applyMiscProperties(@NotNull ItemMeta meta) {
            meta.setUnbreakable(this.unbreakable);
            meta.setHideTooltip(this.hideTooltip);

            if (this.damage != null) {
                if (!(meta instanceof Damageable damageable)) {
                    throw new IllegalArgumentException(
                            "Material %s does not support damage".formatted(this.material)
                    );
                }

                damageable.setDamage(this.damage);
            }

            for (Map.Entry<Enchantment, Integer> entry : this.enchantments.enchants.entrySet()) {
                boolean added = meta.addEnchant(
                        entry.getKey(),
                        entry.getValue(),
                        this.unsafeEnchantments
                );

                if (!added) {
                    throw new IllegalArgumentException(
                            "Enchantment %s cannot be applied to %s at level %s"
                                    .formatted(
                                            entry.getKey(),
                                            this.material,
                                            entry.getValue()
                                    )
                    );
                }
            }
        }


        // Appearance Configuration

        public static final class Appearance {
            private ItemFlag[] itemFlags = new ItemFlag[0];
            private final ModelData modelData = new ModelData();

            /**
             * Sets the item's flags.
             *
             * <p>Calling this method again replaces previously configured flags.</p>
             *
             * @param itemFlags The flags to apply.
             */
            public @NotNull Appearance flags(@NotNull ItemFlag... itemFlags) {
                Objects.requireNonNull(itemFlags);

                ItemFlag[] copy = itemFlags.clone();

                for (ItemFlag flag : copy) {
                    Objects.requireNonNull(flag);
                }

                this.itemFlags = copy;
                return this;
            }

            /**
             * Configures custom model data.
             *
             * @param consumer The model data configuration.
             */
            public @NotNull Appearance modelData(@NotNull Consumer<ModelData> consumer) {
                Objects.requireNonNull(consumer).accept(this.modelData);
                return this;
            }
        }


        // Custom Model Data Configuration

        public static final class ModelData {
            private final List<Float> floats = new ArrayList<>();
            private final List<Boolean> flags = new ArrayList<>();
            private final List<String> strings = new ArrayList<>();
            private final List<Color> colors = new ArrayList<>();

            private boolean hasData() {
                return !floats.isEmpty()
                        || !flags.isEmpty()
                        || !strings.isEmpty()
                        || !colors.isEmpty();
            }

            public @NotNull ModelData floats(float... values) {
                Objects.requireNonNull(values);

                for (float value : values) {
                    this.floats.add(value);
                }

                return this;
            }

            public @NotNull ModelData flags(boolean... values) {
                Objects.requireNonNull(values);

                for (boolean value : values) {
                    this.flags.add(value);
                }

                return this;
            }

            public @NotNull ModelData strings(@NotNull String... values) {
                Objects.requireNonNull(values);

                for (String value : values) {
                    Objects.requireNonNull(value);
                }

                this.strings.addAll(List.of(values));
                return this;
            }

            public @NotNull ModelData colors(@NotNull Color... values) {
                Objects.requireNonNull(values);

                for (Color value : values) {
                    Objects.requireNonNull(value);
                }

                this.colors.addAll(List.of(values));
                return this;
            }
        }


        // Enchantment Configuration

        public static final class Enchantments {
            private final Map<Enchantment, Integer> enchants = new HashMap<>();

            /**
             * Adds an enchantment.
             *
             * @param enchant The enchantment.
             * @param level The enchantment level.
             * @throws IllegalArgumentException if the level is less than one.
             */
            public @NotNull Enchantments add(
                    @NotNull Enchantment enchant,
                    int level
            ) {
                Objects.requireNonNull(enchant);

                if (level < 1) {
                    throw new IllegalArgumentException(
                            "Enchantment level must be at least 1"
                    );
                }

                this.enchants.put(enchant, level);
                return this;
            }
        }
    }
}
