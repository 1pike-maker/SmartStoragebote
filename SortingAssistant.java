package ru.warehousebot.sort;

import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.ShulkerBoxScreenHandler;
import net.minecraft.text.Text;

import java.util.EnumMap;
import java.util.Map;

public final class SortingAssistant {

    public enum State {
        IDLE, READY, PAUSED, STOPPED
    }

    private State state = State.IDLE;
    private String status = "Ready";
    private int lastPreviewSyncId = -1;

    public void toggle(MinecraftClient client) {
        if (state == State.IDLE || state == State.STOPPED) {
            state = State.READY;
            lastPreviewSyncId = -1;
            status = "Assistant ready. Open your chest or shulker.";

        } else if (state == State.READY) {
            state = State.PAUSED;
            status = "Paused";

        } else if (state == State.PAUSED) {
            state = State.READY;
            lastPreviewSyncId = -1;
            status = "Ready";
        }

        message(client, status);
    }

    public void stop(String reason) {
        state = State.STOPPED;
        status = reason;
        lastPreviewSyncId = -1;
    }

    public void tick(MinecraftClient client) {
        if (state != State.READY || client.player == null) {
            return;
        }

        ScreenHandler handler = client.player.currentScreenHandler;

        boolean supported =
                handler instanceof GenericContainerScreenHandler
                || handler instanceof ShulkerBoxScreenHandler;

        if (!supported) {
            lastPreviewSyncId = -1;
            return;
        }

        if (handler.syncId == lastPreviewSyncId) {
            return;
        }

        lastPreviewSyncId = handler.syncId;
        showPreview(client, handler);
    }

    private void showPreview(
            MinecraftClient client,
            ScreenHandler handler
    ) {
        var stacks = handler.getStacks();

        // The last 36 slots belong to the player's inventory.
        int containerSlots = stacks.size() - 36;

        if (containerSlots <= 0) {
            message(client, "Could not detect container slots.");
            return;
        }

        Map<ItemClassifier.Category, Integer> totals =
                new EnumMap<>(ItemClassifier.Category.class);

        for (int i = 0; i < containerSlots; i++) {
            ItemStack stack = stacks.get(i);

            if (stack == null || stack.isEmpty()) {
                continue;
            }

            ItemClassifier.Category category =
                    ItemClassifier.classify(stack);

            totals.merge(category, stack.getCount(), Integer::sum);
        }

        StringBuilder result = new StringBuilder();
        result.append("Container analysis:");

        if (totals.isEmpty()) {
            result.append("\nThe container is empty.");
        } else {
            for (var entry : totals.entrySet()) {
                result.append("\n")
                        .append(categoryName(entry.getKey()))
                        .append(": ")
                        .append(entry.getValue());
            }
        }

        message(client, result.toString());
    }

    private String categoryName(ItemClassifier.Category category) {
        return switch (category) {
            case FUNTIME_SPHERES -> "FunTime spheres";
            case FUNTIME_TALISMANS -> "Talismans";
            case FUNTIME_SPECIAL -> "Special items";
            case WEAPONS -> "Weapons";
            case TOOLS -> "Tools";
            case ARMOR -> "Armor";
            case VALUABLES -> "Valuables";
            case ORES_AND_INGOTS -> "Ores and ingots";
            case BLOCKS -> "Blocks";
            case FOOD -> "Food";
            case PLANTS_AND_MATERIALS -> "Plants and materials";
            case OTHER -> "Other";
            case UNKNOWN -> "Unknown";
        };
    }

    private void message(MinecraftClient client, String text) {
        if (client.player != null) {client.player.sendMessage(
                    Text.literal("[WarehouseBot] " + text),
                    false
            );
        }
    }

    public State getState() {
        return state;
    }

    public String getStatus() {
        return status;
    }
}
