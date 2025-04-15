package com.nyfaria.newnpcmod.client.screens;

import com.nyfaria.newnpcmod.CommonClass;
import com.nyfaria.newnpcmod.Constants;
import com.nyfaria.newnpcmod.api.ModSlider;
import com.nyfaria.newnpcmod.api.NPCData;
import com.nyfaria.newnpcmod.client.CommonClientClass;
import com.nyfaria.newnpcmod.client.widgets.AreYouSureWidget;
import com.nyfaria.newnpcmod.client.widgets.CapeWidget;
import com.nyfaria.newnpcmod.client.widgets.DisplayWidget;
import com.nyfaria.newnpcmod.client.widgets.InventoryWidget;
import com.nyfaria.newnpcmod.client.widgets.ModButton;
import com.nyfaria.newnpcmod.client.widgets.PositionWidget;
import com.nyfaria.newnpcmod.client.widgets.SkinWidget;
import com.nyfaria.newnpcmod.client.widgets.TabsWidget;
import com.nyfaria.newnpcmod.entity.NPCEntity;
import com.nyfaria.newnpcmod.init.EntityInit;
import com.nyfaria.newnpcmod.network.packets.c2s.DeleteNPCC2S;
import com.nyfaria.newnpcmod.network.packets.c2s.SpawnNPCC2S;
import com.nyfaria.newnpcmod.network.packets.c2s.UpdateNPCC2S;
import commonnetwork.api.Network;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.TextAndImageButton;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

public class NPCScreen extends Screen {
    public static NPCData NPC_DATA = new NPCData();
    private static NPCData STALE_DATA = new NPCData();

    public NPCEntity entity;
    public EditBox textures;
    public Vec3 pos;
    public DisplayWidget displayWidget;
    public PositionWidget positionWidget;
    public InventoryWidget inventoryWidget;
    public SkinWidget skinSelectionWidget;
    public CapeWidget capeSelectionWidget;
    public AreYouSureWidget<NPCScreen> areYouSureWidget;
    public AreYouSureWidget<NPCScreen> areYouSureWidgetDelete;
    //    public ScrollingGridPanel<Screen> capeSelectionWidget;
    private boolean isNew;
    private final int id;
    private float entityRotation = 0;

    public NPCScreen(Vec3 pos) {
        this(pos, 0, true);
    }

    public NPCScreen(Vec3 pos, int id, boolean isNew) {
        super(Component.translatable("screen.newnpcmod.npc"));

        STALE_DATA = CommonClientClass.EXISTING_NPCS.getOrDefault(id, NPC_DATA.copy());

        entity = EntityInit.NPC.get().create(Minecraft.getInstance().level);
        entity.getEntityData().set(NPCEntity.NPC_DATA, NPC_DATA);
        entity.setYRot(Minecraft.getInstance().player.getYRot());
        Vec3 visualPos = Minecraft.getInstance().player.position().add(Minecraft.getInstance().player.getLookAngle());
        entity.setPos(visualPos);
        this.pos = pos;
        this.isNew = isNew;
        this.id = id;
        if (isNew) {
            NPCScreen.NPC_DATA.setxTrans(pos.x);
            NPCScreen.NPC_DATA.setyTrans(pos.y);
            NPCScreen.NPC_DATA.setzTrans(pos.z);
            entity.getNpcData().setxTrans(pos.x);
            entity.getNpcData().setyTrans(pos.y);
            entity.getNpcData().setzTrans(pos.z);
        }
    }

    public static NPCData getNpcData() {
        return NPC_DATA;
    }

    @Override
    public void onClose() {
        NPCScreen.setNpcData(new NPCData());
        STALE_DATA = NPC_DATA;
        super.onClose();
    }

