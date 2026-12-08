package ru.warehousebot.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

public final class BotConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("warehousebot.json");

    public boolean ignoreEnderChests = true;
    public boolean moveItemsAutomatically = false;
    public int scanRadius = 6;
    public Map<String, String> customNameRules = new LinkedHashMap<>();

    private static BotConfig current = new BotConfig();

    private BotConfig() {
        customNameRules.put("сфера", "funtime_spheres");
        customNameRules.put("талисман", "funtime_talismans");
    }

    public static BotConfig get() {
        return current;
    }

    public static void load() {
        try {
            if (Files.exists(FILE)) {
                current = GSON.fromJson(Files.readString(FILE), BotConfig.class);
                if (current == null) current = new BotConfig();
            } else {
                save();
            }
        } catch (IOException | RuntimeException exception) {
            current = new BotConfig();
            System.err.println("[WarehouseBot] Could not load config: " + exception.getMessage());
        }
    }

    public static void save() {
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, GSON.toJson(current));
        } catch (IOException exception) {
            System.err.println("[WarehouseBot] Could not save config: " + exception.getMessage());
        }
    }
}
