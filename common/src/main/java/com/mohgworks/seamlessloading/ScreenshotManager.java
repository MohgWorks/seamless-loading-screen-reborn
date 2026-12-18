package com.mohgworks.seamlessloading;

import com.mohgworks.seamlessloading.mixin.MinecraftServerAccessor;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.textures.FilterMode;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.regex.Pattern;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.client.renderer.texture.ExternalTextureProvider;
import net.minecraft.client.renderer.texture.TextureResources;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Util;
import org.jspecify.annotations.Nullable;

/**
 * Takes a screenshot when the player leaves a world or server, and shows it again
 * while that world or server loads the next time.
 */
public final class ScreenshotManager {
    public static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(SeamlessLoadingScreen.MOD_ID, "screenshot");
    private static final Pattern RESERVED = Pattern.compile(".*\\.|(?:COM|CLOCK\\$|CON|PRN|AUX|NUL|COM[1-9]|LPT[1-9])(?:\\..*)?", Pattern.CASE_INSENSITIVE);
    private static final int CAPTURE_WAIT_FRAMES = 2;
    private static final long CAPTURE_TIMEOUT_MS = 1500L;

    private static @Nullable TextureResources texture;
    private static int imageWidth = 1;
    private static int imageHeight = 1;
    private static boolean replacingBackground;

    // Leaving state
    private static boolean capturing;
    private static boolean captureRequested;
    private static volatile boolean captureDone;
    private static boolean bypassDisconnect;
    private static int captureFrames;
    private static long captureStarted;
    private static @Nullable Component pendingQuitMessage;
    private static @Nullable CameraType restoreCamera;

    private ScreenshotManager() {}

    // ---------------------------------------------------------------- joining

    public static void prepareSingleplayer(String levelId) {
        load(Path.of("singleplayer", clean(levelId) + ".png"));
    }

    public static void prepareServer(ServerAddress address, ServerData data) {
        if (data.isRealm() || !Config.get().servers) {
            clear();
            return;
        }
        load(serverFile(address));
    }

    private static Path serverFile(ServerAddress address) {
        return Path.of("servers", clean(address.getHost()) + "_" + address.getPort() + ".png");
    }

    private static Path root() {
        return Minecraft.getInstance().gameDirectory.toPath().resolve("screenshots/worlds");
    }

