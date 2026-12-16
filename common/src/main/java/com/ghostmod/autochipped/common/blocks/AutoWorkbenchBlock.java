package com.ghostmod.autochipped.common.blocks;

import com.ghostmod.autochipped.common.entity.AutoWorkbenchBlockEntity;
import com.ghostmod.autochipped.common.menu.AutoWorkbenchMenuProvider;
import com.ghostmod.autochipped.common.registries.ModBlockEntities;
import com.mojang.serialization.MapCodec;
import dev.architectury.registry.menu.ExtendedMenuProvider;
import dev.architectury.registry.menu.MenuRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class AutoWorkbenchBlock extends BaseEntityBlock {
    static final MapCodec<AutoWorkbenchBlock> CODEC = simpleCodec(AutoWorkbenchBlock::new);

    public AutoWorkbenchBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected @NotNull MapCodec<? extends BaseEntityBlock> codec() {
        return AutoWorkbenchBlock.CODEC;
    }

    @Override
    protected @NotNull RenderShape getRenderShape(BlockState blockState) {
        return RenderShape.MODEL;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos blockPos, BlockState blockState) {
        return new AutoWorkbenchBlockEntity(blockPos, blockState);
    }

    @Override
    protected void onRemove(BlockState blockState, Level level, BlockPos blockPos, BlockState blockState2, boolean bl) {
        if (!blockState.is(blockState2.getBlock())) {
            BlockEntity blockEntity = level.getBlockEntity(blockPos);
            if (blockEntity instanceof AutoWorkbenchBlockEntity workbenchEntity) {
                if (level instanceof ServerLevel) {
                    workbenchEntity.setItem(AutoWorkbenchBlockEntity.SLOT_SELECTED_RESULT, ItemStack.EMPTY);
                    Containers.dropContents(level, blockPos, workbenchEntity);
                }

                super.onRemove(blockState, level, blockPos, blockState2, bl);
                level.updateNeighbourForOutputSignal(blockPos, this);
            } else {
                super.onRemove(blockState, level, blockPos, blockState2, bl);
            }
        }
        super.onRemove(blockState, level, blockPos, blockState2, bl);
    }

    @Override
    protected @NotNull ItemInteractionResult useItemOn(ItemStack itemStack, BlockState blockState, Level level, BlockPos blockPos, Player player, InteractionHand interactionHand, BlockHitResult blockHitResult) {
        BlockEntity blockEntity = level.getBlockEntity(blockPos);
        if(blockEntity instanceof AutoWorkbenchBlockEntity workbenchEntity) {
            if(!level.isClientSide) {
                openContainer(workbenchEntity, player);
            }
            return ItemInteractionResult.SUCCESS;
        }
        return super.useItemOn(itemStack, blockState, level, blockPos, player, interactionHand, blockHitResult);
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState blockState, BlockEntityType<T> blockEntityType) {
        if(level.isClientSide) {
            return null;
        }
        return createTickerHelper(blockEntityType, ModBlockEntities.AUTO_WORKBENCH_BLOCK_ENTITY.get(), (eLevel, eBlockPos, eBlockState, workbenchBlockEntity) -> workbenchBlockEntity.tick(eLevel, eBlockPos, eBlockState));
    }

    private void openContainer(AutoWorkbenchBlockEntity blockEntity, Player player) {
        if(player instanceof ServerPlayer serverPlayer) {
            ExtendedMenuProvider menuProvider = new AutoWorkbenchMenuProvider(AutoWorkbenchBlockEntity.NAME, blockEntity.getBlockPos());
            MenuRegistry.openExtendedMenu(serverPlayer, menuProvider);
        }
    }
}
