package com.ghostmod.autochipped.client.screens;

import com.ghostmod.autochipped.AutoChipped;
import com.ghostmod.autochipped.common.entity.AutoWorkbenchBlockEntity;
import com.ghostmod.autochipped.common.menu.AutoWorkbenchMenu;
import com.teamresourceful.resourcefullib.client.utils.RenderUtils;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class AutoWorkbenchScreen extends AbstractContainerScreen<AutoWorkbenchMenu> {
    public static final int SLOTS_X_OFFSET = 8;
    public static final int SLOTS_Y_OFFSET = 69;
    public static final int SLOTS_WIDTH = 168;
    public static final int SLOTS_HEIGHT = 74;
    public static final int SLOTS_ROWS = 4;
    public static final int OUTPUT_X_OFFSET = 110;
    public static final int OUTPUT_Y_OFFSET = 18;

    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(AutoChipped.MOD_ID, "textures/gui/container/auto_workbench.png");
    private static final ResourceLocation PROGRESS_SPRITE = ResourceLocation.fromNamespaceAndPath(AutoChipped.MOD_ID, "progress");
    private static final ResourceLocation POWER_SPRITE = ResourceLocation.fromNamespaceAndPath(AutoChipped.MOD_ID, "power_bar");

    protected Double scrollAmount = 0.0;
    protected GridLayout grid;
    protected final List<SlotWidget> slotWidgets = new ArrayList<>();
    protected int craftOptionsFlag = 0;
    protected ItemStack selectedResult = ItemStack.EMPTY;

    public AutoWorkbenchScreen(AutoWorkbenchMenu menu, Inventory inventory, Component component) {
        super(menu, inventory, component);
        this.imageWidth = 185;
        this.imageHeight = 256;
    }

    @Override
    protected void init() {
        super.init();
        addSlotWidgets();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(graphics, mouseX, mouseY, partialTick);
        int left = (width - imageWidth) / 2;
        int top = (height - imageHeight) / 2;

        // Render the selected result
        if(!selectedResult.isEmpty()) {
            graphics.drawString(font, selectedResult.getHoverName(), left + SLOTS_X_OFFSET, top + 54, 0x252628, false);
        }
        // Render player inventory title
        graphics.drawString(font, playerInventoryTitle, left + SLOTS_X_OFFSET, top + 149, 0x252628, false);

        // Adjust grid position for scrolling
        if(grid != null) {
            grid.setY(top + SLOTS_Y_OFFSET - scrollAmount.intValue());
        }

        // Render slots
        try (var ignored = RenderUtils.createScissorBox(Objects.requireNonNull(minecraft), graphics.pose(), left + SLOTS_X_OFFSET, top + SLOTS_Y_OFFSET, SLOTS_WIDTH, SLOTS_HEIGHT)) {
            slotWidgets.forEach(widget -> widget.renderWidget(graphics, mouseX, mouseY, partialTick));
        }
        // Render tooltips for slots
        slotWidgets.forEach(widget -> widget.renderTooltip(graphics, font, mouseX, mouseY));

        // Render a ghost item if output is empty showing what the selected result is
        if(!selectedResult.isEmpty() && !menu.slots.get(AutoWorkbenchBlockEntity.SLOT_OUTPUT).hasItem()) {
            graphics.renderItem(selectedResult, left + OUTPUT_X_OFFSET, top + OUTPUT_Y_OFFSET, 0);
            graphics.pose().pushPose();
            graphics.pose().translate(0, 0, 200);
            graphics.fill(left + OUTPUT_X_OFFSET, top + OUTPUT_Y_OFFSET, left + OUTPUT_X_OFFSET + 16, top + OUTPUT_Y_OFFSET + 16, 0x805B5C5D);
            graphics.pose().popPose();
        }
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float f, int i, int j) {
        int left = (width - imageWidth) / 2;
        int top = (height - imageHeight) / 2;

        // Render background
        graphics.blit(TEXTURE, left, top, 0, 0, imageWidth, imageHeight);
        // Render progress bar sprite
        int width = Mth.ceil(menu.getProgress() * 27.0F);
        graphics.pose().pushPose();
        graphics.pose().translate(0, 0, 50);
        // Should take in sprite, sprite width/height, sprite start x/y, screen x/y, tint color, sprite width/height to draw
        // The progress bar sprite size is 27/13
        graphics.blitSprite(PROGRESS_SPRITE, 27, 13, 0, 0, left + 71, top + 19, 0xFFFFFFFF, width, 13);
        graphics.pose().popPose();

        // Render power bar
        int powerHeight = Mth.ceil(menu.getPowerLevel() * 31.0F);
        graphics.pose().pushPose();
        graphics.pose().translate(0, 31 - powerHeight, 50);
        // The power bar sprite size is 9/31
        graphics.blitSprite(POWER_SPRITE, 9, 31, 0, 0, left + 165, top + 12, 0xFFFFFFFF, 9, powerHeight);
        graphics.pose().popPose();
    }
    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int i, int j) {}

    @Override
    protected void containerTick() {
        super.containerTick();
        selectedResult = menu.getSelectedResult();
        int menuFlag = menu.craftOptionsChangedFlag();
        // Test if things have changed to recalculate the slots
        if(menuFlag != this.craftOptionsFlag) {
            craftOptionsFlag = menuFlag;
            addSlotWidgets();
        }
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (menu.getCraftOptionResults().size() <= SLOTS_ROWS * 9) return false;
        setScrollAmount(scrollAmount - scrollY * 16 / 2f);
        return true;
    }

    private void setScrollAmount(double amount) {
        int rows = Mth.ceil(menu.getCraftOptionResults().size() / 9f);
        scrollAmount = Mth.clamp(amount, 0, rows * 19 - SLOTS_HEIGHT);
    }

    private void addSlotWidgets() {
        int numSlots = slotWidgets.size();
        slotWidgets.forEach(this::removeWidget);
        slotWidgets.clear();

        int left = (width - imageWidth) / 2;
        int top = (height - imageHeight) / 2;

        // Set up the slots and grid for all crafting option results
        grid = new GridLayout(left + SLOTS_X_OFFSET, top + SLOTS_Y_OFFSET);
        List<ItemStack> results = menu.getCraftOptionResults();
        int rows = Math.max(SLOTS_ROWS, Mth.ceil(results.size() / 9f));
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < rows; j++) {
                int index = i + j * 9;
                ItemStack stack = results.size() > index ? results.get(index) : ItemStack.EMPTY;
                SlotWidget slot = addWidget(new SlotWidget(stack, menu, top + SLOTS_Y_OFFSET, top + SLOTS_Y_OFFSET + SLOTS_HEIGHT));
                grid.addChild(slot, j, i);
                slotWidgets.add(slot);
            }
        }
        grid.arrangeElements();
        if(slotWidgets.size() != numSlots) {
            scrollAmount = 0.0;
        }
    }
}
