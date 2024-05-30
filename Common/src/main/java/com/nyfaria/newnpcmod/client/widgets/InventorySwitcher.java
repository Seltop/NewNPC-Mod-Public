package com.nyfaria.newnpcmod.client.widgets;

import com.nyfaria.newnpcmod.api.HypixelItems;
import com.nyfaria.newnpcmod.client.widgets.api.ParentWidget;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.function.Function;

public class InventorySwitcher<T extends GuiEventListener> extends ParentWidget<T> {
    private InventorySelectorWidget<InventorySwitcher<?>> inventorySelectorWidget;
    FakeSlotWidget playerInventory;
    FakeSlotWidget skyBlockInventory;
    FakeSlotWidget bedwarsInventory;
    FakeSlotWidget attachedFakeSlot;
    Function<ItemStack, Boolean> equipmentSlot = null;

    public InventorySwitcher(T parent, int pX, int pY, int pWidth, int pHeight, FakeSlotWidget attachedFakeSlot) {
        super(parent, pX, pY, pWidth, pHeight, Component.empty());
        this.attachedFakeSlot = attachedFakeSlot;
    }

    public Function<ItemStack, Boolean> getFilter() {
        return equipmentSlot;
    }

    public void setFilter(Function<ItemStack, Boolean> equipmentSlot) {
        this.equipmentSlot = equipmentSlot;
    }

    @Override
    public void init(boolean rebuild) {
        clearWidgets();
        ItemStack stack = new ItemStack(Items.PLAYER_HEAD);
        stack.getOrCreateTag().putString("SkullOwner", Minecraft.getInstance().player.getDisplayName().getString());
        stack.setHoverName(Component.literal("Player Inventory"));
        playerInventory = new FakeSlotWidget(stack, getX(), getY(), 20, 20, null, widget -> {
            if(inventorySelectorWidget.visible && inventorySelectorWidget.getX() == widget.getX() && inventorySelectorWidget.getY() == widget.getY() + 20){
                inventorySelectorWidget.setItems(null);
                inventorySelectorWidget.init(false);
                inventorySelectorWidget.visible = false;
            } else {
                inventorySelectorWidget.setItems(filter(Minecraft.getInstance().player.getInventory().items));
                inventorySelectorWidget.attachedFakeSlot = attachedFakeSlot;
                inventorySelectorWidget.setX(widget.getX());
                inventorySelectorWidget.setY(widget.getY() + 20);
                inventorySelectorWidget.init(false);
                inventorySelectorWidget.visible = true;
            }
        }, null, false);
        this.addRenderableWidget(playerInventory);
        ItemStack stack1 = new ItemStack(Items.GRASS_BLOCK);
        stack1.setHoverName(Component.literal("SkyBlock Inventory"));
        skyBlockInventory = new FakeSlotWidget(stack1, getX() + 20, getY(), 20, 20, null, widget -> {
            if(inventorySelectorWidget.visible && inventorySelectorWidget.getX() == widget.getX() && inventorySelectorWidget.getY() == widget.getY() + 20){
                inventorySelectorWidget.setItems(null);
                inventorySelectorWidget.init(false);
                inventorySelectorWidget.visible = false;
            } else {
                inventorySelectorWidget.setItems(filter(HypixelItems.skyblock()));
                inventorySelectorWidget.attachedFakeSlot = attachedFakeSlot;
                inventorySelectorWidget.setX(widget.getX());
                inventorySelectorWidget.setY(widget.getY() + 20);
                inventorySelectorWidget.init(false);
                inventorySelectorWidget.visible = true;
            }
        }, null, false);
        this.addRenderableWidget(skyBlockInventory);
        ItemStack stack2 = new ItemStack(Items.RED_BED);
        stack2.setHoverName(Component.literal("Bedwars Inventory"));
        bedwarsInventory = new FakeSlotWidget(stack2, getX() + 40, getY(), 20, 20, null, widget -> {
            if(inventorySelectorWidget.visible && inventorySelectorWidget.getX() == widget.getX() && inventorySelectorWidget.getY() == widget.getY() + 20){
                inventorySelectorWidget.setItems(null);
                inventorySelectorWidget.init(false);
                inventorySelectorWidget.visible = false;
            } else {
                inventorySelectorWidget.setItems(filter(HypixelItems.bedwars()));
                inventorySelectorWidget.attachedFakeSlot = attachedFakeSlot;
                inventorySelectorWidget.setX(widget.getX());
                inventorySelectorWidget.setY(widget.getY() + 20);
                inventorySelectorWidget.init(false);
                inventorySelectorWidget.visible = true;
            }
        }, null, false);
        this.addRenderableWidget(bedwarsInventory);
        this.inventorySelectorWidget = new InventorySelectorWidget<>(this, getX(), getY() + 20, 120, 100, null);
        this.addRenderableWidget(inventorySelectorWidget);
        this.inventorySelectorWidget.visible = false;
    }

    private NonNullList<ItemStack> filter(NonNullList<ItemStack> items) {
        NonNullList<ItemStack> filtered = NonNullList.create();
        if(getFilter() == null ) {
            filtered.addAll(items);
            return filtered;
        }
        for (ItemStack stack : items) {
            if (getFilter().apply(stack)) {
                filtered.add(stack);
            }
        }
        return filtered;
    }

    @Override
    protected void renderBackground(GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick) {

    }

    @Override
    protected void renderForeground(GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick) {

    }
}
