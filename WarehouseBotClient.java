package ru.warehousebot;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import ru.warehousebot.config.BotConfig;
import ru.warehousebot.sort.SortingAssistant;

public final class WarehouseBotClient implements ClientModInitializer {
    private static KeyBinding toggleKey;
    private static KeyBinding stopKey;
    private static SortingAssistant assistant;

    @id86240433 (@Override)
    public void onInitializeClient() {
        BotConfig.load();
        assistant = new SortingAssistant();

        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.warehousebot.toggle",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_P,
                KeyBinding.Category.MISC
        ));

        stopKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.warehousebot.stop",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_U,
                KeyBinding.Category.MISC
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleKey.wasPressed()) {
                assistant.toggle(client);
            }

            while (stopKey.wasPressed()) {
                assistant.stop("Stopped by user");
            }

            assistant.tick(client);
        });
    }
}
