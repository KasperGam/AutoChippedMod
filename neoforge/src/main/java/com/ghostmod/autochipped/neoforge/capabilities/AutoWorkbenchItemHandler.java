package com.ghostmod.autochipped.neoforge.capabilities;

import com.ghostmod.autochipped.common.entity.AutoWorkbenchBlockEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import org.jetbrains.annotations.NotNull;

public class AutoWorkbenchItemHandler implements IItemHandler {

    protected AutoWorkbenchBlockEntity workbench;

    public AutoWorkbenchItemHandler(AutoWorkbenchBlockEntity blockEntity) {
        workbench = blockEntity;
    }

    @Override
    public int getSlots() {
        return 2;
    }

    @Override
    public @NotNull ItemStack getStackInSlot(int i) {
        return workbench.getItem(i);
    }

    @Override
    public @NotNull ItemStack insertItem(int slot, @NotNull ItemStack stack, boolean simulate) {
        ItemStack toReturn = stack;
        if(slot != AutoWorkbenchBlockEntity.SLOT_INPUT) {
            return stack;
        }

        ItemStack input = workbench.getItem(slot);
        if(input.isEmpty()) {
            if(!simulate) {
                workbench.setItem(slot, stack);
            }
            toReturn = ItemStack.EMPTY;
        } else {
            if(input.is(stack.getItem())) {
                int space = input.getMaxStackSize() - input.getCount();
                int toMove = Math.min(stack.getCount(), space);
                if(!simulate) {
                    input.setCount(input.getCount() + toMove);
                    workbench.setChanged();
                }

                int stackLeft = stack.getCount() - toMove;
                if(stackLeft > 0) {
                    ItemStack leftover = stack.copy();
                    leftover.setCount(stackLeft);
                    toReturn = leftover;
                } else {
                    toReturn = ItemStack.EMPTY;
                }
            }
        }

        return toReturn;
    }

    @Override
    public @NotNull ItemStack extractItem(int slot, int amount, boolean simulate) {
        if(slot != AutoWorkbenchBlockEntity.SLOT_OUTPUT) {
            return ItemStack.EMPTY;
        }

        ItemStack output = workbench.getItem(slot);

        if(output.isEmpty()) {
            return ItemStack.EMPTY;
        }

        if(amount > 0) {
            int extractCount = Math.min(output.getCount(), amount);
            ItemStack result = output.copy();
            result.setCount(extractCount);
            if(!simulate) {
                if(extractCount == output.getCount()) {
                    workbench.setItem(slot, ItemStack.EMPTY);
                } else {
                    output.setCount(output.getCount() - extractCount);
                    workbench.setChanged();
                }
            }
            return result;
        } else {
            return ItemStack.EMPTY;
        }
    }

    @Override
    public int getSlotLimit(int slot) {
        return workbench.getItem(slot).getMaxStackSize();
    }

    @Override
    public boolean isItemValid(int slot, @NotNull ItemStack stack) {
        return slot == AutoWorkbenchBlockEntity.SLOT_INPUT;
    }
}
