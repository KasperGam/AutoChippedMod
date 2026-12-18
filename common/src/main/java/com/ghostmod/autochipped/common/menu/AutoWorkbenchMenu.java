package com.ghostmod.autochipped.common.menu;

import com.ghostmod.autochipped.common.entity.AutoWorkbenchBlockEntity;
import com.ghostmod.autochipped.common.registries.ModBlocks;
import com.ghostmod.autochipped.common.registries.ModMenus;
import dev.architectury.platform.Platform;
import earth.terrarium.chipped.common.registry.ModRecipeTypes;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import java.util.ArrayList;
import java.util.List;

public class AutoWorkbenchMenu extends AbstractContainerMenu {
    public static int INVENTORY_OFFSET_X = 9;
    public static int INVENTORY_OFFSET_Y = 165;
    public static int HOTBAR_OFFSET_Y = 230;
    public static int INVENTORY_SLOT_GAP = 3;
    public static int INPUT_OFFSET_X = 48;
    public static int INPUT_OFFSET_Y= 18;
    public static int OUTPUT_OFFSET_X = 110;
    public static int INVENTORY_SLOT_SIZE = 16 + INVENTORY_SLOT_GAP;

    public Inventory inventory;
    public AutoWorkbenchBlockEntity blockEntity;
    public Level level;
    protected ArrayList<ItemStack> craftOptionResults = new ArrayList<ItemStack>();
    protected Item craftOptionsFor = null;
    protected int craftOptionsChanged = 0;
    protected final ContainerData containerData;

    public AutoWorkbenchMenu(int containerId, Inventory inventory, FriendlyByteBuf extraData) {
        this(containerId, inventory, (AutoWorkbenchBlockEntity) inventory.player.level().getBlockEntity(extraData.readBlockPos()), new SimpleContainerData(AutoWorkbenchBlockEntity.CONTAINER_DATA_COUNT));
    }

    public AutoWorkbenchMenu(int containerId, Inventory inventory, AutoWorkbenchBlockEntity blockEntity, ContainerData containerData) {
        super(ModMenus.AUTO_WORKBENCH_MENU.get(), containerId);
        this.inventory = inventory;
        this.blockEntity = blockEntity;
        this.level = inventory.player.level();
        this.containerData = containerData;

        addSlot(new WorkbenchInputSlot(blockEntity, AutoWorkbenchBlockEntity.SLOT_INPUT, INPUT_OFFSET_X, INPUT_OFFSET_Y, this::updateCraftOptions));
        addSlot(new OutputSlot(blockEntity, AutoWorkbenchBlockEntity.SLOT_OUTPUT, OUTPUT_OFFSET_X, INPUT_OFFSET_Y));
        addSlot(new WorkbenchSelectedResultSlot(blockEntity, AutoWorkbenchBlockEntity.SLOT_SELECTED_RESULT, 0, 0, (item) -> updateCraftOptions(blockEntity.getItem(AutoWorkbenchBlockEntity.SLOT_INPUT))));

        addPlayerInvSlots();
        addDataSlots(containerData);
        updateCraftOptions(blockEntity.getItem(AutoWorkbenchBlockEntity.SLOT_INPUT));
    }

    @Override
    public @NotNull ItemStack quickMoveStack(Player player, int i) {
        Slot sourceSlot = slots.get(i);
        if(!sourceSlot.hasItem()) {
            return ItemStack.EMPTY;
        }

        ItemStack sourceStack = sourceSlot.getItem();
        ItemStack stackCopy = sourceStack.copy();
        if(i > AutoWorkbenchBlockEntity.LAST_SLOT_INDEX) {
            // Moving from player inv to workbench, see if input slot can take the items
            if(!moveItemStackTo(sourceStack, AutoWorkbenchBlockEntity.SLOT_INPUT, AutoWorkbenchBlockEntity.SLOT_INPUT + 1, false)) {
                return ItemStack.EMPTY;
            }
        } else {
            // Moving from workbench to player inv
            if(!moveItemStackTo(sourceStack, AutoWorkbenchBlockEntity.LAST_SLOT_INDEX + 1, AutoWorkbenchBlockEntity.LAST_SLOT_INDEX + 1 + 36, false)) {
                return ItemStack.EMPTY;
            }
        }

        if (sourceStack.getCount() == 0) {
            sourceSlot.set(ItemStack.EMPTY);
        } else {
            sourceSlot.setChanged();
        }
        sourceSlot.onTake(player, sourceStack);
        return stackCopy;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(ContainerLevelAccess.create(level, blockEntity.getBlockPos()), player, ModBlocks.AUTO_WORKBENCH.get());
    }

