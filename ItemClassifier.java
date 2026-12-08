package ru.warehousebot.sort;

import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

import java.util.Locale;

public final class ItemClassifier {
    public enum Category {
        FUNTIME_SPHERES,
        FUNTIME_TALISMANS,
        FUNTIME_SPECIAL,
        WEAPONS,
        TOOLS,
        ARMOR,
        VALUABLES,
        ORES_AND_INGOTS,
        BLOCKS,
        FOOD,
        PLANTS_AND_MATERIALS,
        OTHER,
        UNKNOWN
    }

    private ItemClassifier() {}

    /**
     * Conservative starter classifier. Server-specific custom item identity can vary;
     * extend this with verified item IDs and visible custom names from the target server.
     */
    public static Category classify(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return Category.UNKNOWN;

        String id = Registries.ITEM.getId(stack.getItem()).toString().toLowerCase(Locale.ROOT);
        String name = stack.getName().getString().toLowerCase(Locale.ROOT);
        String searchable = id + " " + name;

        if (contains(searchable, "сфера", "sphere")) return Category.FUNTIME_SPHERES;
        if (contains(searchable, "талисман", "talisman")) return Category.FUNTIME_TALISMANS;

        if (contains(searchable, "дезориентация", "явная пыль", "трапка",
                "пласт", "снежок заморозка", "божья аура", "огненный шар")) {
            return Category.FUNTIME_SPECIAL;
        }

        if (contains(id, "sword", "bow", "crossbow", "trident", "mace")) return Category.WEAPONS;
        if (contains(id, "pickaxe", "axe", "shovel", "hoe", "shears", "fishing_rod")) return Category.TOOLS;
        if (contains(id, "helmet", "chestplate", "leggings", "boots", "shield")) return Category.ARMOR;
        if (contains(id, "diamond", "netherite", "emerald", "ancient_debris")) return Category.VALUABLES;
        if (contains(id, "ore", "ingot", "raw_")) return Category.ORES_AND_INGOTS;
        if (contains(id, "bread", "beef", "porkchop", "apple", "carrot", "potato", "stew")) return Category.FOOD;
        if (Registries.ITEM.getId(stack.getItem()).getPath().endsWith("_block")
                || contains(id, "stone", "dirt", "planks", "glass", "bricks")) return Category.BLOCKS;

        return Category.OTHER;
    }

    private static boolean contains(String value, String... needles) {
        for (String needle : needles) {
            if (value.contains(needle)) return true;
        }
        return false;
    }
}
