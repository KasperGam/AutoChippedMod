package com.ghostmod.autochipped.common.registries;

import com.ghostmod.autochipped.AutoChipped;
import com.ghostmod.autochipped.common.menu.AutoWorkbenchMenu;
import dev.architectury.registry.menu.MenuRegistry;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;

public class ModMenus {

    public static final DeferredRegister<MenuType<?>> MENUS  = DeferredRegister.create(AutoChipped.MOD_ID, Registries.MENU);

    public static final RegistrySupplier<MenuType<AutoWorkbenchMenu>> AUTO_WORKBENCH_MENU = MENUS.register("auto_workbench", () -> MenuRegistry.ofExtended(AutoWorkbenchMenu::new));

    public static void register() {
        MENUS.register();
    }
}
