package com.ghostmod.autochipped;

import com.ghostmod.autochipped.common.config.AutoChippedConfig;
import com.ghostmod.autochipped.common.network.AutoChippedNetworkManager;
import com.ghostmod.autochipped.common.registries.ModBlockEntities;
import com.ghostmod.autochipped.common.registries.ModBlocks;
import com.ghostmod.autochipped.common.registries.ModItems;
import com.ghostmod.autochipped.common.registries.ModMenus;

public final class AutoChipped {
    public static final String MOD_ID = "auto_chipped";

    public static void init() {
        ModBlocks.register();
        ModItems.register();
        ModBlockEntities.register();
        ModMenus.register();
        AutoChippedNetworkManager.registerReceivers();
        AutoChippedConfig.register();
    }
}
