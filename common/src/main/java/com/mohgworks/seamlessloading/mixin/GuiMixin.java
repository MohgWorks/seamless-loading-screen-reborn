package com.mohgworks.seamlessloading.mixin;

import com.mohgworks.seamlessloading.FadeScreen;
import com.mohgworks.seamlessloading.ScreenshotManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.GenericMessageScreen;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import net.minecraft.client.gui.screens.ProgressScreen;
import net.minecraft.client.gui.screens.Screen;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Gui.class)
public abstract class GuiMixin {
    @Shadow private @Nullable Screen screen;
    @Shadow @Final private Minecraft minecraft;

    @ModifyVariable(method = "setScreen", at = @At("HEAD"), argsOnly = true)
    private @Nullable Screen seamless$swapScreen(@Nullable Screen next) {
        if (!ScreenshotManager.isReplacingBackground()) return next;
        // The world just finished loading: fade from the screenshot into the game.
        if (next == null && this.screen instanceof LevelLoadingScreen && this.minecraft.level != null) {
            return new FadeScreen();
        }
        boolean loadingScreen = next instanceof GenericMessageScreen || next instanceof ConnectScreen
                || next instanceof LevelLoadingScreen || next instanceof ProgressScreen || next instanceof FadeScreen;
        if (!loadingScreen) {
            ScreenshotManager.clear();
        }
        return next;
    }
}
