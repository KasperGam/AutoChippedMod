package com.ghostmod.autochipped.neoforge;

import com.ghostmod.autochipped.AutoChipped;
import com.ghostmod.autochipped.common.registries.ModBlockEntities;
import com.ghostmod.autochipped.neoforge.capabilities.AutoWorkbenchEnergyStorage;
import com.ghostmod.autochipped.neoforge.capabilities.AutoWorkbenchItemHandler;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

@EventBusSubscriber(modid = AutoChipped.MOD_ID)
public class EventListener {
    @SubscribeEvent
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ModBlockEntities.AUTO_WORKBENCH_BLOCK_ENTITY.get(), (entity, side) -> new AutoWorkbenchItemHandler(entity));
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, ModBlockEntities.AUTO_WORKBENCH_BLOCK_ENTITY.get(), (entity, side) -> new AutoWorkbenchEnergyStorage(entity));
    }
}
