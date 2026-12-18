package com.mohgworks.seamlessloading;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

/** Plain JSON config, stored in config/seamless_loading_screen.json. */
public final class Config {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static Path file;
    private static Config instance = new Config();

    /** Show the screenshot while worlds and servers load. */
    public boolean enabled = true;
    /** Ticks (20 = 1 second) to keep the screenshot on screen after the world is ready, so chunks can render. */
    public int holdTicks = 40;
    /** Ticks the fade from screenshot to game takes. */
    public int fadeTicks = 20;
    /** How strongly the tint color darkens the screenshot, 0 to 100. */
    public int tintPercent = 30;
    /** Tint color as RGB hex. */
    public String tintColor = "#212121";
    /** Keep a dated copy of every screenshot in screenshots/worlds/archive. */
    public boolean archiveScreenshots = false;
    /** Replace the singleplayer world icon with the latest screenshot. */
    public boolean updateWorldIcon = false;
    /** Take a screenshot when leaving multiplayer servers. */
    public boolean servers = true;

    public static Config get() {
        return instance;
    }

    public static void load(Path path) {
        file = path;
        if (Files.isRegularFile(path)) {
            try (Reader reader = Files.newBufferedReader(path)) {
                Config loaded = GSON.fromJson(reader, Config.class);
                if (loaded != null) instance = loaded;
            } catch (Exception e) {
                SeamlessLoadingScreen.LOGGER.warn("[Seamless Loading Screen] Could not read {}, using defaults", path, e);
            }
        }
        instance.clamp();
        save();
    }

    public static void save() {
        if (file == null) return;
        try {
            Files.createDirectories(file.getParent());
            try (Writer writer = Files.newBufferedWriter(file)) {
                GSON.toJson(instance, writer);
            }
        } catch (IOException e) {
            SeamlessLoadingScreen.LOGGER.warn("[Seamless Loading Screen] Could not save {}", file, e);
        }
    }

    private void clamp() {
        holdTicks = Math.max(0, Math.min(400, holdTicks));
        fadeTicks = Math.max(1, Math.min(200, fadeTicks));
        tintPercent = Math.max(0, Math.min(100, tintPercent));
        if (tintColor == null) tintColor = "#212121";
    }

    public int tintRgb() {
        try {
            return Integer.parseInt(tintColor.replace("#", "").trim(), 16) & 0xFFFFFF;
        } catch (NumberFormatException e) {
            return 0x212121;
        }
    }
}
