package com.nyfaria.newnpcmod.client.screens;

import com.nyfaria.newnpcmod.api.NPCManager;
import com.nyfaria.newnpcmod.client.CommonClientClass;
import com.nyfaria.newnpcmod.client.widgets.ModButton;
import com.nyfaria.newnpcmod.client.widgets.NpcHeadButton;
import com.nyfaria.newnpcmod.client.widgets.ScrollingButtonListWidget;
import com.nyfaria.newnpcmod.client.widgets.TabsWidget;
import com.nyfaria.newnpcmod.entity.NPCEntity;
import com.nyfaria.newnpcmod.init.EntityInit;
import com.nyfaria.newnpcmod.network.packets.c2s.DeleteNPCC2S;
import com.nyfaria.newnpcmod.network.packets.c2s.TPToNPCC2S;
import commonnetwork.api.Network;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;

public class NPCFinderScreen extends Screen {
    private NPCEntity entity;
    private int currentId = 0;
    private ScrollingButtonListWidget<NPCFinderScreen> scrollingButtonListWidget;
    public NPCFinderScreen() {
        super(Component.literal("NPC Finder"));
        this.entity = EntityInit.NPC.get().create(Minecraft.getInstance().level);
        this.entity.setPos(Minecraft.getInstance().player.position().add(Minecraft.getInstance().player.getViewVector(1).multiply(4,4,4)));
    }

    @Override
    protected void init() {
        scrollingButtonListWidget = new ScrollingButtonListWidget<>(this,0,20, 180,this.height-42, Component.literal("NPCs"));
        Button tP = ModButton.modBuilder(Component.literal("TP"),button->{
            Network.getNetworkHandler().sendToServer(new TPToNPCC2S(this.currentId));
        }).size(58,20).pos(2,this.height - 21).build();
        Button delete = ModButton.modBuilder(Component.literal("Edit"),button->{
            NPCScreen.setNpcData(entity.getNpcData().copy());
            this.minecraft.setScreen(new NPCScreen(entity.position(),this.currentId, false));
        }).size(58,20).pos(61,this.height - 21).build();
        Button edit = ModButton.modBuilder(Component.literal("Delete"),button->{
            Network.getNetworkHandler().sendToServer(new DeleteNPCC2S(this.currentId));
            CommonClientClass.EXISTING_NPCS.remove(this.currentId);
            rebuildButtons();
        }).size(58,20).pos(120,this.height - 21).build();
        this.addRenderableWidget(tP);
        this.addRenderableWidget(delete);
        this.addRenderableWidget(edit);
        this.addRenderableWidget(scrollingButtonListWidget);

        this.rebuildButtons();
    }

    public void rebuildButtons(){
        scrollingButtonListWidget.clearButtons();
        scrollingButtonListWidget.scroll = 0;

        System.out.println(CommonClientClass.EXISTING_NPCS);
        System.out.println(NPCManager.EXISTING_NPCS);

        CommonClientClass.EXISTING_NPCS.forEach((s, npcData) -> {
            // ensure theyre in the clients dimension
            if (npcData.entityLevel != null && !(Minecraft.getInstance().level.dimension().equals(npcData.entityLevel))) return;

            scrollingButtonListWidget.addButton(NpcHeadButton.builder(Component.literal(s+": "+npcData.getName()), button->{
                this.entity.getEntityData().set(NPCEntity.NPC_DATA, npcData);
                this.currentId = s;
            }, npcData).build(),true);
        });
    }
    protected void renderBg(GuiGraphics pGuiGraphics, float pPartialTick, int pMouseX, int pMouseY) {
        int i = 180 + (this.width - 180) / 2;
        int j = (this.height) / 2 + 50;
        NPCScreen.drawBorder(pGuiGraphics,0, 0, 180, this.height, 0xFFFFFFFF,1);
        pGuiGraphics.fill(1, 1, 179, this.height - 1, 0x9F000000);
        InventoryScreen.renderEntityInInventoryFollowsMouse(pGuiGraphics, i, j, 60, 0, 0, entity);
        pGuiGraphics.drawCenteredString(this.font, Component.literal("NPC Finder"), 90, 5, 0xFFFFFF);
    }
    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float $$3) {
        this.renderBg(guiGraphics, $$3, mouseX, mouseY);
        super.render(guiGraphics, mouseX, mouseY, $$3);
    }
}
