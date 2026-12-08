package ru.warehousebot.sort;

import net.minecraft.client.MinecraftClient;

/**
 * Safe starter state machine.
 *
 * This initial build deliberately does not automate movement, container opening,
 * or repeated inventory transfers on multiplayer servers. Those actions must only
 * be enabled in worlds/servers where automation is explicitly permitted.
 */
public final class SortingAssistant {
    public enum State { IDLE, READY, PAUSED, STOPPED }

    private State state = State.IDLE;
    private String status = "Ready";

    public void toggle(MinecraftClient client) {
        if (state == State.IDLE || state == State.STOPPED) {
            state = State.READY;
            status = "Assistant ready. Open a container to inspect its contents.";
            if (client.player != null) {
                client.player.sendMessage(
                        net.minecraft.text.Text.literal("[WarehouseBot] " + status),
                        false
                );
            }
        } else if (state == State.READY) {
            state = State.PAUSED;
            status = "Paused";
        } else if (state == State.PAUSED) {
            state = State.READY;
            status = "Ready";
        }
    }

    public void stop(String reason) {
        state = State.STOPPED;
        status = reason;
    }

    public void tick(MinecraftClient client) {
        // Reserved for permitted-world scanning and preview logic.
    }

    public State getState() { return state; }
    public String getStatus() { return status; }
}
