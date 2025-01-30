package com.nyfaria.newnpcmod.client.screens;

import com.nyfaria.newnpcmod.Constants;
import com.nyfaria.newnpcmod.client.widgets.AreYouSureWidget;
import com.nyfaria.newnpcmod.client.widgets.ModButton;
import com.nyfaria.newnpcmod.entity.NPCEntity;
import com.nyfaria.newnpcmod.network.packets.c2s.SetSlotOnStackC2S;
import commonnetwork.api.Network;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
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
        this.fileName = new EditBox(this.font, this.width / 2 - 65, this.height / 2 - 10, 100, 18, Component.empty());
        this.addRenderableWidget(this.fileName);
        this.setInitialFocus(this.fileName);
        CycleButton<Integer> cycleButton = CycleButton.<Integer>builder((i)->{return Component.literal(String.valueOf(i));})
                .displayOnlyValue()
                .withInitialValue(1)
                .withValues(1,2,3,4,5,6,7,8,9)
                .create(this.width/2 + 40, this.height / 2 - 11, 25, 20,Component.empty());
        this.addRenderableWidget(cycleButton);
        Button.OnPress onPress1 = (button) -> {
            if(fileName.value.isEmpty()) return;
            try {
                File file = Minecraft.getInstance().gameDirectory.toPath().resolve("new_npc_mod/presets/personal/"+cycleButton.getValue()+"/" + fileName.value + ".nbt").toFile();
                file.getParentFile().mkdirs();
                file.createNewFile();
                NbtIo.writeCompressed(entity.getNpcData().serialize(), file);
                onClose();
            } catch (IOException ignored) {
            }
        };
        Button saveButton = ModButton.modBuilder(Component.literal("Save"),onPress1)
                .pos(this.width / 2 - 65, this.height / 2 + 12)
                .size(130, 20)
                .build();
        this.addRenderableWidget(saveButton);
    }

    protected void renderBg(GuiGraphics pGuiGraphics, float pPartialTick, int pMouseX, int pMouseY) {
        pGuiGraphics.fillGradient(this.width/2 - 70, this.height / 2 - 25, this.width/2+70, this.height/2+37, -1072689136, -804253680);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
        this.renderBg(guiGraphics, partialTicks, mouseX, mouseY);
        guiGraphics.pose().translate(0, 0, 1000);
        float fontScale = 1f;
        guiGraphics.pose().scale(fontScale,fontScale,1);
        guiGraphics.drawString(font, "Name", (int)((this.width / 2 - 65)*(1/fontScale)), (int)((this.height / 2 - 21)*(1/fontScale)), 16777215);
        guiGraphics.drawString(font, "Tab", (int)((this.width / 2 + 40)*(1/fontScale)), (int)((this.height / 2 - 21)*(1/fontScale)), 16777215);
        guiGraphics.pose().scale(1/fontScale,1/fontScale,1);
        super.render(guiGraphics, mouseX, mouseY, partialTicks);
    }
}

