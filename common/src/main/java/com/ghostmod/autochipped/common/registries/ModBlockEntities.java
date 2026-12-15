package com.ghostmod.autochipped.common.registries;

import com.ghostmod.autochipped.AutoChipped;
import com.ghostmod.autochipped.common.entity.AutoWorkbenchBlockEntity;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;

public class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(AutoChipped.MOD_ID, Registries.BLOCK_ENTITY_TYPE);

    public static final RegistrySupplier<BlockEntityType<AutoWorkbenchBlockEntity>> AUTO_WORKBENCH_BLOCK_ENTITY
    = BLOCK_ENTITIES.register("auto_workbench_be", () ->
        BlockEntityType.Builder.of(
                AutoWorkbenchBlockEntity::new,
                ModBlocks.AUTO_WORKBENCH.get())
            .build(null));

    public static void register() {
        ModBlockEntities.BLOCK_ENTITIES.register();
    }
}
