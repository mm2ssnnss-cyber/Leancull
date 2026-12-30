package dev.leancull.gui;

import dev.leancull.config.ConfigManager;
import dev.leancull.config.ModConfig;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;

/** Built from vanilla widgets only, so no config library is needed. */
public final class ConfigScreen extends Screen {
    private final Screen parent;

    public ConfigScreen(Screen parent) {
        super(Component.literal("LeanCull settings"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        ModConfig c = ConfigManager.get();
        int x = width / 2 - 155;
        addRenderableWidget(new StringWidget(x, 8, 310, 20, title, font));
        toggle(x, 32, "Cull entities", c.cullEntities, v -> c.cullEntities = v);
        toggle(x + 160, 32, "Cull block entities", c.cullBlockEntities, v -> c.cullBlockEntities = v);
        number(x, 56, "Screen margin (degrees)", (int) c.marginDegrees, v -> c.marginDegrees = v);
        number(x, 80, "Never cull within (blocks)", (int) c.safeDistance, v -> c.safeDistance = v);
        number(x, 104, "Players per chunk (-1 = all)", c.globalPlayerCap, v -> c.globalPlayerCap = v);
        number(x, 128, "Render distance cap (0 = off)", c.renderDistanceCap, v -> c.renderDistanceCap = v);
        addRenderableWidget(Button.builder(Component.literal("Per-server player caps..."),
                b -> minecraft.gui.setScreen(new ServerCapsScreen(this))).bounds(x, 156, 310, 20).build());
        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, b -> onClose())
                .bounds(x, 184, 310, 20).build());
    }

    private void toggle(int x, int y, String label, boolean initial, Consumer<Boolean> setter) {
        boolean[] value = {initial};
        addRenderableWidget(Button.builder(text(label, initial), b -> {
            value[0] = !value[0];
            setter.accept(value[0]);
            b.setMessage(text(label, value[0]));
        }).bounds(x, y, 150, 20).build());
    }

    private static Component text(String label, boolean on) {
        return Component.literal(label + ": " + (on ? "ON" : "OFF"));
    }

    private void number(int x, int y, String label, int initial, Consumer<Integer> setter) {
        addRenderableWidget(new StringWidget(x, y, 230, 20, Component.literal(label), font));
        EditBox box = new EditBox(font, x + 240, y, 70, 20, Component.literal(label));
        box.setValue(Integer.toString(initial));
        box.setResponder(s -> {
            try {
                setter.accept(Integer.parseInt(s.trim()));
            } catch (NumberFormatException ignored) {
                // half-typed input: keep the last valid value
            }
        });
        addRenderableWidget(box);
    }

    @Override
    public void onClose() {
        ConfigManager.save(); // saving on close also clamps out-of-range numbers
        minecraft.gui.setScreen(parent);
    }
}