    public static void setNpcData(NPCData npcData) {
        NPCScreen.NPC_DATA = npcData;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    protected void init() {
        super.init();
        int x = 0;
        int y = 0;
        TabsWidget tabsWidget = new TabsWidget(x, y, 12, 184, Component.nullToEmpty("Tabs"), (tab) -> {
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
        }, "Display", "Pose", "Inventory");
        displayWidget = new DisplayWidget(this, x, y + 14, 360, height - 22 - 14, Component.nullToEmpty("Main Display"));
        positionWidget = new PositionWidget(this, x, y + 14, 180, height - 22 - 14, Component.nullToEmpty("Position"));
        inventoryWidget = new InventoryWidget(this, x, y + 14, 360, height - 22 - 14, Component.nullToEmpty("Inventory"));
        skinSelectionWidget = new SkinWidget(this, x, y + 14, width, height - 22 - 14, 3);
        capeSelectionWidget = new CapeWidget(this, x, y + 14, width, height - 22 - 14, 3);
        inventoryWidget.active = false;
        inventoryWidget.visible = false;
        positionWidget.active = false;
        positionWidget.visible = false;
        skinSelectionWidget.visible = false;
        capeSelectionWidget.visible = false;
        areYouSureWidget = new AreYouSureWidget<>(this, width / 2 - 100, height / 2 - 25, 200, 50, Component.translatable("gui." + Constants.MODID + ".wish_to_save"));
        areYouSureWidget.setYes((button) -> {
            if (isNew) {
                Network.getNetworkHandler().sendToServer(new SpawnNPCC2S(pos, entity.getNpcData()));
                onClose();
            } else {
                Network.getNetworkHandler().sendToServer(new UpdateNPCC2S(id, entity.getNpcData()));
                onClose();
            }
        });
        areYouSureWidget.setNo((button) -> {
            onClose();
        });
        areYouSureWidget.visible = false;
        areYouSureWidgetDelete = new AreYouSureWidget<>(this, width / 2 - 100, height / 2 - 25, 230, 50, Component.literal("Are you sure you want to Delete this NPC?"));
        areYouSureWidgetDelete.setYes((button) -> {
            if(!isNew) {
                Network.getNetworkHandler().sendToServer(new DeleteNPCC2S(this.id));
                CommonClientClass.EXISTING_NPCS.remove(this.id);
            }
            this.onClose();
        });
        areYouSureWidgetDelete.setNo((button) -> {
            areYouSureWidgetDelete.visible = false;
        });
        areYouSureWidgetDelete.visible = false;

        this.addRenderableWidget(tabsWidget);
        this.addRenderableWidget(displayWidget);
        this.addRenderableWidget(positionWidget);
        this.addRenderableWidget(inventoryWidget);
        this.addRenderableWidget(skinSelectionWidget);
        this.addRenderableWidget(capeSelectionWidget);
        this.addRenderableWidget(new ImageButton(x + 3, this.height - 22, 20, 20, 0, 0, 20, new ResourceLocation(Constants.MODID, "textures/gui/button/trash.png"),20,40, (b) -> {
            areYouSureWidgetDelete.visible = true;
        }));
        this.addRenderableWidget(ModButton.modBuilder(Component.literal("Finalize"), (p_214318_1_) -> {
            if (isNew) {
                Network.getNetworkHandler().sendToServer(new SpawnNPCC2S(pos, entity.getNpcData()));
                onClose();
            } else {
                Network.getNetworkHandler().sendToServer(new UpdateNPCC2S(id, entity.getNpcData()));
                onClose();
            }
        }).pos(x + 24, this.height - 22).width(157).build());
        this.addRenderableWidget(areYouSureWidget);
        int i = 180 + (this.width - 180) / 2;
        int j = (this.height) / 2 + 50;
        ModSlider slider = new ModSlider(i - 88, j + 5, 178, 10, Component.literal("Rotate Me"), Component.empty(), -180, 180, entityRotation, false, (slider1) -> {
            entityRotation = (float) slider1.floatValue();
        });
        this.addRenderableWidget(slider);
        this.addRenderableWidget(areYouSureWidgetDelete);
    }

    protected void renderBg(GuiGraphics pGuiGraphics, float pPartialTick, int pMouseX, int pMouseY) {
        int i = 180 + (this.width - 180) / 2;
        int j = (this.height) / 2 + 50;
        drawBorder(pGuiGraphics, 0, 12, 184, this.height, 0xFFFFFFFF, 1);
        pGuiGraphics.fill(1, 13, 183, this.height - 1, 0x9F000000);
        entity.getEntityData().set(NPCEntity.NPC_DATA, NPC_DATA);
        pGuiGraphics.pose().pushPose();
        pGuiGraphics.pose().translate(0, 0, -100);
        InventoryScreen.renderEntityInInventory(pGuiGraphics, i, j, 60, new Quaternionf().rotateZ(3.1415927F).rotateY((float) Math.toRadians(entityRotation)), null, entity);
        pGuiGraphics.pose().popPose();
    }

    public static void drawBorder(GuiGraphics guiGraphics, int x, int y, int width, int height, int color, int thickness) {
        guiGraphics.fill(x, y, x + width, y + thickness, color);
        guiGraphics.fill(x, y, x + thickness, y + height, color);
        guiGraphics.fill(x + width - thickness, y, x + width, y + height, color);
        guiGraphics.fill(x, y + height - thickness, x + width, y + height, color);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float $$3) {
        guiGraphics.pose().translate(0,0,100);
        if (!areYouSureWidget.visible)
            this.renderBg(guiGraphics, $$3, mouseX, mouseY);
        super.render(guiGraphics, mouseX, mouseY, $$3);
        guiGraphics.pose().translate(0,0,-100);
    }

    @Override
    public boolean keyPressed(int $$0, int $$1, int $$2) {
        if ($$0 == 256) {
            for (GuiEventListener child : this.children()) {
                if (child instanceof AbstractWidget w)
                    w.visible = false;
            }
            areYouSureWidget.visible = true;
            return super.keyPressed($$0, $$1, $$2);
        }
        return super.keyPressed($$0, $$1, $$2);
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }
}
