package de.texturemod;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class TextureScreen extends Screen {
    private static final int CELL = 38;

    private final List<Button> cells = new ArrayList<>();
    private String status = "PNG-Dateien in dieses Fenster ziehen";
    private int row = 0;
    private int columns, rows;

    public TextureScreen() {
        super(Component.literal("Meine Texturen"));
    }

    @Override
    protected void init() {
        cells.clear();
        addRenderableWidget(Button.builder(Component.literal("Zu"), b -> onClose())
                .bounds(width - 52, 6, 44, 20).build());

        columns = Math.max(1, (width - 20) / CELL);
        rows = Math.max(1, (height - 44) / CELL);
        int left = (width - columns * CELL) / 2;
        int max = Math.max(0, (Textures.entries.size() + columns - 1) / columns - rows);
        row = Math.min(row, max);

        for (int i = row * columns; i < Math.min(Textures.entries.size(), (row + rows) * columns); i++) {
            Textures.Entry e = Textures.entries.get(i);
            int n = i - row * columns;
            Button b = Button.builder(Component.empty(),
                            x -> minecraft.setScreen(new DetailScreen(this, e)))
                    .bounds(left + n % columns * CELL, 40 + n / columns * CELL, CELL - 2, CELL - 2)
                    .build();
            b.setTooltip(Tooltip.create(Component.literal(
                    e.file + " > " + (e.target.isEmpty() ? "kein Ziel" : e.target))));
            cells.add(addRenderableWidget(b));
        }
    }

    @Override
    public void onFilesDrop(List<Path> paths) {
        int count = 0;
        for (Path p : paths) {
            String fileName = p.getFileName().toString().toLowerCase(Locale.ROOT);
            if (!fileName.endsWith(".png")) continue;
            String target = guess(fileName);
            try {
                if (target.isEmpty()) {
                    Textures.add(p, "");
                } else {
                    Textures.replace(p, target);
                }
                count++;
            } catch (IOException ex) {
                status = "Fehler: " + ex.getMessage();
            }
        }
        if (count > 0) {
            status = count + " Textur(en) hinzugefügt";
            try {
                Textures.apply(minecraft);
            } catch (IOException ex) {
                status = "Fehler: " + ex.getMessage();
            }
        }
        rebuildWidgets();
    }

    // Heisst die Datei wie eine Minecraft-Textur, wird das Ziel automatisch gesetzt
    private String guess(String fileName) {
        for (String folder : new String[]{"item", "block", "entity"}) {
            var found = minecraft.getResourceManager().listResources("textures/" + folder,
                    id -> id.getNamespace().equals("minecraft") && id.getPath().endsWith("/" + fileName));
            for (var id : found.keySet()) {
                String path = id.getPath();
                return path.substring("textures/".length(), path.length() - 4);
            }
        }
        return "";
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        row = Math.max(0, row - (int) Math.signum(scrollY));
        rebuildWidgets();
        return true;
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.fill(0, 0, width, height, Theme.BACKGROUND);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        Theme.draw(this, g, font, mouseX, mouseY);
        for (int i = 0; i < cells.size(); i++) {
            Textures.Entry e = Textures.entries.get(row * columns + i);
            Button b = cells.get(i);
            Preview.draw(g, Preview.get(e), b.getX() + 2, b.getY() + 2, 32);
            if (e.enabled) g.fill(b.getX(), b.getY() + 34, b.getX() + 36, b.getY() + 36, Theme.RED);
        }
        g.drawString(font, status, 8, 12, Theme.WHITE);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
