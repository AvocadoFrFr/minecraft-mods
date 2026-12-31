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
    // {Saettigung, Helligkeit} pro Reihe
    private static final float[][] SHADES = {
            {0.25f, 1.0f}, {0.45f, 1.0f}, {0.70f, 1.0f}, {1.0f, 1.0f},
            {1.0f, 0.80f}, {1.0f, 0.60f}, {0.60f, 0.70f}, {1.0f, 0.40f}
    };

    private Button preview;
    private EditBox hexField;

    public ColorScreen() {
        super(Component.literal("NameColor"));
    }

    @Override
    protected void init() {
        int left = (width - COLUMNS * CELL_W) / 2;
        int top = Math.max(5, height / 2 - 100);

        preview = addRenderableWidget(Button.builder(Component.empty(), b -> {})
                .bounds(left, top, COLUMNS * CELL_W, 20).build());

        int paletteTop = top + 26;
        for (int row = 0; row < SHADES.length; row++) {
            for (int col = 0; col < COLUMNS; col++) {
                int rgb = Color.HSBtoRGB(col / (float) COLUMNS, SHADES[row][0], SHADES[row][1]) & 0xFFFFFF;
                addSwatch(left + col * CELL_W, paletteTop + row * CELL_H, rgb);
            }
        }
        // Letzte Reihe: Weiss bis Schwarz
        for (int col = 0; col < COLUMNS; col++) {
            int v = 255 - col * 17;
            addSwatch(left + col * CELL_W, paletteTop + SHADES.length * CELL_H, (v << 16) | (v << 8) | v);
        }

        int bottom = paletteTop + (SHADES.length + 1) * CELL_H + 6;

        hexField = new EditBox(font, left, bottom, 70, 20, Component.literal("Hex"));
        hexField.setMaxLength(7);
        hexField.setValue(hex(Config.data.color));
        hexField.setResponder(value -> {
            String s = value.startsWith("#") ? value.substring(1) : value;
            if (s.matches("[0-9a-fA-F]{6}")) {
                Config.data.color = Integer.parseInt(s, 16);
                updatePreview();
            }
        });
        addRenderableWidget(hexField);

        addRenderableWidget(Button.builder(toggleText(), b -> {
            Config.data.enabled = !Config.data.enabled;
            b.setMessage(toggleText());
            updatePreview();
        }).bounds(left + 76, bottom, 90, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Fertig"), b -> onClose())
                .bounds(left + 172, bottom, 84, 20).build());

        updatePreview();
    }

    private void addSwatch(int x, int y, int rgb) {
        addRenderableWidget(Button.builder(Component.literal("\u2588").withColor(rgb), b -> {
            Config.data.color = rgb;
            hexField.setValue(hex(rgb));
            updatePreview();
        }).bounds(x, y, CELL_W, CELL_H).build());
    }

    private void updatePreview() {
        String name = minecraft.getUser().getName();
        preview.setMessage(Config.recolor(Component.literal(name)));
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
