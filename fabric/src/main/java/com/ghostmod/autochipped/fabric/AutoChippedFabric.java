package com.ghostmod.autochipped.fabric;

import com.ghostmod.autochipped.common.registries.ModBlockEntities;
import com.ghostmod.autochipped.fabric.transfer.AutoWorkbenchEnergyStorage;
import com.ghostmod.autochipped.fabric.transfer.AutoWorkbenchItemStorage;
import net.fabricmc.api.ModInitializer;

import com.ghostmod.autochipped.AutoChipped;
import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import team.reborn.energy.api.EnergyStorage;

public final class AutoChippedFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        AutoChipped.init();
        registerItemStorages();
        registerEnergyStorages();
    }

    private void registerItemStorages() {
        ItemStorage.SIDED.registerForBlockEntity((workbench, dir) -> AutoWorkbenchItemStorage.createStorageFor(workbench), ModBlockEntities.AUTO_WORKBENCH_BLOCK_ENTITY.get());
    }

    private void registerEnergyStorages() {
        EnergyStorage.SIDED.registerForBlockEntity((workbench, dir) -> new AutoWorkbenchEnergyStorage(workbench), ModBlockEntities.AUTO_WORKBENCH_BLOCK_ENTITY.get());
    }
}
