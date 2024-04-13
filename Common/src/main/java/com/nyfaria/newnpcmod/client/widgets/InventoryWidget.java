package com.nyfaria.newnpcmod.client.widgets;

import com.nyfaria.newnpcmod.api.ModSlider;
import com.nyfaria.newnpcmod.client.screens.NPCScreen;
import com.nyfaria.newnpcmod.client.widgets.api.ParentWidget;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.ElytraItem;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.function.Function;

public class InventoryWidget extends ParentWidget<NPCScreen> {
    private InventorySwitcher<InventoryWidget> inventorySwitcher;
    private ModSlider elytraProgress;
    private FakeSlotWidget MHFakeSlotWidget;
    private FakeSlotWidget OHFakeSlotWidget;
    private FakeSlotWidget bootsFakeSlotWidget;
    private FakeSlotWidget leggingsFakeSlotWidget;
    private FakeSlotWidget chestplateFakeSlotWidget;
    private FakeSlotWidget helmetFakeSlotWidget;
    private FakeSlotWidget arrowsFakeSlotWidget;
    private static final ResourceLocation EMPTY_SLOT_SWORD = new ResourceLocation("textures/item/empty_slot_sword.png");
    public InventoryWidget(@Nullable NPCScreen parent, int pX, int pY, int pWidth, int pHeight, Component pMessage) {
        super(parent, pX, pY, pWidth, pHeight, pMessage);
    }

