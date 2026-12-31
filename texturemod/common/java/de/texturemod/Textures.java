package de.texturemod;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.server.packs.repository.PackRepository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

public class Textures {
    public static class Entry {
        public String file;
        public String target = "";
        public boolean enabled = false;
    }

    private static final Gson GSON = new Gson();
    private static final Path DIR = FabricLoader.getInstance().getConfigDir().resolve("texturemod");
    private static final Path LIST = DIR.resolve("textures.json");
    private static final String PACK_NAME = "meine_texturen";
    private static final Path PACK = FabricLoader.getInstance().getGameDir()
            .resolve("resourcepacks").resolve(PACK_NAME);

    public static List<Entry> entries = new ArrayList<>();
    // Wird von der versionsabhaengigen Startklasse gesetzt
    public static String packMeta;

    public static void load() {
        try {
            Files.createDirectories(DIR);
            if (Files.exists(LIST)) {
                List<Entry> loaded = GSON.fromJson(Files.readString(LIST),
                        new TypeToken<List<Entry>>() {}.getType());
                if (loaded != null) entries = loaded;
            }
        } catch (IOException | RuntimeException e) {
            System.err.println("[TextureMod] Laden fehlgeschlagen: " + e);
        }
    }

    public static void save() {
        try {
            Files.createDirectories(DIR);
            Files.writeString(LIST, GSON.toJson(entries));
        } catch (IOException e) {
            System.err.println("[TextureMod] Speichern fehlgeschlagen: " + e);
        }
    }

    public static boolean validTarget(String target) {
        return target.matches("[a-z0-9_.-]+(/[a-z0-9_.-]+)+") && !target.contains("..");
    }

    public static void add(Path source, String target) throws IOException {
        String name = source.getFileName().toString().toLowerCase(Locale.ROOT)
                .replaceAll("\\.png$", "").replaceAll("[^a-z0-9_]", "_");
        String file = name + ".png";
        for (int i = 2; Files.exists(DIR.resolve(file)); i++) file = name + "_" + i + ".png";
        Files.copy(source, DIR.resolve(file));
        Entry e = new Entry();
        e.file = file;
        e.target = validTarget(target) ? target : "";
        entries.add(e);
        save();
    }

    public static Entry find(String target) {
        for (Entry e : entries) if (e.target.equals(target)) return e;
        return null;
    }

    public static Path fileOf(Entry e) {
        return DIR.resolve(e.file);
    }

    // Ersetzt die Textur fuer ein Ziel
    public static void replace(Path source, String target) throws IOException {
        Entry old = find(target);
        add(source, target);
        entries.get(entries.size() - 1).enabled = true;
        if (old != null) remove(old);
        save();
    }

    public static void remove(Entry e) {
        entries.remove(e);
        try {
            Files.deleteIfExists(DIR.resolve(e.file));
        } catch (IOException ex) {
            System.err.println("[TextureMod] Loeschen fehlgeschlagen: " + ex);
        }
        save();
    }

    // Baut das Ressourcenpaket neu und laedt die Texturen neu
    public static void apply(Minecraft client) throws IOException {
        if (Files.exists(PACK)) {
            try (Stream<Path> paths = Files.walk(PACK)) {
                for (Path p : paths.sorted(Comparator.reverseOrder()).toList()) Files.delete(p);
            }
        }
        Files.createDirectories(PACK);
        Files.writeString(PACK.resolve("pack.mcmeta"), packMeta);
        for (Entry e : entries) {
            if (!e.enabled || !validTarget(e.target)) continue;
            Path out = PACK.resolve("assets/minecraft/textures/" + e.target + ".png");
            Files.createDirectories(out.getParent());
            Files.copy(DIR.resolve(e.file), out, StandardCopyOption.REPLACE_EXISTING);
        }

        PackRepository repo = client.getResourcePackRepository();
        repo.reload();
        String id = "file/" + PACK_NAME;
        List<String> selected = new ArrayList<>(repo.getSelectedIds());
        if (selected.contains(id)) {
            client.reloadResourcePacks();
        } else {
            selected.add(id);
            repo.setSelected(selected);
            client.options.updateResourcePacks(repo);
        }
    }
}
