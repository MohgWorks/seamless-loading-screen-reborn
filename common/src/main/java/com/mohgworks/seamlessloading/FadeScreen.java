package com.mohgworks.seamlessloading;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Util;

/**
 * Shown right after the world finished loading: keeps the screenshot up while chunks
 * render behind it, then fades it out to reveal the game.
 */
public class FadeScreen extends net.minecraft.client.gui.screens.Screen {
    private static final Component TITLE = Component.translatable("seamless_loading_screen.screen.loading_chunks");
    private final long holdMs;
    private final long fadeMs;
    private long start = -1L;
    private boolean finished;

    public FadeScreen() {
        super(TITLE);
        Config config = Config.get();
        this.holdMs = config.holdTicks * 50L;
        this.fadeMs = Math.max(50L, config.fadeTicks * 50L);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics) {
        // The world renders behind this screen, so no background.
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        long now = Util.getMillis();
        if (start < 0) start = now;
        long elapsed = now - start;
        float alpha = elapsed <= holdMs ? 1F : 1F - (elapsed - holdMs) / (float) fadeMs;
        if (alpha > 0F) {
            ScreenshotManager.draw(graphics, width, height, alpha);
        }
        if (elapsed <= holdMs) {
            graphics.centeredText(font, title, width / 2, height / 2 - 4, 0xFFFFFFFF);
        }
        super.extractRenderState(graphics);
    }

    @Override
    public void tick() {
        if (start >= 0 && Util.getMillis() - start > holdMs + fadeMs) {
            done();
        }
    }

    private void done() {
        if (finished) return;
        finished = true;
        ScreenshotManager.clear();
        if (minecraft.gui.screen() == this) {
            minecraft.gui.setScreen(null);
        }
    }

    @Override
    public void removed() {
        finished = true;
        ScreenshotManager.clear();
        super.removed();
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return true;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
