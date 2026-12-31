package de.texturemod;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;

// Farben des Menues: Grau, Weiss und rote Akzente
public class Theme {
    public static final int BACKGROUND = 0xF02B2B2B;
    public static final int BUTTON = 0xFF4A4A4A;
    public static final int HOVER = 0xFF6A6A6A;
    public static final int WHITE = 0xFFFFFFFF;
    public static final int LIGHT_GRAY = 0xFFBBBBBB;
    public static final int RED = 0xFFE53935;

    // Uebermalt die normalen Minecraft-Knoepfe in den eigenen Farben
    public static void draw(Screen screen, GuiGraphics g, Font font, int mouseX, int mouseY) {
        for (var child : screen.children()) {
            if (child instanceof Button b && b.visible) {
                int x = b.getX(), y = b.getY(), r = x + b.getWidth(), bottom = y + b.getHeight();
                boolean hover = mouseX >= x && mouseX < r && mouseY >= y && mouseY < bottom;
                g.fill(x, y, r, bottom, hover ? HOVER : BUTTON);
                if (hover) {
                    g.fill(x, y, r, y + 1, RED);
                    g.fill(x, bottom - 1, r, bottom, RED);
                    g.fill(x, y, x + 1, bottom, RED);
                    g.fill(r - 1, y, r, bottom, RED);
                }
                // Inaktiv = ausgewaehlter Reiter
                if (!b.active) g.fill(x, bottom - 2, r, bottom, RED);
                g.drawCenteredString(font, b.getMessage(), x + b.getWidth() / 2,
                        y + (b.getHeight() - 8) / 2, WHITE);
            } else if (child instanceof EditBox box) {
                g.fill(box.getX(), box.getY() + box.getHeight(),
                        box.getX() + box.getWidth(), box.getY() + box.getHeight() + 2, RED);
            }
        }
    }
}
