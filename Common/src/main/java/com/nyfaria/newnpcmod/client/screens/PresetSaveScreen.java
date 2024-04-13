package com.nyfaria.newnpcmod.client.screens;

import com.nyfaria.newnpcmod.Constants;
import com.nyfaria.newnpcmod.client.widgets.AreYouSureWidget;
import com.nyfaria.newnpcmod.entity.NPCEntity;
import com.nyfaria.newnpcmod.network.packets.c2s.SetSlotOnStackC2S;
import commonnetwork.api.Network;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.nbt.NbtIo;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.io.File;
import java.io.IOException;

public class PresetSaveScreen extends Screen {

    private EditBox fileName;
    private AreYouSureWidget<PresetSaveScreen> areYouSureWidget;
    private final NPCEntity entity;
    private final ItemStack stack;

    public PresetSaveScreen(NPCEntity entity, ItemStack stack) {
        super(Component.empty());
        this.entity = entity;
        this.stack = stack;
    }

    @Override
    protected void init() {
        int buttonY = 200;
        this.fileName = new EditBox(this.font, this.width / 2 - 107, 179, 214, 20, Component.empty());
        this.addRenderableWidget(this.fileName);
        this.setInitialFocus(this.fileName);
        Component empty = Component.empty();
        Button.OnPress onPress1 = (button) -> {
            if(fileName.value.isEmpty()) return;
            try {
                File file = Minecraft.getInstance().gameDirectory.toPath().resolve("new_npc_mod/presets/personal/" + fileName.value + ".nbt").toFile();
                file.getParentFile().mkdirs();
                file.createNewFile();
                NbtIo.write(entity.getNpcData().serialize(), file);
                Network.getNetworkHandler().sendToServer(new SetSlotOnStackC2S("Slot1", fileName.value));
                onClose();
            } catch (IOException ignored) {
            }
        };
        Button slot1 = Button.builder(Component.translatable(Constants.MODID + ".button.slot1"), (button) -> {
                    if (!this.fileName.getValue().isEmpty()) {
                        if (stack.getOrCreateTag().contains("Slot1")) {
                            areYouSureWidget.setYes(onPress1);
                            areYouSureWidget.setNo((button1) -> areYouSureWidget.visible = false);
                            areYouSureWidget.visible = true;
                        } else {
                            onPress1.onPress(button);
                        }
                    }
                })
                .tooltip(stack.getOrCreateTag().contains("Slot1") ? Tooltip.create(Component.literal(stack.getTag().getString("Slot1"))) : Tooltip.create(empty))
                .pos(this.width / 2 - 108, buttonY)
                .size(24, 20)
                .build();
        this.addRenderableWidget(slot1);
        Button.OnPress onPress2 = (button) -> {
            if(fileName.value.isEmpty()) return;
            try {
                File file = Minecraft.getInstance().gameDirectory.toPath().resolve("new_npc_mod/presets/personal/" + fileName.value + ".nbt").toFile();
                file.getParentFile().mkdirs();
                file.createNewFile();
                NbtIo.write(entity.getNpcData().serialize(), file);
                Network.getNetworkHandler().sendToServer(new SetSlotOnStackC2S("Slot2", fileName.value));
                onClose();
            } catch (IOException ignored) {
            }
        };
        Button slot2 = Button.builder(Component.translatable(Constants.MODID + ".button.slot2"), (button) -> {
                    if (!this.fileName.getValue().isEmpty()) {
                        if (stack.getOrCreateTag().contains("Slot2")) {
                            areYouSureWidget.setYes(onPress2);
                            areYouSureWidget.setNo((button1) -> areYouSureWidget.visible = false);
                            areYouSureWidget.visible = true;
                        } else {
                            onPress2.onPress(button);
                        }
                    }
                })
                .tooltip(stack.getOrCreateTag().contains("Slot2") ? Tooltip.create(Component.literal(stack.getTag().getString("Slot2"))) : Tooltip.create(empty))
                .pos(this.width / 2 - 84, buttonY)
                .size(24, 20)
                .build();
        this.addRenderableWidget(slot2);
        Button.OnPress onPress3 = (button) -> {
            if(fileName.value.isEmpty()) return;
            try {
                File file = Minecraft.getInstance().gameDirectory.toPath().resolve("new_npc_mod/presets/personal/" + fileName.value + ".nbt").toFile();
                file.getParentFile().mkdirs();
                file.createNewFile();
                NbtIo.write(entity.getNpcData().serialize(), file);
                Network.getNetworkHandler().sendToServer(new SetSlotOnStackC2S("Slot3", fileName.value));
                onClose();
            } catch (IOException ignored) {
            }
        };
        Button slot3 = Button.builder(Component.translatable(Constants.MODID + ".button.slot3"), (button) -> {
                    if (!this.fileName.getValue().isEmpty()) {
                        if (stack.getOrCreateTag().contains("Slot3")) {
                            areYouSureWidget.setYes(onPress3);
                            areYouSureWidget.setNo((button1) -> areYouSureWidget.visible = false);
                            areYouSureWidget.visible = true;
                        } else {
                            onPress3.onPress(button);
                        }
                    }
                })
                .tooltip(stack.getOrCreateTag().contains("Slot3") ? Tooltip.create(Component.literal(stack.getTag().getString("Slot3"))) : Tooltip.create(empty))
                .pos(this.width / 2 - 60, buttonY)
                .size(24, 20)
                .build();
        this.addRenderableWidget(slot3);
        Button.OnPress onPress4 = (button) -> {
            if(fileName.value.isEmpty()) return;
            try {
                File file = Minecraft.getInstance().gameDirectory.toPath().resolve("new_npc_mod/presets/personal/" + fileName.value + ".nbt").toFile();
                file.getParentFile().mkdirs();
                file.createNewFile();
                NbtIo.write(entity.getNpcData().serialize(), file);
                Network.getNetworkHandler().sendToServer(new SetSlotOnStackC2S("Slot4", fileName.value));
                onClose();
            } catch (IOException ignored) {
            }
        };
        Button slot4 = Button.builder(Component.translatable(Constants.MODID + ".button.slot4"), (button) -> {
                    if (!this.fileName.getValue().isEmpty()) {
                        if (stack.getOrCreateTag().contains("Slot4")) {
                            areYouSureWidget.setYes(onPress4);
                            areYouSureWidget.setNo((button1) -> areYouSureWidget.visible = false);
                            areYouSureWidget.visible = true;
                        } else {
                            onPress4.onPress(button);
                        }
                    }
                })
                .tooltip(stack.getOrCreateTag().contains("Slot4") ? Tooltip.create(Component.literal(stack.getTag().getString("Slot4"))) : Tooltip.create(empty))
                .pos(this.width / 2 - 36, buttonY)
                .size(24, 20)
                .build();
        this.addRenderableWidget(slot4);
        Button.OnPress onPress5 = (button) -> {
            if(fileName.value.isEmpty()) return;
            try {
                File file = Minecraft.getInstance().gameDirectory.toPath().resolve("new_npc_mod/presets/personal/" + fileName.value + ".nbt").toFile();
                file.getParentFile().mkdirs();
                file.createNewFile();
                NbtIo.write(entity.getNpcData().serialize(), file);
                Network.getNetworkHandler().sendToServer(new SetSlotOnStackC2S("Slot5", fileName.value));
                onClose();
            } catch (IOException ignored) {
            }
        };
        Button slot5 = Button.builder(Component.translatable(Constants.MODID + ".button.slot5"), (button) -> {
                    if (!this.fileName.getValue().isEmpty()) {
                        if (stack.getOrCreateTag().contains("Slot5")) {
                            areYouSureWidget.setYes(onPress5);
                            areYouSureWidget.setNo((button1) -> areYouSureWidget.visible = false);
                            areYouSureWidget.visible = true;
                        } else {
                            onPress5.onPress(button);
                        }
                    }
                })
                .tooltip(stack.getOrCreateTag().contains("Slot5") ? Tooltip.create(Component.literal(stack.getTag().getString("Slot5"))) : Tooltip.create(empty))
                .pos(this.width / 2 - 12, buttonY)
                .size(24, 20)
                .build();
        this.addRenderableWidget(slot5);
        Button.OnPress onPress6 = (button) -> {
            if(fileName.value.isEmpty()) return;
            try {
                File file = Minecraft.getInstance().gameDirectory.toPath().resolve("new_npc_mod/presets/personal/" + fileName.value + ".nbt").toFile();
                file.getParentFile().mkdirs();
                file.createNewFile();
                NbtIo.write(entity.getNpcData().serialize(), file);
                Network.getNetworkHandler().sendToServer(new SetSlotOnStackC2S("Slot6", fileName.value));
                onClose();
            } catch (IOException ignored) {
            }
        };
        Button slot6 = Button.builder(Component.translatable(Constants.MODID + ".button.slot6"), (button) -> {
                    if (!this.fileName.getValue().isEmpty()) {
                        if (stack.getOrCreateTag().contains("Slot6")) {
                            areYouSureWidget.setYes(onPress6);
                            areYouSureWidget.setNo((button1) -> areYouSureWidget.visible = false);
                            areYouSureWidget.visible = true;
                        } else {
                            onPress6.onPress(button);
                        }
                    }
                })
                .tooltip(stack.getOrCreateTag().contains("Slot6") ? Tooltip.create(Component.literal(stack.getTag().getString("Slot6"))) : Tooltip.create(empty))
                .pos(this.width / 2 + 12, buttonY)
                .size(24, 20)
                .build();
        this.addRenderableWidget(slot6);
        Button.OnPress onPress7 = (button) -> {
            if(fileName.value.isEmpty()) return;
            try {
                File file = Minecraft.getInstance().gameDirectory.toPath().resolve("new_npc_mod/presets/personal/" + fileName.value + ".nbt").toFile();
                file.getParentFile().mkdirs();
                file.createNewFile();
                NbtIo.write(entity.getNpcData().serialize(), file);
                Network.getNetworkHandler().sendToServer(new SetSlotOnStackC2S("Slot7", fileName.value));
                onClose();
            } catch (IOException ignored) {
            }
        };
        Button slot7 = Button.builder(Component.translatable(Constants.MODID + ".button.slot7"), (button) -> {
                    if (!this.fileName.getValue().isEmpty()) {
                        if (stack.getOrCreateTag().contains("Slot7")) {
                            areYouSureWidget.setYes(onPress7);
                            areYouSureWidget.setNo((button1) -> areYouSureWidget.visible = false);
                            areYouSureWidget.visible = true;
                        } else {
                            onPress7.onPress(button);
                        }
                    }
                })
                .tooltip(stack.getOrCreateTag().contains("Slot7") ? Tooltip.create(Component.literal(stack.getTag().getString("Slot7"))) : Tooltip.create(empty))
                .pos(this.width / 2 + 36, buttonY)
                .size(24, 20)
                .build();
        this.addRenderableWidget(slot7);
        Button.OnPress onPress8 = (button) -> {
            if(fileName.value.isEmpty()) return;
            try {
                File file = Minecraft.getInstance().gameDirectory.toPath().resolve("new_npc_mod/presets/personal/" + fileName.value + ".nbt").toFile();
                file.getParentFile().mkdirs();
                file.createNewFile();
                NbtIo.write(entity.getNpcData().serialize(), file);
                Network.getNetworkHandler().sendToServer(new SetSlotOnStackC2S("Slot8", fileName.value));
                onClose();
            } catch (IOException ignored) {
            }
        };
        Button slot8 = Button.builder(Component.translatable(Constants.MODID + ".button.slot8"), (button) -> {
                    if (!this.fileName.getValue().isEmpty()) {
                        if (stack.getOrCreateTag().contains("Slot8")) {
                            areYouSureWidget.setYes(onPress8);
                            areYouSureWidget.setNo((button1) -> areYouSureWidget.visible = false);
                            areYouSureWidget.visible = true;
                        } else {
                            onPress8.onPress(button);
                        }
                    }
                })
                .tooltip(stack.getOrCreateTag().contains("Slot8") ? Tooltip.create(Component.literal(stack.getTag().getString("Slot8"))) : Tooltip.create(empty))
                .pos(this.width / 2 + 60, buttonY)
                .size(24, 20)
                .build();
        this.addRenderableWidget(slot8);
        Button.OnPress onPress9 = (button) -> {
            if(fileName.value.isEmpty()) return;
            try {
                File file = Minecraft.getInstance().gameDirectory.toPath().resolve("new_npc_mod/presets/personal/" + fileName.value + ".nbt").toFile();
                file.getParentFile().mkdirs();
                file.createNewFile();
                NbtIo.write(entity.getNpcData().serialize(), file);
                Network.getNetworkHandler().sendToServer(new SetSlotOnStackC2S("Slot9", fileName.value));
                onClose();
            } catch (IOException ignored) {
            }
        };
        Button slot9 = Button.builder(Component.translatable(Constants.MODID + ".button.slot9"), (button) -> {
                    if (!this.fileName.getValue().isEmpty()) {
                        if (stack.getOrCreateTag().contains("Slot9")) {
                            areYouSureWidget.setYes(onPress9);
                            areYouSureWidget.setNo((button1) -> areYouSureWidget.visible = false);
                            areYouSureWidget.visible = true;
                        } else {
                            onPress9.onPress(button);
                        }
                    }
                })
                .tooltip(stack.getOrCreateTag().contains("Slot9") ? Tooltip.create(Component.literal(stack.getTag().getString("Slot9"))) : Tooltip.create(empty))
                .pos(this.width / 2 + 84, buttonY)
                .size(24, 20)
                .build();
        this.addRenderableWidget(slot9);
        this.areYouSureWidget = new AreYouSureWidget<>(this, this.width / 2 - 125, this.height / 2 - 10, 250, 40, Component.literal("Are you sure you want to Overwrite this slot?"));
        areYouSureWidget.visible = false;
        this.addRenderableWidget(this.areYouSureWidget);
    }

    protected void renderBg(GuiGraphics pGuiGraphics, float pPartialTick, int pMouseX, int pMouseY) {
        pGuiGraphics.fillGradient(0, 0, this.width, this.height, -1072689136, -804253680);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
        this.renderBg(guiGraphics, partialTicks, mouseX, mouseY);
        InventoryScreen.renderEntityInInventoryFollowsMouse(guiGraphics, this.width / 2, this.height / 2 + 30, 60, 0, 0, this.entity);
        guiGraphics.pose().translate(0, 0, 1000);
        super.render(guiGraphics, mouseX, mouseY, partialTicks);
        guiGraphics.drawCenteredString(this.font, "Save Preset", this.width / 2, 167, 0xFFFFFF);
    }
}

