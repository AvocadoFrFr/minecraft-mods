package de.namecolor;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.awt.Color;
import java.util.List;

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
    private boolean outlineMode = false;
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

        Button colorsTab = addRenderableWidget(Button.builder(Component.literal("Colors"), x -> showTab(false))
                .bounds(left, top, 84, 20).build());
        Button favTab = addRenderableWidget(Button.builder(Component.literal("\u2605 Favorites"), x -> showTab(true))
                .bounds(left + 86, top, 84, 20).build());
        addRenderableWidget(Button.builder(Component.literal(outlineMode ? "Name" : "Outline"), x -> {
            outlineMode = !outlineMode;
            favoritesTab = false;
            rebuildWidgets();
        }).bounds(left + 172, top, 84, 20).build());
        colorsTab.active = favoritesTab;
        favTab.active = !favoritesTab;

        preview = addRenderableWidget(Button.builder(Component.empty(), b -> {})
                .bounds(left, top + 24, 150, 20).build());
        favoriteButton = addRenderableWidget(Button.builder(Component.empty(), b -> toggleFavorite())
                .bounds(left + 154, top + 24, 102, 20).build());

        int paletteTop = top + 48;
        if (favoritesTab) {
            for (int i = 0; i < Math.min(MAX_FAVORITES, favorites().size()); i++) {
                addSwatch(left + i % COLUMNS * CELL_W, paletteTop + i / COLUMNS * CELL_H,
                        favorites().get(i));
            }
            if (favorites().isEmpty()) {
                addRenderableWidget(Button.builder(Component.literal("No favorites yet"), b -> {})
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
        hexField.setValue(hex(current()));
        hexField.setResponder(value -> {
            String s = value.startsWith("#") ? value.substring(1) : value;
            if (s.matches("[0-9a-fA-F]{6}")) {
                select(Integer.parseInt(s, 16));
                updateLabels();
            }
        });
        addRenderableWidget(hexField);

        addRenderableWidget(Button.builder(toggleText(), b -> {
            if (outlineMode) {
                Config.data.outlineEnabled = !Config.data.outlineEnabled;
            } else {
                Config.data.enabled = !Config.data.enabled;
            }
            b.setMessage(toggleText());
            updateLabels();
        }).bounds(left + 76, bottom, 90, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose())
                .bounds(left + 172, bottom, 84, 20).build());

        updateLabels();
    }

    private void showTab(boolean favorites) {
        favoritesTab = favorites;
        rebuildWidgets();
    }

    private int current() {
        return outlineMode ? Config.data.outlineColor : Config.data.color;
    }

    private List<Integer> favorites() {
        return outlineMode ? Config.data.outlineFavorites : Config.data.favorites;
    }

    private void select(int rgb) {
        if (outlineMode) {
            Config.data.outlineColor = rgb;
            Config.data.outlineEnabled = true;
        } else {
            Config.data.color = rgb;
        }
    }

    private void toggleFavorite() {
        Integer color = current();
        if (!favorites().remove(color) && favorites().size() < MAX_FAVORITES) {
            favorites().add(color);
        }
        Config.save();
        rebuildWidgets();
    }

    private void addSwatch(int x, int y, int rgb) {
        addRenderableWidget(Button.builder(Component.literal("\u2588").withColor(rgb), b -> {
            select(rgb);
            hexField.setValue(hex(rgb));
            // Rebuild so the ON/OFF button stays correct
            rebuildWidgets();
        }).bounds(x, y, CELL_W, CELL_H).build());
    }

    private void updateLabels() {
        boolean saved = favorites().contains(current());
        favoriteButton.setMessage(Component.literal(saved ? "\u2605 Remove" : "\u2606 Save"));
    }

    private Component toggleText() {
        if (outlineMode) {
            return Component.literal(Config.data.outlineEnabled ? "Outline: ON" : "Outline: OFF");
        }
        return Component.literal(Config.data.enabled ? "Color: ON" : "Color: OFF");
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        // Draw the name preview on top of the preview button, including the outline
        String name = minecraft.getUser().getName();
        int x = preview.getX() + (preview.getWidth() - font.width(name)) / 2;
        int y = preview.getY() + 6;
        if (Config.data.outlineEnabled) {
            Component outline = Component.literal(name).withColor(Config.data.outlineColor);
            for (int dx = -1; dx <= 1; dx++) {
                for (int dy = -1; dy <= 1; dy++) {
                    if (dx != 0 || dy != 0) g.drawString(font, outline, x + dx, y + dy, 0xFFFFFFFF, false);
                }
            }
        }
        int color = Config.data.enabled ? Config.data.color : 0xFFFFFF;
        g.drawString(font, Component.literal(name).withColor(color), x, y, 0xFFFFFFFF, false);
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
