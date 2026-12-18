package com.ghostmod.autochipped.common.entity;

import com.ghostmod.autochipped.common.config.AutoChippedConfig;
import com.ghostmod.autochipped.common.menu.AutoWorkbenchMenu;
import com.ghostmod.autochipped.common.registries.ModBlockEntities;
import earth.terrarium.chipped.common.registry.ModRecipeTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.StackedContents;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.StackedContentsCompatible;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class AutoWorkbenchBlockEntity extends BaseContainerBlockEntity implements Container, WorldlyContainer, StackedContentsCompatible {
    public static final int SLOT_INPUT = 0;
    public static final int SLOT_OUTPUT = 1;
    public static final int SLOT_SELECTED_RESULT = 2;
    public static final int LAST_SLOT_INDEX = 2;
    public static final Component NAME = Component.translatable("container.auto_chipped.auto_workbench");

    public static final int PROGRESS_DATA_INDEX = 0;
    public static final int MAX_PROGRESS_DATA_INDEX = 1;
    public static final int POWER_DATA_INDEX = 2;
    public static final int MAX_POWER_DATA_INDEX = 3;
    public static final int CONTAINER_DATA_COUNT = 4;

    private boolean hasBeenConfigured = false;
    protected int energyPerTick = 50;

    protected int craftProgress = 0;
    protected int maxCraftProgress = 10;

    protected int power = 0;
    protected int maxPower = 10000;

    protected final ContainerData containerData;

    protected final Set<Item> inputs = new HashSet<>();

    public AutoWorkbenchBlockEntity(BlockPos blockPos, BlockState blockState) {
        super(ModBlockEntities.AUTO_WORKBENCH_BLOCK_ENTITY.get(), blockPos, blockState);
        this.containerData = new ContainerData() {

            @Override
            public int get(int i) {
                switch (i) {
                    case PROGRESS_DATA_INDEX -> {
                        return craftProgress;
                    }
                    case MAX_PROGRESS_DATA_INDEX -> {
                        return maxCraftProgress;
                    }
                    case POWER_DATA_INDEX -> {
                        return power;
                    }
                    case MAX_POWER_DATA_INDEX -> {
                        return maxPower;
                    }
                    default -> {
                        return 0;
                    }
                }
            }

            @Override
            public void set(int i, int j) {
                switch (i) {
                    case PROGRESS_DATA_INDEX -> craftProgress = j;
                    case MAX_PROGRESS_DATA_INDEX -> maxCraftProgress = j;
                    case POWER_DATA_INDEX -> power = j;
                    case MAX_POWER_DATA_INDEX -> maxPower = j;
                }
            }

            @Override
            public int getCount() {
                return CONTAINER_DATA_COUNT;
            }
        };
    }

    private NonNullList<ItemStack> items = NonNullList.withSize(LAST_SLOT_INDEX + 1, ItemStack.EMPTY);

    @Override
    protected @NotNull Component getDefaultName() {
        return AutoWorkbenchBlockEntity.NAME;
    }

    @Override
    protected void loadAdditional(CompoundTag compoundTag, HolderLookup.Provider provider) {
        super.loadAdditional(compoundTag, provider);
        ContainerHelper.loadAllItems(compoundTag, this.items, provider);
        craftProgress = compoundTag.getShort("auto_workbench:craftProgress");
        maxCraftProgress = compoundTag.getShort("auto_workbench:maxCraftProgress");
        power = compoundTag.getInt("auto_workbench:power");
        maxPower = compoundTag.getInt("auto_workbench:maxPower");
    }

    @Override
    protected void saveAdditional(CompoundTag compoundTag, HolderLookup.Provider provider) {
        super.saveAdditional(compoundTag, provider);
        ContainerHelper.saveAllItems(compoundTag, this.items, provider);
        compoundTag.putShort("auto_workbench:craftProgress", (short) craftProgress);
        compoundTag.putShort("auto_workbench:maxCraftProgress", (short) maxCraftProgress);
        compoundTag.putInt("auto_workbench:power", power);
        compoundTag.putInt("auto_workbench:maxPower", maxPower);
    }

    @Override
    public @NotNull NonNullList<ItemStack> getItems() {
        return items;
    }

    @Override
    public void setItems(NonNullList<ItemStack> items) {
        this.items = items;
    }

    @Override
    protected @NotNull AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new AutoWorkbenchMenu(containerId, inventory, this, containerData);
    }

    @Override
    public int getContainerSize() {
        return this.items.size();
    }

    @Override
    public int @NotNull [] getSlotsForFace(Direction direction) {
        return new int[]{SLOT_INPUT, SLOT_OUTPUT};
    }

    @Override
    public boolean canPlaceItemThroughFace(int i, ItemStack itemStack, @Nullable Direction direction) {
        return i == SLOT_INPUT;
    }

    @Override
    public boolean canTakeItemThroughFace(int i, ItemStack itemStack, Direction direction) {
        return i == SLOT_OUTPUT;
    }

    @Override
    public void fillStackedContents(StackedContents stackedContents) {
        this.items.forEach(stackedContents::accountStack);
    }

    private void updateInputs(Level level) {
        ItemStack selected = this.items.get(SLOT_SELECTED_RESULT);
        if(selected.isEmpty()) {
            inputs.clear();
        } else if(!inputs.contains(selected.getItem())) {
            inputs.clear();
            CraftingInput craftingInput = CraftingInput.of(1, 1, List.of(selected));
            level.getRecipeManager().getRecipeFor(ModRecipeTypes.WORKBENCH.get(), craftingInput, level).ifPresent(recipe -> {
                recipe.value().getResults(selected).forEach(itemStack -> inputs.add(itemStack.getItem()));
            });
        }
    }

    private void configure() {
        hasBeenConfigured = true;
        energyPerTick = AutoChippedConfig.WORKBENCH_ENERGY_PER_TICK.get();
        maxCraftProgress = AutoChippedConfig.WORKBENCH_BASE_TICK_PER_CRAFT.get();
        craftProgress = Math.min(craftProgress, maxCraftProgress);
        maxPower = AutoChippedConfig.WORKBENCH_POWER_CAPACITY.get();
        power = Math.min(power, maxPower);
    }

    public void tick(Level level, BlockPos blockPos, BlockState blockState) {
        if(!hasBeenConfigured) {
            configure();
        }
        updateInputs(level);
        ItemStack input = getItem(SLOT_INPUT);
        ItemStack output = getItem(SLOT_OUTPUT);
        ItemStack selected = getItem(SLOT_SELECTED_RESULT);

        if(selected.isEmpty() || input.isEmpty()) {
            craftProgress = 0;
            return;
        }

        if(!inputs.contains(input.getItem())) {
            craftProgress = 0;
            return;
        }

        if(!output.isEmpty() && output.getCount() >= output.getMaxStackSize()) {
            craftProgress = 0;
            return;
        }

        if(!output.isEmpty() && !output.is(selected.getItem())) {
            craftProgress = 0;
            return;
        }

        if(power < energyPerTick) {
            return;
        }

        power -= energyPerTick;
        craftProgress++;
        if(craftProgress >= maxCraftProgress) {
            craftProgress = 0;
            input.setCount(input.getCount() - 1);
            if(input.getCount() == 0) {
                setItem(SLOT_INPUT, ItemStack.EMPTY);
            }
            if(output.isEmpty()) {
                ItemStack newOutput = selected.copy();
                newOutput.setCount(1);
                setItem(SLOT_OUTPUT, newOutput);
            } else {
                output.setCount(output.getCount() + 1);
            }
            setChanged();
        }
    }

    public ContainerData getData() {
        return containerData;
    }

    public int getStoredPower() {
        return power;
    }

    public int getCapacity() {
        return maxPower;
    }

    public void setPower(int newPower) {
        power = newPower;
    }
}