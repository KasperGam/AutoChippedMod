package com.ghostmod.autochipped.common.registries;

import com.ghostmod.autochipped.AutoChipped;
import com.ghostmod.autochipped.common.blocks.AutoWorkbenchBlock;
import dev.architectury.registry.CreativeTabRegistry;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

import java.util.function.Supplier;

import static com.ghostmod.autochipped.common.registries.ModItems.CHIPPED_CREATIVE_TAB;

public class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(AutoChipped.MOD_ID, Registries.BLOCK);

    public static final RegistrySupplier<AutoWorkbenchBlock> AUTO_WORKBENCH = registerBlock("auto_workbench", () -> new AutoWorkbenchBlock(BlockBehaviour.Properties.of().strength(2.0F, 6.0F).mapColor(MapColor.METAL).sound(SoundType.STONE)));

    static <B extends Block> RegistrySupplier<B> registerBlock(String id, Supplier<B> supplier) {
        RegistrySupplier<B> registered = BLOCKS.register(id, supplier);
        ModBlocks.registerBlockItem(id, registered);
        return registered;

    }

    static <B extends Block> void registerBlockItem(String id, RegistrySupplier<B> block) {
        RegistrySupplier<Item> item = ModItems.ITEMS.register(id, () -> new BlockItem(block.get(), new Item.Properties()));
        CreativeTabRegistry.append(CHIPPED_CREATIVE_TAB, item);
    }

    public static void register() {
        BLOCKS.register();
    }
}
