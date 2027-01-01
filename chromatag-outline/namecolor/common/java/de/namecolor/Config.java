package de.namecolor;

import com.google.gson.Gson;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class Config {
    private static final Gson GSON = new Gson();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("namecolor.json");

    public static Data data = new Data();

    public static class Data {
        public boolean enabled = true;
        public int color = 0x55FFFF;
        public List<Integer> favorites = new ArrayList<>();
        public boolean outlineEnabled = false;
        public int outlineColor = 0x000000;
        public List<Integer> outlineFavorites = new ArrayList<>();
    }

    // Marks player names so that only they get an outline
    public static final String MARK = "chromatag";

    public static Component recolor(Component original) {
        if (original == null || (!data.enabled && !data.outlineEnabled)) return original;
        MutableComponent result = data.enabled
                ? Component.literal(ChatFormatting.stripFormatting(original.getString())).withColor(data.color)
                : original.copy();
        return result.withStyle(style -> style.withInsertion(MARK));
    }

    public static void load() {
        if (!Files.exists(FILE)) return;
        try {
            Data loaded = GSON.fromJson(Files.readString(FILE), Data.class);
            if (loaded != null) data = loaded;
            if (data.favorites == null) data.favorites = new ArrayList<>();
            if (data.outlineFavorites == null) data.outlineFavorites = new ArrayList<>();
        } catch (IOException | RuntimeException e) {
            System.err.println("[ChromaTag] Could not load config: " + e);
        }
    }

    public static void save() {
        try {
            Files.writeString(FILE, GSON.toJson(data));
        } catch (IOException e) {
            System.err.println("[ChromaTag] Could not save config: " + e);
        }
    }
}
