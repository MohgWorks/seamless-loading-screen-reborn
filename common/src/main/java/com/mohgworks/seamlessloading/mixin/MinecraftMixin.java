package com.mohgworks.seamlessloading.mixin;

import com.mohgworks.seamlessloading.ScreenshotManager;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    /** Postpone leaving the world for a couple of frames to take the screenshot. */
    @Inject(method = "disconnectFromWorld", at = @At("HEAD"), cancellable = true)
    private void seamless$captureBeforeLeaving(Component message, CallbackInfo ci) {
        if (ScreenshotManager.beginCapture(message)) {
            ci.cancel();
        }
    }

    @Inject(method = "runTick", at = @At("HEAD"))
    private void seamless$beforeLoop(boolean advanceGameTime, CallbackInfo ci) {
        ScreenshotManager.beforeClientLoop();
    }
}