    public void updateCraftOptions(ItemStack newInput) {
        ItemStack selectedResult = blockEntity.getItem(AutoWorkbenchBlockEntity.SLOT_SELECTED_RESULT);
        ItemStack input = newInput.isEmpty() ? selectedResult : newInput;
        if(input.isEmpty()) {
            craftOptionsFor = null;
            if(!craftOptionResults.isEmpty()) {
                craftOptionResults.clear();
                craftOptionsChanged++;
            }
        } else if(craftOptionsFor != input.getItem()) {
            craftOptionResults.clear();
            craftOptionResults.addAll(getCraftOptions(input));
            craftOptionsFor = input.getItem();
            craftOptionsChanged++;
        }
    }

    public float getProgress() {
        int prog = this.containerData.get(AutoWorkbenchBlockEntity.PROGRESS_DATA_INDEX);
        int max = this.containerData.get(AutoWorkbenchBlockEntity.MAX_PROGRESS_DATA_INDEX);
        if(prog == 0 || max == 0) {
            return 0F;
        } else {
            return Mth.clamp((float)prog / (float)max, 0.0F, 1.0F);
        }
    }

    public Component getPowerDisplay() {
        int power = this.containerData.get(AutoWorkbenchBlockEntity.POWER_DATA_INDEX);
        int maxPower = this.containerData.get(AutoWorkbenchBlockEntity.MAX_POWER_DATA_INDEX);
        String unit = "FE";
        if(Platform.isFabric()) {
            unit = "E";
        }
        return Component.translatable("tooltip.auto_chipped.auto_workbench.power", power, maxPower, unit);
    }

    public float getPowerLevel() {
        int power = this.containerData.get(AutoWorkbenchBlockEntity.POWER_DATA_INDEX);
        int maxPower = this.containerData.get(AutoWorkbenchBlockEntity.MAX_POWER_DATA_INDEX);
        if(maxPower == 0) {
            return 0F;
        }
        return Mth.clamp((float)power / (float)maxPower, 0.0F, 1.0F);
    }

    protected List<ItemStack> getCraftOptions(ItemStack item) {
        ArrayList<ItemStack> results = new ArrayList<>();
        CraftingInput craftingInput = CraftingInput.of(1, 1, List.of(item));
        level.getRecipeManager().getRecipeFor(ModRecipeTypes.WORKBENCH.get(), craftingInput, level).ifPresent(recipe -> {
            results.addAll(recipe.value().getResults(item).toList());
        });

        return results;
    }

    private void addPlayerInvSlots() {
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 9; j++) {
                addSlot(new Slot(inventory, 9 + j + i * 9, INVENTORY_OFFSET_X + j * INVENTORY_SLOT_SIZE,
                        INVENTORY_OFFSET_Y + i * INVENTORY_SLOT_SIZE));
            }
        }

        for (int i = 0; i < 9; i++) {
            addSlot(new Slot(inventory, i, INVENTORY_OFFSET_X + i * INVENTORY_SLOT_SIZE, HOTBAR_OFFSET_Y));
        }
    }

    public ArrayList<ItemStack> getCraftOptionResults() {
        return craftOptionResults;
    }

    public Level getLevel() {
        return level;
    }

    public int craftOptionsChangedFlag() {
        return craftOptionsChanged;
    }

    public ItemStack getSelectedResult() {
        return blockEntity.getItem(AutoWorkbenchBlockEntity.SLOT_SELECTED_RESULT);
    }
}
