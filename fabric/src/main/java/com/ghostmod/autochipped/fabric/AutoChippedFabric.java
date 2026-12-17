package com.ghostmod.autochipped.fabric;

import com.ghostmod.autochipped.common.registries.ModBlockEntities;
import com.ghostmod.autochipped.fabric.transfer.AutoWorkbenchItemStorage;
import net.fabricmc.api.ModInitializer;

import com.ghostmod.autochipped.AutoChipped;
import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;

public final class AutoChippedFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        // This code runs as soon as Minecraft is in a mod-load-ready state.
        // However, some things (like resources) may still be uninitialized.
        // Proceed with mild caution.

        // Run our common setup.
        AutoChipped.init();
        registerItemStorages();
    }

    private void registerItemStorages() {
        ItemStorage.SIDED.registerForBlockEntity((workbench, dir) -> AutoWorkbenchItemStorage.createStorageFor(workbench), ModBlockEntities.AUTO_WORKBENCH_BLOCK_ENTITY.get());
    }
}
