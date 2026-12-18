package com.mohgworks.seamlessloading.fabric;

import com.mohgworks.seamlessloading.SeamlessLoadingScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;

public class SeamlessLoadingScreenFabric implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        SeamlessLoadingScreen.init(FabricLoader.getInstance().getConfigDir(), FabricLoader.getInstance().getGameDir());
    }
}
