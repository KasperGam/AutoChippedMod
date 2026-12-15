package com.ghostmod.autochipped.common.network;

import com.ghostmod.autochipped.AutoChipped;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public record SelectResultPayload(ItemStack itemStack, BlockPos blockPos) implements CustomPacketPayload {
    public static final Type<SelectResultPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(AutoChipped.MOD_ID, "select_result"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SelectResultPayload> CODEC =
            StreamCodec.composite(
                    ItemStack.STREAM_CODEC, SelectResultPayload::itemStack,
                    BlockPos.STREAM_CODEC,  SelectResultPayload::blockPos,
                    SelectResultPayload::new
            );

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
