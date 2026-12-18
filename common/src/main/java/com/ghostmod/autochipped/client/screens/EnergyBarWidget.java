package com.ghostmod.autochipped.client.screens;

import com.ghostmod.autochipped.AutoChipped;
import com.ghostmod.autochipped.common.menu.AutoWorkbenchMenu;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class EnergyBarWidget extends AbstractWidget {
    public static final ResourceLocation ENERGY_BAR_SPITE = ResourceLocation.fromNamespaceAndPath(AutoChipped.MOD_ID, "power_bar");
    public static final int WIDTH = 9;
    public static final int HEIGHT = 31;

    protected AutoWorkbenchMenu menu;

    public EnergyBarWidget(int x, int y, AutoWorkbenchMenu menu) {
        super(x, y, WIDTH, HEIGHT, CommonComponents.EMPTY);
        this.menu = menu;
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        int powerHeight = Mth.ceil(this.menu.getPowerLevel() * (float)HEIGHT);
        graphics.pose().pushPose();
        graphics.pose().translate(0, HEIGHT - powerHeight, 50);
        graphics.blitSprite(ENERGY_BAR_SPITE, WIDTH, HEIGHT, 0, 0, this.getX(), this.getY(), 0, WIDTH, powerHeight);
        graphics.pose().popPose();
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput narrationElementOutput) {

    }

    public void renderTooltip(GuiGraphics graphics, Font font, int mouseX, int mouseY) {
        if(!isMouseOver(mouseX, mouseY)) {
            return;
        }
        graphics.renderTooltip(font, menu.getPowerDisplay(), mouseX, mouseY);
    }
}
