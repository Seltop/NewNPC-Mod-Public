package com.nyfaria.newnpcmod.client.widgets;

import com.nyfaria.newnpcmod.Constants;
import com.nyfaria.newnpcmod.client.widgets.api.ParentWidget;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

public class AreYouSureWidget<T extends Screen> extends ParentWidget<T> {
    private Button.OnPress yes = (button) -> {
    };
    private Button.OnPress no = (button) -> {
    };

    public AreYouSureWidget(@Nullable T parent, int pX, int pY, int pWidth, int pHeight, Component pMessage) {
        super(parent, pX, pY, pWidth, pHeight, pMessage);
    }

    @Override
    public void init(boolean rebuild) {
        Button yesButton = ModButton.modBuilder(Component.translatable(Constants.MODID + ".button.yes"), this::yes).pos(getX()+width/2 - 32, getY()+height/2).size(30, 20).build();
        Button noButton = ModButton.modBuilder(Component.translatable(Constants.MODID + ".button.no"), this::no).pos(getX()+width/2 + 2, getY()+height/2).size(30, 20).build();
        this.addRenderableWidget(yesButton);
        this.addRenderableWidget(noButton);
    }

    public void yes(Button button) {
        this.yes.onPress(button);
    }

    public void no(Button button) {
        this.no.onPress(button);
    }

    public void setYes(Button.OnPress pYes) {
        this.yes = pYes;
        init(true);
    }

    public void setNo(Button.OnPress pNo) {
        this.no = pNo;
        init(true);
    }

    @Override
    protected void renderBackground(GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick) {
        pGuiGraphics.fill(this.getX(), this.getY(), this.getX() + this.width, this.getY() + this.height, 0xFFFFFFFF);
        pGuiGraphics.fill(this.getX() + 1, this.getY() + 1, this.getX() + this.width - 1, this.getY() + this.height - 1, 0xFF000000);
        pGuiGraphics.drawCenteredString(Minecraft.getInstance().font, this.getMessage(), this.getX() + this.width / 2, this.getY() + 10, 0xFFFFFFFF);
    }

    @Override
    protected void renderForeground(GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick) {

    }
}
