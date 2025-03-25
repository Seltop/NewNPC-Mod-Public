package com.nyfaria.newnpcmod.client.screens;

import com.nyfaria.newnpcmod.Constants;
import com.nyfaria.newnpcmod.api.NPCData;
import com.nyfaria.newnpcmod.client.CommonClientClass;
import com.nyfaria.newnpcmod.client.widgets.ModButton;
import com.nyfaria.newnpcmod.client.widgets.PresetButtonWidget;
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
    private File selectedFile = null;
    private ModButton deleteButton;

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
        int x = (this.width - 180) / 2;
        int y = (this.height - 166) / 2;
        TabsWidget tabsWidget = new TabsWidget(x, y, 12,188 , Component.nullToEmpty("Tabs"), (tab) -> {
            if (tab == 0) {
                premade.visible = true;
                personal.visible = false;
            } else {
                personal.clearButtons();
                File file = Minecraft.getInstance().gameDirectory.toPath().resolve("new_npc_mod/presets/personal/"+tab).toFile();
                if (file.exists()) {
                    for (File f : file.listFiles()) {
                        try {
                            NPCData data = new NPCData();
                            data.deserialize(NbtIo.readCompressed(f));
                            personal.addButton(new PresetButtonWidget<>(Component.literal(f.getName().replace(".nbt","")), 0, 0, 110, 11, entity, (widget) -> {
                                entity.setNpcData(data.copy());
                                selectedFile = f;
                            }, data.copy()));
                        } catch (Exception ignored) {

                        }
                    }
                }
                premade.visible = false;
                personal.visible = true;

            }
        }, false,"Presets", "1", "2", "3", "4", "5", "6", "7", "8", "9");
        personal = new ScrollingButtonListWidget<>(this, x+0, y+15, 180, 180 - 22 - 15, Component.nullToEmpty("Personal"));
        premade = new ScrollingButtonListWidget<>(this, x+0, y+15, 180, 180 - 22 - 15, Component.nullToEmpty("Premade"));

        CommonClientClass.PREMADE_DATA_STORE.forEach((fileName, data) -> {
                    premade.addButton(new PresetButtonWidget<>(Component.literal(fileName),0, 0, 110, 11, entity, (widget) -> {
                        entity.setNpcData(data.copy());
                        selectedFile = Minecraft.getInstance().gameDirectory; // an invalid representation of the file, but its purely so the finalize functionality works
                    }, data));
                });
        personal.visible = false;
        this.addRenderableWidget(tabsWidget);
        this.addRenderableWidget(personal);
        this.addRenderableWidget(premade);
        this.addRenderableWidget(ModButton.modBuilder(Component.literal("Finalize"), (p_214318_1_) -> {
            if (selectedFile == null) {
                this.onClose();
                return;
            };

            entity.getNpcData().setxTrans(pos.x);
            entity.getNpcData().setyTrans(pos.y);
            entity.getNpcData().setzTrans(pos.z);
            Network.getNetworkHandler().sendToServer(new SpawnNPCC2S(pos, entity.getNpcData().copy()));
            this.onClose();
        }).pos(x+2, y+180 - 22).width(176).build());

        // bin button
        deleteButton = ModButton.modBuilder(Component.literal("DEL"), (button) -> {
            if (selectedFile == null) return;

            // attempt to move file into "/deleted" subfolder
            try {
                File deletedFolder = new File(selectedFile.getParentFile().getParentFile(), "deleted");
                if (!deletedFolder.exists()) {
                    deletedFolder.mkdirs();
                }
                File newFile = new File(deletedFolder, selectedFile.getName());
                if (selectedFile.renameTo(newFile)) {
                    Constants.LOG.info("Moved preset to deleted folder: {}", selectedFile.getName());
                    selectedFile = null;
                    tabsWidget.refresh();
                    entity.setNpcData(new NPCData());
                }
            } catch (Exception e) {
	            Constants.LOG.error("Failed to delete preset: {}", selectedFile.getName(), e);
            }
        }).pos(x+153, y+180 - 44).width(25).build();

        this.addRenderableWidget(deleteButton);
    }

    protected void renderBg(GuiGraphics pGuiGraphics, float pPartialTick, int pMouseX, int pMouseY) {
        int i = 180 + (this.width - 180) / 2;
        int j = (this.height) / 2 + 50;
        int x = (this.width - 180) / 2;
        int y = (this.height - 166) / 2;
        pGuiGraphics.fill(x, y+12, x+180, y+180, 0xFFFFFFFF);
        pGuiGraphics.fill(x+1, y+13, x+179, y+180 - 1, 0xFF000000);
        InventoryScreen.renderEntityInInventoryFollowsMouse(pGuiGraphics, i-40, j, 50, 0, 0, entity);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
        deleteButton.visible = personal.visible && selectedFile != null;

        this.renderBg(guiGraphics, partialTicks, mouseX, mouseY);
        super.render(guiGraphics, mouseX, mouseY, partialTicks);
    }
}
