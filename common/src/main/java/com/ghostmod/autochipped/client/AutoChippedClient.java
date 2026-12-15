package com.ghostmod.autochipped.client;

import com.ghostmod.autochipped.client.screens.AutoWorkbenchScreen;
import com.ghostmod.autochipped.common.registries.ModMenus;
import dev.architectury.registry.menu.MenuRegistry;

public class AutoChippedClient {
    public static void registerScreens() {
        ModMenus.AUTO_WORKBENCH_MENU.listen(type -> MenuRegistry.registerScreenFactory(type, AutoWorkbenchScreen::new));
    }
}
