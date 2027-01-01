package de.namecolor;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.awt.Color;

public class ColorScreen extends Screen {
    private static final int COLUMNS = 16;
    private static final int CELL_W = 16;
    private static final int CELL_H = 14;
    private static final int MAX_FAVORITES = COLUMNS * 9;
    private static final float[][] SHADES = {
            {0.25f, 1.0f}, {0.45f, 1.0f}, {0.70f, 1.0f}, {1.0f, 1.0f},
            {1.0f, 0.80f}, {1.0f, 0.60f}, {0.60f, 0.70f}, {1.0f, 0.40f}
    };

    private boolean favoritesTab = false;
    private Button preview;
    private Button favoriteButton;
    private EditBox hexField;

    public ColorScreen() {
        super(Component.literal("ChromaTag"));
    }

    @Override
    protected void init() {
        int left = (width - COLUMNS * CELL_W) / 2;
        int top = Math.max(2, height / 2 - 112);

        Button colorsTab = addRenderableWidget(Button.builder(Component.literal("Farben"), b -> showTab(false))
                .bounds(left, top, 127, 20).build());
        Button favTab = addRenderableWidget(Button.builder(Component.literal("\u2605 Favoriten"), b -> showTab(true))
                .bounds(left + 129, top, 127, 20).build());
        colorsTab.active = favoritesTab;
        favTab.active = !favoritesTab;

        preview = addRenderableWidget(Button.builder(Component.empty(), b -> {})
                .bounds(left, top + 24, 150, 20).build());
        favoriteButton = addRenderableWidget(Button.builder(Component.empty(), b -> toggleFavorite())
                .bounds(left + 154, top + 24, 102, 20).build());

        int paletteTop = top + 48;
        if (favoritesTab) {
            for (int i = 0; i < Math.min(MAX_FAVORITES, Config.data.favorites.size()); i++) {
                addSwatch(left + i % COLUMNS * CELL_W, paletteTop + i / COLUMNS * CELL_H,
                        Config.data.favorites.get(i));
            }
            if (Config.data.favorites.isEmpty()) {
                addRenderableWidget(Button.builder(Component.literal("Noch keine Favoriten"), b -> {})
                        .bounds(left, paletteTop + 40, COLUMNS * CELL_W, 20).build()).active = false;
            }
        } else {
            for (int row = 0; row < SHADES.length; row++) {
                for (int col = 0; col < COLUMNS; col++) {
                    int rgb = Color.HSBtoRGB(col / (float) COLUMNS, SHADES[row][0], SHADES[row][1]) & 0xFFFFFF;
                    addSwatch(left + col * CELL_W, paletteTop + row * CELL_H, rgb);
                }
            }
            for (int col = 0; col < COLUMNS; col++) {
                int v = 255 - col * 17;
                addSwatch(left + col * CELL_W, paletteTop + SHADES.length * CELL_H, (v << 16) | (v << 8) | v);
            }
        }

        int bottom = paletteTop + 9 * CELL_H + 4;

        hexField = new EditBox(font, left, bottom, 70, 20, Component.literal("Hex"));
        hexField.setMaxLength(7);
        hexField.setValue(hex(Config.data.color));
        hexField.setResponder(value -> {
            String s = value.startsWith("#") ? value.substring(1) : value;
            if (s.matches("[0-9a-fA-F]{6}")) {
                Config.data.color = Integer.parseInt(s, 16);
                updateLabels();
            }
        });
        addRenderableWidget(hexField);

        addRenderableWidget(Button.builder(toggleText(), b -> {
            Config.data.enabled = !Config.data.enabled;
            b.setMessage(toggleText());
            updateLabels();
        }).bounds(left + 76, bottom, 90, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Fertig"), b -> onClose())
                .bounds(left + 172, bottom, 84, 20).build());

        updateLabels();
    }

    private void showTab(boolean favorites) {
        favoritesTab = favorites;
        rebuildWidgets();
    }

    private void toggleFavorite() {
        Integer color = Config.data.color;
        if (!Config.data.favorites.remove(color) && Config.data.favorites.size() < MAX_FAVORITES) {
            Config.data.favorites.add(color);
        }
        Config.save();
        rebuildWidgets();
    }

    private void addSwatch(int x, int y, int rgb) {
        addRenderableWidget(Button.builder(Component.literal("\u2588").withColor(rgb), b -> {
            Config.data.color = rgb;
            hexField.setValue(hex(rgb));
            updateLabels();
        }).bounds(x, y, CELL_W, CELL_H).build());
    }

    private void updateLabels() {
        preview.setMessage(Config.recolor(Component.literal(minecraft.getUser().getName())));
        boolean saved = Config.data.favorites.contains(Config.data.color);
        favoriteButton.setMessage(Component.literal(saved ? "\u2605 Entfernen" : "\u2606 Merken"));
    }

    private static Component toggleText() {
        return Component.literal(Config.data.enabled ? "Farbe: AN" : "Farbe: AUS");
    }

    private static String hex(int rgb) {
        return String.format("#%06X", rgb);
    }

    @Override
    public void removed() {
        Config.save();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
