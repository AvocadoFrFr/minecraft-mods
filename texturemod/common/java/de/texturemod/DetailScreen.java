package de.texturemod;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;

import java.io.IOException;
import java.util.Locale;

public class DetailScreen extends Screen {
    private final Screen parent;
    private final Textures.Entry entry;
    private String target;
    private String status = "Ziel eingeben oder Item in die Hand nehmen";

    public DetailScreen(Screen parent, Textures.Entry entry) {
        super(Component.literal(entry.file));
        this.parent = parent;
        this.entry = entry;
        this.target = entry.target;
    }

    @Override
    protected void init() {
        int x = width / 2 - 154;
        int y = height / 2 + 20;

        EditBox box = new EditBox(font, x, y, 204, 20, Component.literal("Ziel"));
        box.setMaxLength(100);
        box.setValue(target);
        box.setHint(Component.literal("z.B. item/diamond_sword"));
        box.setResponder(v -> target = v.trim().toLowerCase(Locale.ROOT));
        addRenderableWidget(box);
        button(x + 208, y, 100, "Aus Hand", this::fromHand);

        button(x, y + 26, 100, entry.enabled ? "Status: AN" : "Status: AUS", () -> use(!entry.enabled));
        button(x + 104, y + 26, 100, "Ziel setzen", () -> use(true));
        button(x + 208, y + 26, 100, "Entfernen", () -> {
            Textures.remove(entry);
            Preview.clear();
            apply();
            onClose();
        });
        button(x + 104, y + 52, 100, "Zurück", this::onClose);
    }

    private void button(int x, int y, int w, String text, Runnable action) {
        addRenderableWidget(Button.builder(Component.literal(text), b -> action.run())
                .bounds(x, y, w, 20).build());
    }

    private void fromHand() {
        if (minecraft.player == null) return;
        ItemStack stack = minecraft.player.getMainHandItem();
        if (stack.isEmpty()) {
            status = "Du hast nichts in der Hand";
        } else {
            var key = BuiltInRegistries.ITEM.getKey(stack.getItem());
            target = (stack.getItem() instanceof BlockItem ? "block/" : "item/") + key.getPath();
            status = "Jetzt auf Ziel setzen klicken";
        }
        rebuildWidgets();
    }

    private void use(boolean enabled) {
        if (!Textures.validTarget(target)) {
            status = "Bitte zuerst ein Ziel eingeben";
            return;
        }
        entry.target = target;
        entry.enabled = enabled;
        if (enabled) {
            for (Textures.Entry other : Textures.entries) {
                if (other != entry && other.target.equals(target)) other.enabled = false;
            }
        }
        Textures.save();
        status = "Gespeichert";
        apply();
        rebuildWidgets();
    }

    private void apply() {
        try {
            Textures.apply(minecraft);
        } catch (IOException ex) {
            status = "Fehler: " + ex.getMessage();
        }
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.fill(0, 0, width, height, Theme.BACKGROUND);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        Theme.draw(this, g, font, mouseX, mouseY);
        Preview.draw(g, Preview.get(entry), width / 2 - 32, height / 2 - 60, 64);
        g.drawCenteredString(font, entry.file, width / 2, height / 2 - 76, Theme.WHITE);
        g.drawCenteredString(font, status, width / 2, height / 2 + 8, Theme.LIGHT_GRAY);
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
