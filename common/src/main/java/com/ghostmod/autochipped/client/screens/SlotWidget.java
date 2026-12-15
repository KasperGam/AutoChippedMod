package com.ghostmod.autochipped.client.screens;

import com.ghostmod.autochipped.AutoChipped;
import com.ghostmod.autochipped.common.menu.AutoWorkbenchMenu;
import com.ghostmod.autochipped.common.network.SelectResultPayload;
import dev.architectury.networking.NetworkManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class SlotWidget extends AbstractWidget {
    protected static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(AutoChipped.MOD_ID, "textures/gui/sprites/slot.png");

    protected int minY;
    protected int maxY;
    protected ItemStack itemStack;
    protected AutoWorkbenchMenu menu;

    public SlotWidget(ItemStack itemStack, AutoWorkbenchMenu menu, int minY, int maxY) {
        super(0, 0, 19, 19, CommonComponents.EMPTY);
        this.minY = minY;
        this.maxY = maxY;
        this.itemStack = itemStack;
        this.menu = menu;
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        int x = getX();
        int y = getY();

        this.visible = y + getHeight() > this.minY && y < this.maxY;
        if(this.visible) {
            graphics.blit(TEXTURE, x, y, 0F, 0F, 19, 19, 19, 19);

            boolean isHighlighted = isMouseOver(mouseX, mouseY);

            graphics.renderItem(itemStack, x + 1, y + 1);
            if (isHighlighted) {
                graphics.fillGradient(RenderType.guiOverlay(), x + 1, y + 1, x + 1 + 16, y + 1 + 16, -2130706433, -2130706433, 0);
            }
        }
    }

    public void renderTooltip(GuiGraphics graphics, Font font, int mouseX, int mouseY) {
        if (isMouseOver(mouseX, mouseY) && !itemStack.isEmpty()) {
            graphics.renderTooltip(font, Screen.getTooltipFromItem(Minecraft.getInstance(), itemStack), itemStack.getTooltipImage(), mouseX, mouseY);
        }
    }

    @Override
    public boolean isMouseOver(double mouseX, double mouseY) {
        return super.isMouseOver(mouseX, mouseY) && mouseY >= minY && mouseY <= maxY;
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput narrationElementOutput) {}

    @Override
    public void onClick(double mouseX, double mouseY) {
        // Update server on the new selected result we want
        if(menu.level.isClientSide && this.itemStack != ItemStack.EMPTY && this.itemStack.getItem() != Items.AIR) {
            ItemStack toSend = this.itemStack.copy();
            toSend.setCount(1);
            NetworkManager.sendToServer(new SelectResultPayload(toSend, menu.blockEntity.getBlockPos()));
        }
    }
}
