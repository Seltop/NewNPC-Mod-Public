package com.nyfaria.newnpcmod.client.widgets;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;

import java.util.function.Consumer;

public class EntityDisplayWidget<T extends LivingEntity> extends AbstractButton {
    private T entity;
    private Consumer<T> preRender;
    private Consumer<T> postRender;
    private OnPress onPress;
    private float rotation;


    public EntityDisplayWidget(int x, int y, int width, int height, T entity, Consumer<T> preRender, Consumer<T> postRender, OnPress onPress) {
        this(x, y, width, height, entity, preRender, postRender, onPress, 0);
    }
    public EntityDisplayWidget(int x, int y, int width, int height, T entity, Consumer<T> preRender, Consumer<T> postRender, OnPress onPress, float rotation) {
        super(x, y, width, height, Component.empty());
        this.entity = entity;
        this.preRender = preRender;
        this.postRender = postRender;
        this.onPress = onPress;
        this.rotation = rotation;
    }

    @Override
    public void onPress() {
        onPress.onPress(this);
    }

    @Override
    protected void renderWidget(GuiGraphics guiGraphics, int i, int i1, float v) {
        preRender.accept(entity);
        if(isHovered()) {
            guiGraphics.fill(getX(), getY(), getX() + width, getY() + height, 0xFFFFFFFF);
        }
        guiGraphics.fill(getX()+1, getY()+1, getX() + width-1, getY() + height-1, 0xFF000000);
        InventoryScreen.renderEntityInInventoryFollowsMouse(guiGraphics, getX()+30, getY() + height, 30, 0, this.rotation, entity);
        postRender.accept(entity);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput narrationElementOutput) {

    }
    public interface OnPress<T extends LivingEntity> {
        void onPress(EntityDisplayWidget<T> widget);
    }

}
