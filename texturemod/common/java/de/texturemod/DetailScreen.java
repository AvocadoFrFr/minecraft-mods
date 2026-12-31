package de.texturemod;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.resources.Resource;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;

public class DetailScreen extends Screen {
    private final Screen parent;
    private final String target;
    private final Resource original;
    private String status = "PNG-Datei in dieses Fenster ziehen";

    public DetailScreen(Screen parent, String target, Resource original) {
        super(Component.literal(target));
        this.parent = parent;
        this.target = target;
        this.original = original;
    }

    @Override
    protected void init() {
        int y = height / 2 + 50;
        Textures.Entry e = Textures.find(target);
        if (e != null) {
            addRenderableWidget(Button.builder(
                    Component.literal(e.enabled ? "Meine: AN" : "Meine: AUS"), b -> {
                        e.enabled = !e.enabled;
                        Textures.save();
                        apply();
                    }).bounds(width / 2 - 154, y, 100, 20).build());
            addRenderableWidget(Button.builder(Component.literal("Entfernen"), b -> {
                Textures.remove(e);
                apply();
            }).bounds(width / 2 - 50, y, 100, 20).build());
        }
        addRenderableWidget(Button.builder(Component.literal("Zurück"), b -> onClose())
                .bounds(width / 2 + 54, y, 100, 20).build());
    }

    private void apply() {
        try {
            Textures.apply(minecraft);
            status = "Angewendet";
        } catch (IOException ex) {
            status = "Fehler: " + ex.getMessage();
        }
        Preview.clear();
        rebuildWidgets();
    }

    @Override
    public void onFilesDrop(List<Path> paths) {
        for (Path p : paths) {
            if (!p.toString().toLowerCase(Locale.ROOT).endsWith(".png")) continue;
            try {
                Textures.replace(p, target);
                apply();
            } catch (IOException ex) {
                status = "Fehler: " + ex.getMessage();
            }
            return;
        }
        status = "Das ist keine PNG-Datei";
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.fill(0, 0, width, height, Theme.BACKGROUND);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        Theme.draw(this, g, font, mouseX, mouseY);
        int cx = width / 2;
        int cy = height / 2;
        Preview.Image image = Preview.get(target, original);
        g.fill(cx - 38, cy - 50, cx + 38, cy + 26, Theme.BUTTON);
        Preview.draw(g, image, cx - 36, cy - 48, 3);
        g.drawCenteredString(font, target, cx, cy - 76, 0xFFFFFFFF);
        g.drawCenteredString(font, "Größe: " + image.width() + " x " + image.height(), cx, cy - 64, Theme.LIGHT_GRAY);
        g.drawCenteredString(font, status, cx, cy + 34, Theme.WHITE);
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
