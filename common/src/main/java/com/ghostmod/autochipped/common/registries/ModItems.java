package com.ghostmod.autochipped.common.registries;

import com.ghostmod.autochipped.AutoChipped;
import dev.architectury.registry.CreativeTabRegistry;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.DeferredSupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS  = DeferredRegister.create(AutoChipped.MOD_ID, Registries.ITEM);

    public static final DeferredSupplier<CreativeModeTab> CHIPPED_CREATIVE_TAB = CreativeTabRegistry.defer(ResourceLocation.fromNamespaceAndPath("chipped", "main"));

    public static void register() {
        ITEMS.register();
    }
}
