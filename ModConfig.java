package com.zyven.totallylegit.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.zyven.totallylegit.TotallyLegitMod;
import net.fabricmc.loader.api.FabricLoader;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;

public final class ModConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve("totally-legit.json");

    public boolean paymentsEnabled = true;
    public boolean fakeItemsEnabled = true;
    public boolean hudEnabled = true;
    public boolean shopEnabled = true;
    public boolean spinEnabled = true;
    public boolean giveawaysEnabled = true;
    public boolean restartTimerEnabled = true;
    public boolean revealEnabled = true;

    // IDs in this set are excluded from fake-item creation. The mod never edits real items.
    public Set<String> actuallyRealItemIds = new HashSet<>();

    public static ModConfig load() {
        try {
            if (Files.exists(PATH)) {
                try (Reader reader = Files.newBufferedReader(PATH)) {
                    ModConfig loaded = GSON.fromJson(reader, ModConfig.class);
                    if (loaded != null) return loaded;
                }
            }
        } catch (Exception e) {
            TotallyLegitMod.LOGGER.error("Could not read config; using defaults.", e);
        }
        ModConfig config = new ModConfig();
        config.save();
        return config;
    }

    public void save() {
        try {
            Files.createDirectories(PATH.getParent());
            try (Writer writer = Files.newBufferedWriter(PATH)) {
                GSON.toJson(this, writer);
            }
        } catch (Exception e) {
            TotallyLegitMod.LOGGER.error("Could not save config.", e);
        }
    }
}
