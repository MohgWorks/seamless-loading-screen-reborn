package com.mohgworks.seamlessloading.neoforge;

import com.mohgworks.seamlessloading.ConfigScreen;
import com.mohgworks.seamlessloading.SeamlessLoadingScreen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod(value = SeamlessLoadingScreen.MOD_ID, dist = Dist.CLIENT)
public class SeamlessLoadingScreenNeoForge {
    public SeamlessLoadingScreenNeoForge(ModContainer container) {
        SeamlessLoadingScreen.init(FMLPaths.CONFIGDIR.get(), FMLPaths.GAMEDIR.get());
        container.registerExtensionPoint(IConfigScreenFactory.class, (modContainer, parent) -> new ConfigScreen(parent));
    }
}
