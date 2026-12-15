package com.ghostmod.autochipped.common.menu;

import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import java.util.function.Consumer;

public class WorkbenchInputSlot extends Slot {
    private final Consumer<ItemStack> changeListener;
    public WorkbenchInputSlot(Container container, int index, int x, int y, Consumer<ItemStack> onChanged) {
        super(container, index, x, y);
        changeListener = onChanged;
    }

    @Override
    public void setChanged() {
        super.setChanged();
        this.changeListener.accept(this.getItem());
    }
}