    @Override
    public void init(boolean rebuild) {
        MHFakeSlotWidget = new FakeSlotWidget(ItemStack.EMPTY, getX(), getY(), 20, 20, EMPTY_SLOT_SWORD, this::setWidget, stack -> {
            parent.entity.getNpcData().getHandItems().set(0, stack.getStack());
            NPCScreen.NPC_DATA.getHandItems().set(0, stack.getStack());
        });
        this.addRenderableWidget(MHFakeSlotWidget);
        OHFakeSlotWidget = new FakeSlotWidget(ItemStack.EMPTY, getX() + 20, getY(), 20, 20, InventoryMenu.EMPTY_ARMOR_SLOT_SHIELD, this::setWidget, stack -> {
            parent.entity.getNpcData().getHandItems().set(1, stack.getStack());
            NPCScreen.NPC_DATA.getHandItems().set(1, stack.getStack());
        });
        this.addRenderableWidget(OHFakeSlotWidget);
        bootsFakeSlotWidget = new FakeSlotWidget(ItemStack.EMPTY, getX() + 40, getY(), 20, 20, InventoryMenu.EMPTY_ARMOR_SLOT_BOOTS, fakeSlot->setWidget(fakeSlot, stack->stack.getItem() instanceof Equipable e && e.getEquipmentSlot() == EquipmentSlot.FEET), stack -> {
            parent.entity.getNpcData().getArmorItems().set(0, stack.getStack());
            NPCScreen.NPC_DATA.getArmorItems().set(0, stack.getStack());
        });
        this.addRenderableWidget(bootsFakeSlotWidget);
        leggingsFakeSlotWidget = new FakeSlotWidget(ItemStack.EMPTY, getX() + 60, getY(), 20, 20, InventoryMenu.EMPTY_ARMOR_SLOT_LEGGINGS, fakeSlot->setWidget(fakeSlot, stack->stack.getItem() instanceof Equipable e && e.getEquipmentSlot() == EquipmentSlot.LEGS), stack -> {
            parent.entity.getNpcData().getArmorItems().set(1, stack.getStack());
            NPCScreen.NPC_DATA.getArmorItems().set(1, stack.getStack());
        });
        this.addRenderableWidget(leggingsFakeSlotWidget);
        chestplateFakeSlotWidget = new FakeSlotWidget(ItemStack.EMPTY, getX() + 80, getY(), 20, 20, InventoryMenu.EMPTY_ARMOR_SLOT_CHESTPLATE, fakeSlot->setWidget(fakeSlot, stack->stack.getItem() instanceof Equipable e && e.getEquipmentSlot() == EquipmentSlot.CHEST), stack -> {
            parent.entity.getNpcData().getArmorItems().set(2, stack.getStack());
            NPCScreen.NPC_DATA.getArmorItems().set(2, stack.getStack());
            if(stack.getStack().getItem() instanceof ElytraItem){
                elytraProgress.visible = true;
            } else {
                elytraProgress.visible = false;
            }
        });
        this.addRenderableWidget(chestplateFakeSlotWidget);
        helmetFakeSlotWidget = new FakeSlotWidget(ItemStack.EMPTY, getX() + 100, getY(), 20, 20, InventoryMenu.EMPTY_ARMOR_SLOT_HELMET, this::setWidget, stack -> {
            parent.entity.getNpcData().getArmorItems().set(3, stack.getStack());
            NPCScreen.NPC_DATA.getArmorItems().set(3, stack.getStack());
        });
        this.addRenderableWidget(helmetFakeSlotWidget);
        arrowsFakeSlotWidget = new FakeSlotWidget(ItemStack.EMPTY, getX() + 120, getY(), 20, 20,null, this::setWidgetFromArrows, stack -> {
            parent.entity.getNpcData().getArmorItems().set(4, stack.getStack());
            NPCScreen.NPC_DATA.getArmorItems().set(4, stack.getStack());
        });
        this.addRenderableWidget(arrowsFakeSlotWidget);
        this.inventorySwitcher = new InventorySwitcher<>(this, getX(), getY() + 20, 200, 200, null);
        this.addRenderableWidget(inventorySwitcher);
        this.elytraProgress = new ModSlider(getX() + (width/2) - 70, getY() + height - 15, 140, 10, Component.literal("Elytra Progress: "), Component.empty(), 0, 1, 0,0.01d,0, true, value -> {
            parent.entity.getNpcData().setElytraProgress(value);
            NPCScreen.NPC_DATA.setElytraProgress(value);
        });
        this.elytraProgress.visible = false;
        this.addRenderableWidget(elytraProgress);
        this.inventorySwitcher.visible = false;
        MHFakeSlotWidget.setStack(parent.entity.getNpcData().getHandItems().get(0), false);
        OHFakeSlotWidget.setStack(parent.entity.getNpcData().getHandItems().get(1), false);
        bootsFakeSlotWidget.setStack(parent.entity.getNpcData().getArmorItems().get(0), false);
        leggingsFakeSlotWidget.setStack(parent.entity.getNpcData().getArmorItems().get(1), false);
        chestplateFakeSlotWidget.setStack(parent.entity.getNpcData().getArmorItems().get(2), false);
        helmetFakeSlotWidget.setStack(parent.entity.getNpcData().getArmorItems().get(3), false);
        arrowsFakeSlotWidget.setStack(parent.entity.getNpcData().getArmorItems().get(4), false);
    }

    public void setWidgetFromArrows(FakeSlotWidget widget) {
        setWidget(widget, stack->stack.getItem() instanceof ArrowItem);
    }
    public void setWidget(FakeSlotWidget widget) {
        setWidget(widget, stack->!stack.isEmpty());
    }
    public void setWidget(FakeSlotWidget widget, Function<ItemStack,Boolean> filter) {
        if(this.inventorySwitcher.attachedFakeSlot == widget){
            this.inventorySwitcher.visible = false;
            this.inventorySwitcher.attachedFakeSlot = null;
            this.inventorySwitcher.setFilter(null);
            this.inventorySwitcher.init(false);
        } else {
            this.inventorySwitcher.visible = true;
            this.inventorySwitcher.attachedFakeSlot = widget;
            this.inventorySwitcher.setX(widget.getX());
            this.inventorySwitcher.setY(widget.getY() + 20);
            this.inventorySwitcher.setFilter(filter);
            this.inventorySwitcher.init(false);
        }
    }
    @Override
    protected void renderBackground(GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick) {

    }

    @Override
    protected void renderForeground(GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick) {

    }
}
