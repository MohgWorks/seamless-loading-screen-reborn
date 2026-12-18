package com.mohgworks.seamlessloading.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mohgworks.seamlessloading.FadeScreen;
import com.mohgworks.seamlessloading.ScreenshotManager;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Screen.class)
public abstract class ScreenMixin {
    /** While a world loads, draw the screenshot instead of the menu background. */
    @WrapOperation(method = "extractRenderStateWithTooltipAndSubtitles",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;extractBackground(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V"))
    private void seamless$screenshotBackground(Screen screen, GuiGraphicsExtractor graphics, Operation<Void> original) {
        if (ScreenshotManager.isReplacingBackground() && !(screen instanceof FadeScreen)) {
            ScreenshotManager.draw(graphics, screen.width, screen.height, 1F);
            graphics.nextStratum();
            return;
        }
        original.call(screen, graphics);
    }
}
