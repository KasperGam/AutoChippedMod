package com.ghostmod.autochipped.common.compat.jei;

import com.ghostmod.autochipped.AutoChipped;
import com.ghostmod.autochipped.common.registries.ModBlocks;
import earth.terrarium.chipped.common.compat.jei.WorkbenchCategory;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

@JeiPlugin()
public class AutoChippedJeiPlugin implements IModPlugin {
    @Override
    public @NotNull ResourceLocation getPluginUid() {
        return ResourceLocation.fromNamespaceAndPath(AutoChipped.MOD_ID, "jei");
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalysts(WorkbenchCategory.RECIPE,
                ModBlocks.AUTO_WORKBENCH.get().asItem()
        );
    }
}
