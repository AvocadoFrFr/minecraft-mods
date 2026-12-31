package de.namecolor;

import com.google.gson.Gson;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class Config {
    private static final Gson GSON = new Gson();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("namecolor.json");

    public static Data data = new Data();

    public static class Data {
        public boolean enabled = true;
        public int color = 0x55FFFF;
    }

    public static Component recolor(Component original) {
        if (!data.enabled || original == null) return original;
        // Alte Farbcodes entfernen, sonst ueberschreiben sie unsere Farbe
        String text = ChatFormatting.stripFormatting(original.getString());
        return Component.literal(text).withColor(data.color);
    }

    public static void load() {
        if (!Files.exists(FILE)) return;
        try {
            Data loaded = GSON.fromJson(Files.readString(FILE), Data.class);
            if (loaded != null) data = loaded;
        } catch (IOException | RuntimeException e) {
            System.err.println("[NameColor] Config konnte nicht geladen werden: " + e);
        }
    }

    public static void save() {
        try {
            Files.writeString(FILE, GSON.toJson(data));
        } catch (IOException e) {
            System.err.println("[NameColor] Config konnte nicht gespeichert werden: " + e);
        }
    }
}
