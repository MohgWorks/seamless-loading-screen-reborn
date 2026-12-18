package com.mohgworks.seamlessloading.mixin;

import com.mohgworks.seamlessloading.ScreenshotManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.TransferState;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ConnectScreen.class)
public abstract class ConnectScreenMixin {
    @Inject(method = "startConnecting", at = @At("HEAD"))
    private static void seamless$prepare(Screen parent, Minecraft minecraft, ServerAddress address, ServerData data,
                                         boolean quickPlay, TransferState transferState, CallbackInfo ci) {
        if (!(minecraft.gui.screen() instanceof ConnectScreen)) {
            ScreenshotManager.prepareServer(address, data);
        }
    }
}
