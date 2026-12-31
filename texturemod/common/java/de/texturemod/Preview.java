package de.texturemod;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.server.packs.resources.Resource;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.Map;

// Zeichnet eine Textur als kleine Pixelgrafik (laeuft in allen 1.21-Versionen gleich)
public class Preview {
    private static final int SIZE = 24;

    public record Image(int[] pixels, int width, int height) {}

    private static final Map<String, Image> CACHE = new HashMap<>();

    public static void clear() {
        CACHE.clear();
    }

    public static Image get(String target, Resource original) {
        return CACHE.computeIfAbsent(target, t -> {
            Textures.Entry e = Textures.find(t);
            try (InputStream in = e != null && e.enabled
                    ? Files.newInputStream(Textures.fileOf(e)) : original.open()) {
                return read(ImageIO.read(in));
            } catch (IOException | RuntimeException ex) {
                return new Image(new int[0], 0, 0);
            }
        });
    }

    private static Image read(BufferedImage img) {
        if (img == null) return new Image(new int[0], 0, 0);
        int w = img.getWidth();
        int h = img.getHeight();
        // Animierte Texturen: nur das erste Bild zeigen
        int shownH = h > w && h % w == 0 ? w : h;
        int[] px = new int[SIZE * SIZE];
        for (int y = 0; y < SIZE; y++) {
            for (int x = 0; x < SIZE; x++) {
                px[y * SIZE + x] = img.getRGB(x * w / SIZE, y * shownH / SIZE);
            }
        }
        return new Image(px, w, h);
    }

    public static void draw(GuiGraphics g, Image image, int x, int y, int scale) {
        if (image.pixels().length == 0) return;
        for (int row = 0; row < SIZE; row++) {
            int col = 0;
            while (col < SIZE) {
                int color = image.pixels()[row * SIZE + col];
                int end = col + 1;
                while (end < SIZE && image.pixels()[row * SIZE + end] == color) end++;
                if ((color >>> 24) != 0) {
                    g.fill(x + col * scale, y + row * scale, x + end * scale, y + (row + 1) * scale, color);
                }
                col = end;
            }
        }
    }
}
