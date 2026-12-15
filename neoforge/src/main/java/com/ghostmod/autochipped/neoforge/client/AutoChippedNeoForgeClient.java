package com.ghostmod.autochipped.neoforge.client;

import com.ghostmod.autochipped.AutoChipped;
import com.ghostmod.autochipped.client.screens.AutoWorkbenchScreen;
import com.ghostmod.autochipped.common.registries.ModMenus;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

@EventBusSubscriber(modid = AutoChipped.MOD_ID, value = Dist.CLIENT)
class AutoChippedNeoForgeClient {
    @SubscribeEvent
    public static void onRegisterScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenus.AUTO_WORKBENCH_MENU.get(), AutoWorkbenchScreen::new);
    }
}