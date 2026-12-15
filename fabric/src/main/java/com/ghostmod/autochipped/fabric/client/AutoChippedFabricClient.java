package com.ghostmod.autochipped.fabric.client;

import com.ghostmod.autochipped.client.AutoChippedClient;
import net.fabricmc.api.ClientModInitializer;

public final class AutoChippedFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        AutoChippedClient.registerScreens();
    }
}
