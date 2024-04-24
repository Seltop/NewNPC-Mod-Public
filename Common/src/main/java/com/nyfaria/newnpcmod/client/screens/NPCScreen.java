package com.nyfaria.newnpcmod.client.screens;

import com.mojang.math.Axis;
import com.nyfaria.newnpcmod.api.NPCData;
import com.nyfaria.newnpcmod.client.widgets.CapeWidget;
import com.nyfaria.newnpcmod.client.widgets.DisplayWidget;
import com.nyfaria.newnpcmod.client.widgets.InventoryWidget;
import com.nyfaria.newnpcmod.client.widgets.SkinWidget;
import com.nyfaria.newnpcmod.client.widgets.PositionWidget;
import com.nyfaria.newnpcmod.client.widgets.TabsWidget;
import com.nyfaria.newnpcmod.entity.NPCEntity;
import com.nyfaria.newnpcmod.init.EntityInit;
import com.nyfaria.newnpcmod.network.packets.c2s.SpawnNPCC2S;
import com.nyfaria.newnpcmod.network.packets.c2s.UpdateNPCC2S;
import commonnetwork.api.Network;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;

public class NPCScreen extends Screen {
    public static NPCData NPC_DATA = new NPCData();

    public NPCEntity entity;
    public EditBox textures;
    public Vec3 pos;
    public DisplayWidget displayWidget;
    public PositionWidget positionWidget;
    public InventoryWidget inventoryWidget;
    public SkinWidget skinSelectionWidget;
    public CapeWidget capeSelectionWidget;
//    public ScrollingGridPanel<Screen> capeSelectionWidget;
    private boolean isNew;
    private final int id;

    public NPCScreen(Vec3 pos) {
        this(pos,0, true);
    }
    public NPCScreen(Vec3 pos,int id, boolean isNew) {
        super(Component.translatable("screen.newnpcmod.npc"));
        entity = EntityInit.NPC.get().create(Minecraft.getInstance().level);
        entity.getEntityData().set(NPCEntity.NPC_DATA, NPC_DATA);
        entity.setPos(pos);
        this.pos = pos;
        this.isNew = isNew;
        this.id = id;
        NPCScreen.NPC_DATA.setxTrans(pos.x);
        NPCScreen.NPC_DATA.setyTrans(pos.y);
        NPCScreen.NPC_DATA.setzTrans(pos.z);
        entity.getNpcData().setxTrans(pos.x);
        entity.getNpcData().setyTrans(pos.y);
        entity.getNpcData().setzTrans(pos.z);
    }

    public static NPCData getNpcData() {
        return NPC_DATA;
    }

    @Override
    public void onClose() {
        NPCScreen.setNpcData(new NPCData());
        super.onClose();
    }

    public static void setNpcData(NPCData npcData) {
        NPCScreen.NPC_DATA = npcData;
    }

    @Override
    protected void init() {
        super.init();
        int x = 0;
        int y = 0;
        TabsWidget tabsWidget = new TabsWidget(x, y, 12,  Component.nullToEmpty("Tabs"), (tab) -> {
            if (tab == 0) {
                displayWidget.visible = true;
                displayWidget.active = true;
                positionWidget.active = false;
                positionWidget.visible = false;
                inventoryWidget.active = false;
                inventoryWidget.visible = false;
                skinSelectionWidget.visible = false;
                capeSelectionWidget.visible = false;
            } else if (tab == 1) {
                displayWidget.visible = false;
                displayWidget.active = false;
                positionWidget.active = true;
                positionWidget.visible = true;
                inventoryWidget.active = false;
                inventoryWidget.visible = false;
                skinSelectionWidget.visible = false;
                capeSelectionWidget.visible = false;
            } else if (tab == 2) {
                displayWidget.visible = false;
                displayWidget.active = false;
                positionWidget.active = false;
                positionWidget.visible = false;
                inventoryWidget.active = true;
                inventoryWidget.visible = true;
                skinSelectionWidget.visible = false;
                capeSelectionWidget.visible = false;
            }
        }, 60,"Display", "Position", "Inventory");
        displayWidget = new DisplayWidget(this, x, y + 14, 360, height - 22 - 14, Component.nullToEmpty("Main Display"));
        positionWidget = new PositionWidget(this, x, y + 14, 180, height - 22 - 14, Component.nullToEmpty("Position"));
        inventoryWidget = new InventoryWidget(this, x, y + 14, 180, height - 22 - 14, Component.nullToEmpty("Inventory"));
        skinSelectionWidget = new SkinWidget(this, x, y + 14, 180, height - 22 - 14, 3);
        capeSelectionWidget = new CapeWidget(this, x, y + 14, 180, height - 22 - 14, 3);
        inventoryWidget.active = false;
        inventoryWidget.visible = false;
        positionWidget.active = false;
        positionWidget.visible = false;
        skinSelectionWidget.visible = false;
        capeSelectionWidget.visible = false;
        this.addRenderableWidget(tabsWidget);
        this.addRenderableWidget(displayWidget);
        this.addRenderableWidget(positionWidget);
        this.addRenderableWidget(inventoryWidget);
        this.addRenderableWidget(skinSelectionWidget);
        this.addRenderableWidget(capeSelectionWidget);
        this.addRenderableWidget(Button.builder(Component.literal("Finalize"), (p_214318_1_) -> {
            if(isNew) {
                Network.getNetworkHandler().sendToServer(new SpawnNPCC2S(pos, entity.getNpcData()));
                onClose();
            } else {
                Network.getNetworkHandler().sendToServer(new UpdateNPCC2S(id, entity.getNpcData()));
                onClose();
            }
        }).pos(x, this.height - 22).width(178).build());
    }

    protected void renderBg(GuiGraphics pGuiGraphics, float pPartialTick, int pMouseX, int pMouseY) {
        int i = 180 + (this.width - 180) / 2;
        int j = (this.height) / 2 + 50;
        pGuiGraphics.fill(0, 12, 180, this.height, 0xFFFFFFFF);
        pGuiGraphics.fill(1, 13, 179, this.height - 1, 0xFF000000);
        entity.getEntityData().set(NPCEntity.NPC_DATA, NPC_DATA);
        pGuiGraphics.pose().pushPose();
        InventoryScreen.renderEntityInInventoryFollowsMouse(pGuiGraphics, i, j, 60, 0, 0, entity);
        pGuiGraphics.pose().popPose();
    }


    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float $$3) {
        this.renderBg(guiGraphics, $$3, mouseX, mouseY);
        super.render(guiGraphics, mouseX, mouseY, $$3);
    }
}
