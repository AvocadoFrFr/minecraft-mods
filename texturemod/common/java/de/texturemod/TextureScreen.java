package de.texturemod;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.world.entity.MobCategory;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class TextureScreen extends Screen {
    private static final String[] TABS = {"Alle", "Blöcke", "Items", "Mobs", "GUI", "Entities", "Himmel"};
    private static final int CELL = 30;

    private record Tex(String target, int tab, Resource original) {}

    private final List<Tex> all = new ArrayList<>();
    private final List<Tex> shown = new ArrayList<>();
    private final List<Button> cells = new ArrayList<>();
    private int tab = 0;
    private int row = 0;
    private String search = "";
    private int columns, rows, gridX, gridY;

    public TextureScreen() {
        super(Component.literal("Meine Texturen"));
    }

    @Override
    protected void init() {
        if (all.isEmpty()) collect();
        cells.clear();

        int tabW = Math.min(56, (width - 70) / TABS.length);
        for (int i = 0; i < TABS.length; i++) {
            final int index = i;
            Button b = addRenderableWidget(Button.builder(Component.literal(TABS[i]), x -> {
                tab = index;
                row = 0;
                rebuildWidgets();
            }).bounds(8 + i * tabW, 6, tabW - 2, 20).build());
            b.active = i != tab;
        }
        addRenderableWidget(Button.builder(Component.literal("Zu"), b -> onClose())
                .bounds(width - 52, 6, 44, 20).build());

        EditBox box = new EditBox(font, width / 2 - 75, 32, 150, 18, Component.literal("Suche"));
        box.setHint(Component.literal("Suchen..."));
        box.setValue(search);
        box.setResponder(v -> {
            search = v;
            row = 0;
            filter();
        });
        addRenderableWidget(box);

        columns = Math.max(1, (width - 20) / CELL);
        rows = Math.max(1, (height - 62) / CELL);
        gridX = (width - columns * CELL) / 2;
        gridY = 56;
        for (int i = 0; i < columns * rows; i++) {
            final int index = i;
            cells.add(addRenderableWidget(Button.builder(Component.empty(), b -> open(index))
                    .bounds(gridX + i % columns * CELL, gridY + i / columns * CELL, CELL - 2, CELL - 2)
                    .build()));
        }
        filter();
    }

    private void collect() {
        Set<String> mobs = new HashSet<>();
        for (var type : BuiltInRegistries.ENTITY_TYPE) {
            if (type.getCategory() != MobCategory.MISC) {
                mobs.add(BuiltInRegistries.ENTITY_TYPE.getKey(type).getPath());
            }
        }
        String[] folders = {"block", "item", "entity", "gui", "environment"};
        for (String folder : folders) {
            var found = minecraft.getResourceManager().listResourceStacks(
                    "textures/" + folder, id -> id.getPath().endsWith(".png"));
            for (var result : found.entrySet()) {
                if (!result.getKey().getNamespace().equals("minecraft")) continue;
                String path = result.getKey().getPath();
                String target = path.substring("textures/".length(), path.length() - 4);
                int category = switch (folder) {
                    case "block" -> 1;
                    case "item" -> 2;
                    case "gui" -> 4;
                    case "environment" -> 6;
                    default -> mobs.contains(target.split("/")[1]) ? 3 : 5;
                };
                // Der unterste Eintrag ist die Original-Textur
                all.add(new Tex(target, category, result.getValue().get(0)));
            }
        }
        all.sort(Comparator.comparingInt(Tex::tab).thenComparing(Tex::target));
    }

    private void filter() {
        shown.clear();
        String query = search.toLowerCase(Locale.ROOT).trim().replace(' ', '_');
        for (Tex t : all) {
            if ((tab == 0 || t.tab() == tab) && t.target().contains(query)) shown.add(t);
        }
        update();
    }

    private void update() {
        for (int i = 0; i < cells.size(); i++) {
            int n = row * columns + i;
            Button b = cells.get(i);
            b.visible = n < shown.size();
            if (b.visible) b.setTooltip(Tooltip.create(Component.literal(shown.get(n).target())));
        }
    }

    private void open(int index) {
        int n = row * columns + index;
        if (n < shown.size()) {
            Tex t = shown.get(n);
            minecraft.setScreen(new DetailScreen(this, t.target(), t.original()));
        }
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        int max = Math.max(0, (shown.size() + columns - 1) / columns - rows);
        row = Math.max(0, Math.min(max, row - (int) Math.signum(scrollY)));
        update();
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
            int n = row * columns + i;
            if (n >= shown.size()) break;
            Tex t = shown.get(n);
            Button b = cells.get(i);
            Preview.draw(g, Preview.get(t.target(), t.original()), b.getX() + 2, b.getY() + 2, 1);
            Textures.Entry e = Textures.find(t.target());
            if (e != null && e.enabled) {
                // Rote Markierung = von dir ersetzt
                g.fill(b.getX(), b.getY() + CELL - 4, b.getX() + CELL - 2, b.getY() + CELL - 2, Theme.RED);
            }
        }
        g.drawString(font, shown.size() + " Texturen", 8, 37, Theme.LIGHT_GRAY);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
