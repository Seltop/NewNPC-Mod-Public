package com.nyfaria.newnpcmod.client.screens;

import com.nyfaria.newnpcmod.Constants;
import com.nyfaria.newnpcmod.api.NPCData;
import com.nyfaria.newnpcmod.client.CommonClientClass;
import com.nyfaria.newnpcmod.client.widgets.ScrollingButtonListWidget;
import com.nyfaria.newnpcmod.client.widgets.TabsWidget;
import com.nyfaria.newnpcmod.entity.NPCEntity;
import com.nyfaria.newnpcmod.init.EntityInit;
import com.nyfaria.newnpcmod.network.packets.c2s.SpawnNPCC2S;
import commonnetwork.api.Network;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.nbt.NbtIo;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import java.io.File;

public class PresetScreen extends Screen {
    private final NPCEntity entity;
    private final Vec3 pos;
    private ScrollingButtonListWidget<PresetScreen> personal;
    private ScrollingButtonListWidget<PresetScreen> premade;
    private final ItemStack stack;

    public PresetScreen(Vec3 pos, ItemStack stack) {
        super(Component.empty());
        this.entity = EntityInit.NPC.get().create(Minecraft.getInstance().level);
        this.entity.setPos(pos);
        this.pos = pos;
        this.stack = stack;
    }

