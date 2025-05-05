package com.nyfaria.newnpcmod.client.widgets;

import com.nyfaria.newnpcmod.Constants;
import com.nyfaria.newnpcmod.api.ModSlider;
import com.nyfaria.newnpcmod.api.ModUtils;
import com.nyfaria.newnpcmod.api.NPCData;
import com.nyfaria.newnpcmod.client.screens.NPCScreen;
import com.nyfaria.newnpcmod.client.widgets.api.ModCheckBox;
import com.nyfaria.newnpcmod.client.widgets.api.ParentWidget;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.Saddleable;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ElytraItem;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.FireworkRocketItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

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
    private ModCheckBox useMainItem;
    private ModCheckBox useOffHandItem;
    private ModCheckBox saddled;
    private ModCheckBox pickup;
    private static final ResourceLocation EMPTY_SLOT_SWORD = new ResourceLocation("textures/item/empty_slot_sword.png");

    public InventoryWidget(@Nullable NPCScreen parent, int pX, int pY, int pWidth, int pHeight, Component pMessage) {
        super(parent, pX, pY, pWidth, pHeight, pMessage);
    }

    @Override
    public void init(boolean rebuild) {
        MHFakeSlotWidget = new FakeSlotWidget(ItemStack.EMPTY, getX() + 20, getY() + 5,  20, 20, EMPTY_SLOT_SWORD, this::setWidget, stack -> {
//            parent.entity.getNpcData().getHandItems().set(0, stack.getStack().isEmpty() ? ItemStack.EMPTY :  stack.getStack().copy());
            if(stack.getStack().isEmpty()){
                NPCScreen.NPC_DATA.getHandItems().set(0, ItemStack.EMPTY);
            } else {
                NPCScreen.NPC_DATA.getHandItems().set(0, stack.getStack().copy());
            }
//            NPCScreen.NPC_DATA.getHandItems().set(0, stack.getStack().isEmpty() ? ItemStack.EMPTY :  stack.getStack().copy());
            useMainItem.visible = !stack.getStack().isEmpty();
        });
        this.addRenderableWidget(MHFakeSlotWidget);
        OHFakeSlotWidget = new FakeSlotWidget(ItemStack.EMPTY, getX() + 20 + 20, getY() + 5,  20, 20, InventoryMenu.EMPTY_ARMOR_SLOT_SHIELD, this::setWidget, stack -> {
//            parent.entity.getNpcData().getHandItems().set(1, stack.getStack().isEmpty() ? ItemStack.EMPTY : stack.getStack().copy());
            if(stack.getStack().isEmpty()){
                NPCScreen.NPC_DATA.getHandItems().set(1, ItemStack.EMPTY);
            } else {
                NPCScreen.NPC_DATA.getHandItems().set(1, stack.getStack().copy());
            }
//            NPCScreen.NPC_DATA.getHandItems().set(1,  stack.getStack().isEmpty() ? ItemStack.EMPTY : stack.getStack().copy());
            useOffHandItem.visible = !stack.getStack().isEmpty();
        });
        this.addRenderableWidget(OHFakeSlotWidget);
        bootsFakeSlotWidget = new FakeSlotWidget(ItemStack.EMPTY, getX() + 20 + 40, getY() + 5,  20, 20, InventoryMenu.EMPTY_ARMOR_SLOT_BOOTS, fakeSlot -> setWidget(fakeSlot, stack -> stack.getItem() instanceof Equipable e && e.getEquipmentSlot() == EquipmentSlot.FEET), stack -> {
            parent.entity.getNpcData().getArmorItems().set(0, stack.getStack().isEmpty() ? ItemStack.EMPTY : stack.getStack().copy());
            NPCScreen.NPC_DATA.getArmorItems().set(0, stack.getStack().copy());
        });
        this.addRenderableWidget(bootsFakeSlotWidget);
        leggingsFakeSlotWidget = new FakeSlotWidget(ItemStack.EMPTY, getX() + 20 + 60, getY() + 5,  20, 20, InventoryMenu.EMPTY_ARMOR_SLOT_LEGGINGS, fakeSlot -> setWidget(fakeSlot, stack -> stack.getItem() instanceof Equipable e && e.getEquipmentSlot() == EquipmentSlot.LEGS), stack -> {
            parent.entity.getNpcData().getArmorItems().set(1, stack.getStack().copy());
            NPCScreen.NPC_DATA.getArmorItems().set(1, stack.getStack().copy());
        });
        this.addRenderableWidget(leggingsFakeSlotWidget);
        chestplateFakeSlotWidget = new FakeSlotWidget(ItemStack.EMPTY, getX() + 20 + 80, getY() + 5,  20, 20, InventoryMenu.EMPTY_ARMOR_SLOT_CHESTPLATE, fakeSlot -> setWidget(fakeSlot, stack -> stack.getItem() instanceof Equipable e && e.getEquipmentSlot() == EquipmentSlot.CHEST), stack -> {
            parent.entity.getNpcData().getArmorItems().set(2, stack.getStack().copy());
            NPCScreen.NPC_DATA.getArmorItems().set(2, stack.getStack().copy());
            if (stack.getStack().getItem() instanceof ElytraItem) {
                elytraProgress.visible = true;
            } else {
                elytraProgress.visible = false;
            }
        });
        this.addRenderableWidget(chestplateFakeSlotWidget);
        helmetFakeSlotWidget = new FakeSlotWidget(ItemStack.EMPTY, getX() + 20 + 100, getY() + 5,  20, 20, InventoryMenu.EMPTY_ARMOR_SLOT_HELMET, this::setWidget, stack -> {
            parent.entity.getNpcData().getArmorItems().set(3, stack.getStack().copy());
            NPCScreen.NPC_DATA.getArmorItems().set(3, stack.getStack().copy());
        });
        this.addRenderableWidget(helmetFakeSlotWidget);
        arrowsFakeSlotWidget = new FakeSlotWidget(ItemStack.EMPTY, getX() + 20 + 120, getY() + 5,  20, 20, new ResourceLocation(Constants.MODID, "textures/gui/arrow.png"), this::setWidgetFromArrows, stack -> {
            parent.entity.getNpcData().getArmorItems().set(4, stack.getStack().copy());
            NPCScreen.NPC_DATA.getArmorItems().set(4, stack.getStack().copy());
            ItemStack bow;
            if (NPCScreen.getNpcData().getHandItems().get(0).getItem() instanceof BowItem) {
                bow = NPCScreen.getNpcData().getHandItems().get(0);
            } else if (NPCScreen.getNpcData().getHandItems().get(0).getItem() instanceof CrossbowItem) {
                bow = NPCScreen.getNpcData().getHandItems().get(0);
                if (stack.getStack().getCount() > 3) {
                    bow.getOrCreateTag().putBoolean("charged", true);
                    if (bow.is(Items.FIREWORK_ROCKET)) {
                        CrossbowItem.addChargedProjectile(bow, Items.FIREWORK_ROCKET.getDefaultInstance());
                    } else {
                    }
                } else {
                    bow.getOrCreateTag().remove("charged");
                    CrossbowItem.addChargedProjectile(bow, Items.ARROW.getDefaultInstance());
                }
            } else if (NPCScreen.getNpcData().getHandItems().get(1).getItem() instanceof BowItem) {
                bow = NPCScreen.getNpcData().getHandItems().get(1);
            } else if (NPCScreen.getNpcData().getHandItems().get(1).getItem() instanceof CrossbowItem) {
                bow = NPCScreen.getNpcData().getHandItems().get(1);
                if (stack.getStack().getCount() > 3) {
                    bow.getOrCreateTag().putBoolean("charged", true);
                    if (bow.is(Items.FIREWORK_ROCKET)) {
                        CrossbowItem.addChargedProjectile(bow, Items.FIREWORK_ROCKET.getDefaultInstance());
                    } else {
                    }
                } else {
                    bow.getOrCreateTag().remove("charged");
                    CrossbowItem.addChargedProjectile(bow, Items.ARROW.getDefaultInstance());
                }
            }
        });
        this.addRenderableWidget(arrowsFakeSlotWidget);
        this.inventorySwitcher = new InventorySwitcher<>(this, getX() + 20, getY() + 20, 200, 200, null);
        this.addRenderableWidget(inventorySwitcher);
        this.elytraProgress = new ModSlider(getX() + 4, getY() + height - 20, width / 2 - 3, 10, Component.literal("Elytra Progress: "), Component.empty(), 0, 1, 0, 0.01d, 0, true, value -> {
            parent.entity.getNpcData().setElytraProgress(value);
            NPCScreen.NPC_DATA.setElytraProgress(value);
        });
        this.elytraProgress.visible = chestplateFakeSlotWidget.getStack().is(Items.ELYTRA);
        this.addRenderableWidget(elytraProgress);
        this.inventorySwitcher.visible = false;
        useMainItem = new ModCheckBox(getX() + 4, getY() + 5 + height - 47, 10, 10, Component.literal("Use Main Hand Item"), parent.entity.getNpcData().isUsingRightHand(), true) {
            @Override
            public void onPress() {
                super.onPress();
                parent.entity.getNpcData().setUsingRightHand(this.selected());
                NPCScreen.NPC_DATA.setUsingRightHand(this.selected());
                if (useOffHandItem.selected()) {
                    useOffHandItem.onPress();
                }
            }
        };
        this.addRenderableWidget(useMainItem);
        useMainItem.visible = !MHFakeSlotWidget.getStack().isEmpty();
        useOffHandItem = new ModCheckBox(getX() + 4, getY() + 5 + height - 36, 10, 10, Component.literal("Use Off Hand Item"), parent.entity.getNpcData().isUsingLeftHand(), true) {
            @Override
            public void onPress() {
                super.onPress();
                parent.entity.getNpcData().setUsingLeftHand(this.selected());
                NPCScreen.NPC_DATA.setUsingLeftHand(this.selected());
                if (useMainItem.selected()) {
                    useMainItem.onPress();
                }
            }
        };
        this.addRenderableWidget(useOffHandItem);
        useOffHandItem.visible = !OHFakeSlotWidget.getStack().isEmpty();

        saddled = new ModCheckBox(getX() + 4, getY() + 5 + height - 25, 10, 10, Component.literal("Saddled"), parent.entity.getNpcData().isSaddled, true) {
            @Override
            public void onPress() {
                super.onPress();
                parent.entity.getNpcData().isSaddled = this.selected();
                NPCScreen.NPC_DATA.isSaddled = this.selected();
            }
        };
        this.addRenderableWidget(saddled);
        saddled.visible = (parent.entity.currentEntity instanceof Saddleable);

        pickup = new ModCheckBox(getX() + 4, getY() + 5 + height - 25, 10, 10, Component.literal("Pickup Items"), parent.entity.getNpcData().canPickupItems, true) {
            @Override
            public void onPress() {
                super.onPress();
                parent.entity.getNpcData().canPickupItems = this.selected();
                NPCScreen.NPC_DATA.canPickupItems = this.selected();
            }
        };
        this.addRenderableWidget(pickup);
        pickup.visible = true;

        MHFakeSlotWidget.setStack(parent.entity.getNpcData().getHandItems().get(0), false);
        OHFakeSlotWidget.setStack(parent.entity.getNpcData().getHandItems().get(1), false);
        bootsFakeSlotWidget.setStack(parent.entity.getNpcData().getArmorItems().get(0), false);
        leggingsFakeSlotWidget.setStack(parent.entity.getNpcData().getArmorItems().get(1), false);
        chestplateFakeSlotWidget.setStack(parent.entity.getNpcData().getArmorItems().get(2), false);
        helmetFakeSlotWidget.setStack(parent.entity.getNpcData().getArmorItems().get(3), false);
        arrowsFakeSlotWidget.setStack(parent.entity.getNpcData().getArmorItems().get(4), false);

        createTransformBoxes(() -> NPCScreen.getNpcData().itemTransforms.computeIfAbsent(HumanoidArm.LEFT, (arm) -> NPCData.RenderTransforms.empty()), 0, (transforms) -> {
            NPCScreen.getNpcData().itemTransforms.put(HumanoidArm.LEFT, transforms);
            parent.entity.getNpcData().itemTransforms.put(HumanoidArm.LEFT, transforms);
        });

        createTransformBoxes(() -> NPCScreen.getNpcData().itemTransforms.computeIfAbsent(HumanoidArm.RIGHT, (arm) -> NPCData.RenderTransforms.empty()), 3, (transforms) -> {
            NPCScreen.getNpcData().itemTransforms.put(HumanoidArm.RIGHT, transforms);
            parent.entity.getNpcData().itemTransforms.put(HumanoidArm.RIGHT, transforms);
        });
    }

    private List<EditBox> createTransformBoxes(Supplier<NPCData.RenderTransforms> transforms, int index, Consumer<NPCData.RenderTransforms> setter) {
        List<EditBox> translationBoxes = createVec3Boxes(() -> transforms.get().translation(), index, (value) -> {
            NPCData.RenderTransforms created = new NPCData.RenderTransforms(value, transforms.get().rotation());
            setter.accept(created);
        });

        List<EditBox> rotationBoxes = createVec3Boxes(() -> transforms.get().translation(), index + 1, (value) -> {
            NPCData.RenderTransforms created = new NPCData.RenderTransforms(transforms.get().translation(), value);
            setter.accept(created);
        });

        return List.of(translationBoxes, rotationBoxes).stream().flatMap(List::stream).toList();
    }

    private List<EditBox> createVec3Boxes(Supplier<Vec3> supplier, int index, Consumer<Vec3> setter) {
        return List.of(
                createTransformBox(0, index, (value) -> setter.accept(new Vec3(value, supplier.get().y, supplier.get().z)), (float) supplier.get().x, ChatFormatting.RED),
                createTransformBox(1, index, (value) -> setter.accept(new Vec3(supplier.get().x, value, supplier.get().z)), (float) supplier.get().y, ChatFormatting.GREEN),
                createTransformBox(2, index, (value) -> setter.accept(new Vec3(supplier.get().x, supplier.get().y, value)), (float) supplier.get().z, ChatFormatting.BLUE)
        );
    }

    private EditBox createTransformBox(int xIndex, int yIndex, Consumer<Float> setter, float initial, ChatFormatting... style) {
        EditBox box = new EditBox(Minecraft.getInstance().font, getX() + 2 + 5 + (54 * (xIndex)), getY() + (yIndex * 30) + 5 + 105, 54, 15, Component.literal(NPCScreen.NPC_DATA.getxTrans() + ""));
        box.setResponder((name) -> {
            setter.accept(ModUtils.tryParseFloat(name, 0f));
        });
        box.setValue(initial + "");
        box.setFormatter((value, i)-> Component.literal(value).withStyle(style).getVisualOrderText());

        addRenderableWidget(box);

        return box;
    }

    public void setWidgetFromArrows(FakeSlotWidget widget) {
        setWidget(widget, stack -> stack.getItem() instanceof ArrowItem || stack.getItem() instanceof FireworkRocketItem);
    }

    public void setWidget(FakeSlotWidget widget) {
        setWidget(widget, stack -> !stack.isEmpty());
    }

    public void setWidget(FakeSlotWidget widget, Function<ItemStack, Boolean> filter) {
        if (this.inventorySwitcher.attachedFakeSlot == widget) {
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
        useMainItem.visible = !MHFakeSlotWidget.getStack().isEmpty();
        useOffHandItem.visible = !OHFakeSlotWidget.getStack().isEmpty();
        elytraProgress.visible = chestplateFakeSlotWidget.getStack().is(Items.ELYTRA);
        saddled.visible = (parent.entity.currentEntity instanceof Saddleable);

        Font font = Minecraft.getInstance().font;
        pGuiGraphics.drawString(font, "Left Hand", getX() + 7, getY() + 85, 0xFFFFFF);
        pGuiGraphics.drawString(font, "Translation", getX() + 10, getY() + 100, 0xFFFFFF);
        pGuiGraphics.drawString(font, "Rotation", getX() + 10, getY() + 130, 0xFFFFFF);
        pGuiGraphics.drawString(font, "Right Hand", getX() + 7, getY() + 175, 0xFFFFFF);
        pGuiGraphics.drawString(font, "Translation", getX() + 10, getY() + 190, 0xFFFFFF);
        pGuiGraphics.drawString(font, "Rotation", getX() + 10, getY() + 220, 0xFFFFFF);
    }

    @Override
    protected void renderForeground(GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick) {

    }
}