    private static void load(Path relative) {
        clear();
        if (!Config.get().enabled) return;
        Path file = root().resolve(relative);
        if (!Files.isRegularFile(file)) return;
        try (InputStream in = Files.newInputStream(file)) {
            NativeImage image = NativeImage.read(in);
            try (image) {
                imageWidth = Math.max(1, image.getWidth());
                imageHeight = Math.max(1, image.getHeight());
                texture = TextureResources.from2dImage(() -> "Seamless Loading Screen screenshot", image,
                        RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR));
            }
            Minecraft.getInstance().getTextureManager().registerProvider(TEXTURE, new ExternalTextureProvider(texture));
            replacingBackground = true;
        } catch (IOException | RuntimeException e) {
            SeamlessLoadingScreen.LOGGER.error("[Seamless Loading Screen] Could not load screenshot {}", file, e);
            clear();
        }
    }

    /** Drops the loaded screenshot and stops replacing backgrounds. */
    public static void clear() {
        replacingBackground = false;
        if (texture != null) {
            Minecraft.getInstance().getTextureManager().release(TEXTURE);
            texture.close();
            texture = null;
        }
    }

    public static boolean isReplacingBackground() {
        return replacingBackground && texture != null;
    }

    public static boolean hasScreenshot() {
        return texture != null;
    }

    /** Draws the screenshot to cover the screen, with the configured tint, at the given opacity. */
    public static void draw(GuiGraphicsExtractor graphics, int width, int height, float alpha) {
        if (texture == null) return;
        int a = Math.round(Math.max(0F, Math.min(1F, alpha)) * 255F);
        if (a <= 0) return;
        // Cover the screen, keeping the aspect ratio, cropping the overflow.
        float scale = Math.max(width / (float) imageWidth, height / (float) imageHeight);
        int w = Math.round(imageWidth * scale);
        int h = Math.round(imageHeight * scale);
        int x = (width - w) / 2;
        int y = (height - h) / 2;
        graphics.fill(0, 0, width, height, ARGB.color(a, 0, 0, 0));
        graphics.blit(GuiPipeline.TEXTURED, TEXTURE, x, y, 0F, 0F, w, h, w, h, ARGB.color(a, 255, 255, 255));
        Config config = Config.get();
        int tintAlpha = Math.round(config.tintPercent / 100F * a);
        if (tintAlpha > 0) {
            int rgb = config.tintRgb();
            graphics.fill(0, 0, width, height, ARGB.color(tintAlpha, (rgb >> 16) & 0xFF, (rgb >> 8) & 0xFF, rgb & 0xFF));
        }
    }

    // ---------------------------------------------------------------- leaving

    /**
     * Called from the head of Minecraft.disconnectFromWorld. Returns true when the disconnect
     * should be postponed until the screenshot has been taken.
     */
    public static boolean beginCapture(Component quitMessage) {
        if (bypassDisconnect || capturing) return false;
        Minecraft mc = Minecraft.getInstance();
        if (!Config.get().enabled || mc.level == null || mc.player == null || targetFile(mc) == null) return false;
        capturing = true;
        captureRequested = false;
        captureDone = false;
        captureFrames = 0;
        captureStarted = Util.getMillis();
        pendingQuitMessage = quitMessage;
        if (mc.options.getCameraType() != CameraType.FIRST_PERSON) {
            restoreCamera = mc.options.getCameraType();
            mc.options.setCameraType(CameraType.FIRST_PERSON);
        }
        return true;
    }

    private static @Nullable Path targetFile(Minecraft mc) {
        IntegratedServer server = mc.getSingleplayerServer();
        if (server != null) {
            String levelId = ((MinecraftServerAccessor) server).seamless$storageSource().getLevelId();
            return Path.of("singleplayer", clean(levelId) + ".png");
        }
        ServerData data = mc.getCurrentServer();
        if (data == null || data.isRealm() || !Config.get().servers) return null;
        return serverFile(ServerAddress.parseString(data.ip));
    }

    /** Called every frame right after the level has been drawn, before post effects and the GUI. */
    public static void afterLevelRendered() {
        if (!capturing) return;
        Minecraft mc = Minecraft.getInstance();
        if (!captureRequested) {
            if (++captureFrames < CAPTURE_WAIT_FRAMES) return;
            captureRequested = true;
            Path relative = targetFile(mc);
            if (relative == null) {
                captureDone = true;
                return;
            }
            Path file = root().resolve(relative);
            boolean singleplayer = mc.getSingleplayerServer() != null;
            Path icon = singleplayer && Config.get().updateWorldIcon ? mc.getSingleplayerServer().getWorldScreenshotFile().orElse(null) : null;
            try {
                Screenshot.takeScreenshot(mc.gameRenderer.mainRenderTarget(), image -> {
                    Util.ioPool().execute(() -> save(image, file, icon));
                    captureDone = true;
                });
            } catch (RuntimeException e) {
                SeamlessLoadingScreen.LOGGER.error("[Seamless Loading Screen] Could not take the leaving screenshot", e);
                captureDone = true;
            }
        }
    }

    /**
     * Called at the start of every client loop iteration, outside of rendering. Leaves the
     * world once the screenshot is taken, or after a timeout as a safety net.
     */
    public static void beforeClientLoop() {
        if (capturing && (captureDone || Util.getMillis() - captureStarted > CAPTURE_TIMEOUT_MS)) {
            finishCapture();
        }
    }

    private static void finishCapture() {
        if (!capturing) return;
        capturing = false;
        Minecraft mc = Minecraft.getInstance();
        if (restoreCamera != null) {
            mc.options.setCameraType(restoreCamera);
            restoreCamera = null;
        }
        Component message = pendingQuitMessage;
        pendingQuitMessage = null;
        if (mc.level == null || message == null) return;
        bypassDisconnect = true;
        try {
            mc.disconnectFromWorld(message);
        } finally {
            bypassDisconnect = false;
        }
    }

    private static void save(NativeImage image, Path file, @Nullable Path worldIcon) {
        try (image) {
            Files.createDirectories(file.getParent());
            image.writeToFile(file);
            if (Config.get().archiveScreenshots) {
                String name = file.getFileName().toString();
                name = name.substring(0, name.length() - 4) + "_" + new SimpleDateFormat("yyyy-MM-dd_HH.mm.ss").format(new Date()) + ".png";
                image.writeToFile(root().resolve("archive").resolve(name));
            }
            if (worldIcon != null) {
                int w = image.getWidth();
                int h = image.getHeight();
                int x = 0;
                int y = 0;
                if (w > h) {
                    x = (w - h) / 2;
                    w = h;
                } else {
                    y = (h - w) / 2;
                    h = w;
                }
                try (NativeImage icon = new NativeImage(64, 64, false)) {
                    image.resizeSubRectTo(x, y, w, h, icon);
                    icon.writeToFile(worldIcon);
                }
            }
        } catch (IOException | RuntimeException e) {
            SeamlessLoadingScreen.LOGGER.error("[Seamless Loading Screen] Could not save screenshot {}", file, e);
        }
    }

    static String clean(String name) {
        StringBuilder out = new StringBuilder(name.length());
        for (char c : name.toCharArray()) {
            out.append(c < 32 || "/\n\r\t\0\f`?*\\<>|\":".indexOf(c) >= 0 ? '_' : c);
        }
        String result = out.toString();
        if (RESERVED.matcher(result).matches()) result = "_" + result + "_";
        if (result.length() > 200) result = result.substring(0, 200);
        return result;
    }
}