    @Override
    protected void init() {
        super.init();
        int x = 1;
        int y = 1;
        TabsWidget tabsWidget = new TabsWidget(x, y, 90, 12, Component.nullToEmpty("Tabs"), (tab) -> {
            if (tab == 0) {
                personal.visible = true;
                premade.visible = false;
            } else if (tab == 1) {
                personal.visible = false;
                premade.visible = true;
            }
        }, "Personal", "Premade");
        personal = new ScrollingButtonListWidget<>(this, 0, 15, 180, height - 4 - 22, Component.nullToEmpty("Personal"));
        premade = new ScrollingButtonListWidget<>(this, 0, 15, 180, height - 4 - 22, Component.nullToEmpty("Premade"));
        personal.addButton(Button.builder(Component.translatable("slot."+ Constants.MODID + ".1", Component.literal(stack.getOrCreateTag().getString("Slot1"))), button->{
            File file = Minecraft.getInstance().gameDirectory.toPath().resolve("new_npc_mod/presets/personal/" + stack.getOrCreateTag().getString("Slot1") + ".nbt").toFile();
            if (file.exists()) {
                try {
                    NPCData data = new NPCData();
                    data.deserialize(NbtIo.read(file));
                    entity.getEntityData().set(NPCEntity.NPC_DATA, data);
                } catch (Exception ignored) {
                }
            }
        }).build());
        personal.addButton(Button.builder(Component.translatable("slot."+ Constants.MODID + ".2", Component.literal(stack.getOrCreateTag().getString("Slot2"))), button->{
            File file = Minecraft.getInstance().gameDirectory.toPath().resolve("new_npc_mod/presets/personal/" + stack.getOrCreateTag().getString("Slot2") + ".nbt").toFile();
            if (file.exists()) {
                try {
                    NPCData data = new NPCData();
                    data.deserialize(NbtIo.read(file));
                    entity.getEntityData().set(NPCEntity.NPC_DATA, data);
                } catch (Exception ignored) {
                }
            }
        }).build());
        personal.addButton(Button.builder(Component.translatable("slot."+ Constants.MODID + ".3", Component.literal(stack.getOrCreateTag().getString("Slot3"))), button->{
            File file = Minecraft.getInstance().gameDirectory.toPath().resolve("new_npc_mod/presets/personal/" + stack.getOrCreateTag().getString("Slot3") + ".nbt").toFile();
            if (file.exists()) {
                try {
                    NPCData data = new NPCData();
                    data.deserialize(NbtIo.read(file));
                    entity.getEntityData().set(NPCEntity.NPC_DATA, data);
                } catch (Exception ignored) {
                }
            }
        }).build());
        personal.addButton(Button.builder(Component.translatable("slot."+ Constants.MODID + ".4", Component.literal(stack.getOrCreateTag().getString("Slot4"))), button->{
            File file = Minecraft.getInstance().gameDirectory.toPath().resolve("new_npc_mod/presets/personal/" + stack.getOrCreateTag().getString("Slot4") + ".nbt").toFile();
            if (file.exists()) {
                try {
                    NPCData data = new NPCData();
                    data.deserialize(NbtIo.read(file));
                    entity.getEntityData().set(NPCEntity.NPC_DATA, data);
                } catch (Exception ignored) {
                }
            }
        }).build());
        personal.addButton(Button.builder(Component.translatable("slot."+ Constants.MODID + ".5", Component.literal(stack.getOrCreateTag().getString("Slot5"))), button->{
            File file = Minecraft.getInstance().gameDirectory.toPath().resolve("new_npc_mod/presets/personal/" + stack.getOrCreateTag().getString("Slot5") + ".nbt").toFile();
            if (file.exists()) {
                try {
                    NPCData data = new NPCData();
                    data.deserialize(NbtIo.read(file));
                    entity.getEntityData().set(NPCEntity.NPC_DATA, data);
                } catch (Exception ignored) {
                }
            }
        }).build());
        personal.addButton(Button.builder(Component.translatable("slot."+ Constants.MODID + ".6", Component.literal(stack.getOrCreateTag().getString("Slot6"))), button->{
            File file = Minecraft.getInstance().gameDirectory.toPath().resolve("new_npc_mod/presets/personal/" + stack.getOrCreateTag().getString("Slot6") + ".nbt").toFile();
            if (file.exists()) {
                try {
                    NPCData data = new NPCData();
                    data.deserialize(NbtIo.read(file));
                    entity.getEntityData().set(NPCEntity.NPC_DATA, data);
                } catch (Exception ignored) {
                }
            }
        }).build());
        personal.addButton(Button.builder(Component.translatable("slot."+ Constants.MODID + ".7", Component.literal(stack.getOrCreateTag().getString("Slot7"))), button->{
            File file = Minecraft.getInstance().gameDirectory.toPath().resolve("new_npc_mod/presets/personal/" + stack.getOrCreateTag().getString("Slot7") + ".nbt").toFile();
            if (file.exists()) {
                try {
                    NPCData data = new NPCData();
                    data.deserialize(NbtIo.read(file));
                    entity.getEntityData().set(NPCEntity.NPC_DATA, data);
                } catch (Exception ignored) {
                }
            }
        }).build());
        personal.addButton(Button.builder(Component.translatable("slot."+ Constants.MODID + ".8", Component.literal(stack.getOrCreateTag().getString("Slot8"))), button->{
            File file = Minecraft.getInstance().gameDirectory.toPath().resolve("new_npc_mod/presets/personal/" + stack.getOrCreateTag().getString("Slot8") + ".nbt").toFile();
            if (file.exists()) {
                try {
                    NPCData data = new NPCData();
                    data.deserialize(NbtIo.read(file));
                    entity.getEntityData().set(NPCEntity.NPC_DATA, data);
                } catch (Exception ignored) {
                }
            }
        }).build());
        personal.addButton(Button.builder(Component.translatable("slot."+ Constants.MODID + ".9", Component.literal(stack.getOrCreateTag().getString("Slot9"))), button->{
            File file = Minecraft.getInstance().gameDirectory.toPath().resolve("new_npc_mod/presets/personal/" + stack.getOrCreateTag().getString("Slot9") + ".nbt").toFile();
            if (file.exists()) {
                try {
                    NPCData data = new NPCData();
                    data.deserialize(NbtIo.read(file));
                    entity.getEntityData().set(NPCEntity.NPC_DATA, data);
                } catch (Exception ignored) {
                }
            }
        }).build());
        CommonClientClass.DATA_STORE.forEach((fileName, data) -> {
            premade.addButton(Button.builder(Component.literal(fileName), button -> {
                entity.getEntityData().set(NPCEntity.NPC_DATA,data);
            }).build());
        });
        premade.visible = false;
        this.addRenderableWidget(tabsWidget);
        this.addRenderableWidget(personal);
        this.addRenderableWidget(premade);
        this.addRenderableWidget(Button.builder(Component.literal("Finalize"), (p_214318_1_) -> {
            Network.getNetworkHandler().sendToServer(new SpawnNPCC2S(pos, entity.getNpcData()));
        }).pos(x, this.height - 22).width(178).build());
    }

    protected void renderBg(GuiGraphics pGuiGraphics, float pPartialTick, int pMouseX, int pMouseY) {
        pGuiGraphics.fillGradient(0, 0, this.width, this.height, -1072689136, -804253680);
        int i = 180 + (this.width - 180) / 2;
        int j = (this.height) / 2 + 50;
        pGuiGraphics.fill(0, 12, 180, this.height, 0xFFFFFFFF);
        pGuiGraphics.fill(1, 13, 179, this.height - 1, 0xFF000000);
        InventoryScreen.renderEntityInInventoryFollowsMouse(pGuiGraphics, i, j, 60, 0, 0, entity);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
        this.renderBg(guiGraphics, partialTicks, mouseX, mouseY);
        super.render(guiGraphics, mouseX, mouseY, partialTicks);
    }
}
