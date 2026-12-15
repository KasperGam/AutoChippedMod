package com.ghostmod.autochipped.common.menu;

import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;

import java.util.function.Consumer;

public class WorkbenchSelectedResultSlot extends WorkbenchInputSlot {
    public WorkbenchSelectedResultSlot(Container container, int index, int x, int y, Consumer<ItemStack> onChanged) {
        super(container, index, x, y, onChanged);
    }

    @Override
    public boolean isActive() {
        return false;
    }
}
