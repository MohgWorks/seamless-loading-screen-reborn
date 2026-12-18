package com.mohgworks.seamlessloading.mixin;

import com.mohgworks.seamlessloading.ScreenshotManager;
import net.minecraft.client.gui.screens.worldselection.WorldOpenFlows;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WorldOpenFlows.class)
public abstract class WorldOpenFlowsMixin {
    @Inject(method = "openWorld", at = @At("HEAD"))
    private void seamless$prepare(String levelId, Runnable onCancel, CallbackInfo ci) {
        ScreenshotManager.prepareSingleplayer(levelId);
    }
}
