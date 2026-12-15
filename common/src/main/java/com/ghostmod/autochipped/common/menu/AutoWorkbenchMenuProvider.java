package com.ghostmod.autochipped.common.menu;

import com.ghostmod.autochipped.common.entity.AutoWorkbenchBlockEntity;
import dev.architectury.registry.menu.ExtendedMenuProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class AutoWorkbenchMenuProvider implements ExtendedMenuProvider {
    protected Component name;
    protected BlockPos blockPos;

    public AutoWorkbenchMenuProvider(Component name, BlockPos blockPos) {
        this.name = name;
        this.blockPos = blockPos;
    }

    @Override
    public @NotNull Component getDisplayName() {
        return this.name;
    }

    @Override
    public @Nullable AbstractContainerMenu createMenu(int i, Inventory inventory, Player player) {
        BlockEntity entity = player.level().getBlockEntity(this.blockPos);
        if(entity instanceof AutoWorkbenchBlockEntity workbenchEntity) {
            return new AutoWorkbenchMenu(i, inventory, workbenchEntity, workbenchEntity.getData());
        } else {
            return null;
        }
    }

    @Override
    public void saveExtraData(FriendlyByteBuf buf) {
        buf.writeBlockPos(this.blockPos);
    }
}
