package com.mohgworks.seamlessloading.mixin;

import com.mohgworks.seamlessloading.ScreenshotManager;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
    /** Right after the level is drawn, before post effects, the HUD and menus. */
    @Inject(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/GameRenderer;tryTakeScreenshotIfNeeded()V"))
    private void seamless$afterLevel(CallbackInfo ci) {
        ScreenshotManager.afterLevelRendered();
    }
}
