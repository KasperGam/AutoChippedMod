package com.ghostmod.autochipped.common.network;

import com.ghostmod.autochipped.common.entity.AutoWorkbenchBlockEntity;
import com.ghostmod.autochipped.common.menu.AutoWorkbenchMenu;
import com.ghostmod.autochipped.common.registries.ModBlocks;
import com.mojang.logging.LogUtils;
import dev.architectury.networking.NetworkManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntity;

public class AutoChippedNetworkManager {
    public static void registerReceivers() {
        NetworkManager.registerReceiver(NetworkManager.Side.C2S, SelectResultPayload.TYPE, SelectResultPayload.CODEC, (payload, context) -> {
            context.queue(() -> {
                ServerPlayer player = (ServerPlayer) context.getPlayer();
                BlockEntity entity = player.level().getBlockEntity(payload.blockPos());
                if(entity instanceof AutoWorkbenchBlockEntity workbenchEntity) {
                    ItemStack selected = payload.itemStack();
                    if(selected.getItem() != Items.AIR) {
                        selected.setCount(1);
                    }
                    workbenchEntity.setItem(AutoWorkbenchBlockEntity.SLOT_SELECTED_RESULT, selected);
                }
                if(player.containerMenu instanceof AutoWorkbenchMenu workbenchMenu) {
                    workbenchMenu.updateCraftOptions(workbenchMenu.blockEntity.getItem(AutoWorkbenchBlockEntity.SLOT_INPUT));
                }
            });
        });
    }
}
