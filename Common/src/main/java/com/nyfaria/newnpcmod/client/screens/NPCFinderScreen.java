package com.nyfaria.newnpcmod.client.screens;

import com.nyfaria.newnpcmod.client.CommonClientClass;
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
        TabsWidget tabsWidget = new TabsWidget(0,0,12,180,Component.literal("NPC Finder"),b->{},"NPC Finder");
        scrollingButtonListWidget = new ScrollingButtonListWidget<>(this,0,20,180,this.height-42, Component.literal("NPCs"));
        CommonClientClass.EXISTING_NPCS.forEach((s, npcData) -> {
            scrollingButtonListWidget.addButton(Button.builder(Component.literal(s+": "+npcData.getName()),button->{
                this.entity.getEntityData().set(NPCEntity.NPC_DATA, npcData);
                this.currentId = s;
            }).build());
        });
        Button tP = Button.builder(Component.literal("TP"),button->{
            Network.getNetworkHandler().sendToServer(new TPToNPCC2S(this.currentId));
        }).size(58,20).pos(2,this.height - 21).build();
        Button delete = Button.builder(Component.literal("Edit"),button->{
            NPCScreen.setNpcData(entity.getNpcData());
            this.minecraft.setScreen(new NPCScreen(entity.position(),this.currentId, false));
        }).size(58,20).pos(61,this.height - 21).build();
        Button edit = Button.builder(Component.literal("Delete"),button->{
            Network.getNetworkHandler().sendToServer(new DeleteNPCC2S(this.currentId));
            CommonClientClass.EXISTING_NPCS.remove(this.currentId);
            rebuildButtons();
        }).size(58,20).pos(120,this.height - 21).build();
        this.addRenderableWidget(tP);
        this.addRenderableWidget(delete);
        this.addRenderableWidget(edit);
        this.addRenderableWidget(tabsWidget);
        this.addRenderableWidget(scrollingButtonListWidget);

    }

    public void rebuildButtons(){
        scrollingButtonListWidget.clearButtons();
        scrollingButtonListWidget.scroll += 20;
        CommonClientClass.EXISTING_NPCS.forEach((s, npcData) -> {
            scrollingButtonListWidget.addButton(Button.builder(Component.literal(s+": "+npcData.getName()),button->{
                this.entity.getEntityData().set(NPCEntity.NPC_DATA, npcData);
                this.currentId = s;
            }).build());
        });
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
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float $$3) {
        this.renderBg(guiGraphics, $$3, mouseX, mouseY);
        super.render(guiGraphics, mouseX, mouseY, $$3);
    }
}
