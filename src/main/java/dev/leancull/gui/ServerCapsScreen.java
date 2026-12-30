package dev.leancull.gui;

import dev.leancull.config.ConfigManager;
import dev.leancull.config.ModConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Add, edit (click an entry) and remove per-server caps. */
public final class ServerCapsScreen extends Screen {
    private static final int PER_PAGE = 5;
    private final Screen parent;
    private String address = "";
    private String cap = "10";
    private int page;

    public ServerCapsScreen(Screen parent) {
        super(Component.literal("Per-server player caps"));
        this.parent = parent;
        ServerData current = Minecraft.getInstance().getCurrentServer();
        if (current != null) address = current.ip;
    }

    @Override
    protected void init() {
        Map<String, Integer> caps = ConfigManager.get().serverCaps;
        int x = width / 2 - 155;
        addRenderableWidget(new StringWidget(x, 8, 310, 20, title, font));

        EditBox addressBox = new EditBox(font, x, 32, 190, 20, Component.literal("Server address"));
        addressBox.setMaxLength(255);
        addressBox.setValue(address);
        addressBox.setResponder(s -> address = s);
        addRenderableWidget(addressBox);

        EditBox capBox = new EditBox(font, x + 195, 32, 50, 20, Component.literal("Cap"));
        capBox.setValue(cap);
        capBox.setResponder(s -> cap = s);
        addRenderableWidget(capBox);

        addRenderableWidget(Button.builder(Component.literal("Save"), b -> {
            try {
                String key = ModConfig.normalizeAddress(address);
                if (!key.isEmpty()) {
                    caps.put(key, Math.max(ModConfig.UNLIMITED, Integer.parseInt(cap.trim())));
                    ConfigManager.save();
                    rebuildWidgets();
                }
            } catch (NumberFormatException ignored) {
                // leave the fields as they are so the user can fix them
            }
        }).bounds(x + 250, 32, 60, 20).build());

        // save() replaces the map while sanitising, so read it fresh
        Map<String, Integer> current = ConfigManager.get().serverCaps;
        List<String> keys = new ArrayList<>(current.keySet());
        int pages = Math.max(1, (keys.size() + PER_PAGE - 1) / PER_PAGE);
        page = Math.min(page, pages - 1);
        for (int i = page * PER_PAGE, y = 58; i < Math.min(keys.size(), (page + 1) * PER_PAGE); i++, y += 22) {
            String key = keys.get(i);
            int value = current.get(key);
            addRenderableWidget(Button.builder(Component.literal(key + " : " + value), b -> {
                address = key;
                cap = Integer.toString(value);
                rebuildWidgets();
            }).bounds(x, y, 245, 20).build());
            addRenderableWidget(Button.builder(Component.literal("Remove"), b -> {
                ConfigManager.get().serverCaps.remove(key);
                ConfigManager.save();
                rebuildWidgets();
            }).bounds(x + 250, y, 60, 20).build());
        }

        addRenderableWidget(Button.builder(Component.literal("Page " + (page + 1) + "/" + pages), b -> {
            page = (page + 1) % pages;
            rebuildWidgets();
        }).bounds(x, 172, 150, 20).build());
        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, b -> onClose())
                .bounds(x + 160, 172, 150, 20).build());
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(parent);
    }
}
