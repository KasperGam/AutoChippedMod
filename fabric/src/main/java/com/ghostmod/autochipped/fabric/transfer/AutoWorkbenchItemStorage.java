package com.ghostmod.autochipped.fabric.transfer;

import com.ghostmod.autochipped.common.entity.AutoWorkbenchBlockEntity;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.item.base.SingleStackStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.base.CombinedStorage;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class AutoWorkbenchItemStorage {

    public static Storage<ItemVariant> createStorageFor(AutoWorkbenchBlockEntity workbench) {
        SingleStackStorage inputStorage = new SingleStackStorage() {
            @Override
            protected ItemStack getStack() {
                return workbench.getItem(AutoWorkbenchBlockEntity.SLOT_INPUT);
            }

            @Override
            protected void setStack(ItemStack stack) {
                // We don't use setItem() here to prevent calling setChanged() until final commit
                workbench.getItems().set(AutoWorkbenchBlockEntity.SLOT_INPUT, stack);
            }

            @Override
            protected boolean canExtract(ItemVariant itemVariant) {
                return false;
            }

            @Override
            protected void onFinalCommit() {
                super.onFinalCommit();
                workbench.setChanged();
            }
        };

        SingleStackStorage outputStorage = new SingleStackStorage() {
            @Override
            protected ItemStack getStack() {
                return workbench.getItem(AutoWorkbenchBlockEntity.SLOT_OUTPUT);
            }

            @Override
            protected void setStack(ItemStack stack) {
                // We don't use setItem() here to prevent calling setChanged() until final commit
                workbench.getItems().set(AutoWorkbenchBlockEntity.SLOT_OUTPUT, stack);
            }

            @Override
            protected boolean canInsert(ItemVariant itemVariant) {
                return false;
            }

            @Override
            protected void onFinalCommit() {
                super.onFinalCommit();
                workbench.setChanged();
            }
        };

        return new CombinedStorage<>(List.of(inputStorage, outputStorage));
    }
}
