package dev.leancull;

import dev.leancull.config.ConfigManager;
import dev.leancull.cull.PlayerLimiter;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;

public final class LeanCullClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ConfigManager.load();
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            PlayerLimiter.tick(client);
            limitRenderDistance(client);
        });
    }

    /**
     * The one RAM setting with a large, predictable effect: fewer loaded sections and meshes.
     * It changes the vanilla option and does not restore it, so it is off by default.
     */
    private static void limitRenderDistance(Minecraft client) {
        int cap = ConfigManager.get().renderDistanceCap;
        if (cap > 0 && client.options.renderDistance().get() > cap) {
            client.options.renderDistance().set(cap);
        }
    }
}
