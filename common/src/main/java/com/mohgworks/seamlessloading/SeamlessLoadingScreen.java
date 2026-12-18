package com.mohgworks.seamlessloading;

import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.slf4j.Logger;

public final class SeamlessLoadingScreen {
    public static final String MOD_ID = "seamless_loading_screen";
    public static final Logger LOGGER = LogUtils.getLogger();

    private SeamlessLoadingScreen() {}

    /** Called once on the client by each loader entrypoint. */
    public static void init(Path configDir, Path gameDir) {
        Config.load(configDir.resolve(MOD_ID + ".json"));
        Path base = gameDir.resolve("screenshots/worlds");
        try {
            Files.createDirectories(base.resolve("singleplayer"));
            Files.createDirectories(base.resolve("servers"));
            Files.createDirectories(base.resolve("archive"));
        } catch (IOException e) {
            LOGGER.error("[Seamless Loading Screen] Could not create the screenshot folders", e);
        }
    }
}
