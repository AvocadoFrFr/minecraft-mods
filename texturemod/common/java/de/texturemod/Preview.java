package de.texturemod;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.Map;

// Zeigt deine eigenen PNG-Dateien an
public class Preview {
    public record Image(Identifier id, int width, int height) {}

    private static final Map<String, Image> CACHE = new HashMap<>();

    public static void clear() {
        for (Image image : CACHE.values()) {
            if (image.width() > 0) Minecraft.getInstance().getTextureManager().release(image.id());
        }
        CACHE.clear();
    }

    public static Image get(Textures.Entry entry) {
        return CACHE.computeIfAbsent(entry.file, file -> {
            Identifier id = Identifier.fromNamespaceAndPath("texturemod", "own/" + file.replace(".png", ""));
            try (InputStream in = Files.newInputStream(Textures.fileOf(entry))) {
                NativeImage img = NativeImage.read(in);
                Minecraft.getInstance().getTextureManager().register(id, new DynamicTexture(() -> file, img));
                return new Image(id, img.getWidth(), img.getHeight());
            } catch (IOException | RuntimeException e) {
                return new Image(id, 0, 0);
            }
        });
    }

    public static void draw(GuiGraphics g, Image image, int x, int y, int size) {
        int w = image.width();
        int h = image.height();
        if (w == 0) return;
        int shownH = h > w && h % w == 0 ? w : h;
        g.blit(RenderPipelines.GUI_TEXTURED, image.id(), x, y, 0, 0, size, size, w, shownH, w, h);
    }
}
