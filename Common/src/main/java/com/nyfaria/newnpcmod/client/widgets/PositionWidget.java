package com.nyfaria.newnpcmod.client.widgets;

import com.nyfaria.newnpcmod.api.BodyPartTransforms;
import com.nyfaria.newnpcmod.api.EntityData;
import com.nyfaria.newnpcmod.api.ModSlider;
import com.nyfaria.newnpcmod.api.ModUtils;
import com.nyfaria.newnpcmod.client.screens.NPCScreen;
import com.nyfaria.newnpcmod.client.widgets.api.ParentWidget;
import com.nyfaria.newnpcmod.init.EntityDataInit;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

public class PositionWidget extends ParentWidget<NPCScreen> {

    private ModSlider xRotSlider;
    private ModSlider yRotSlider;
    private ModSlider zRotSlider;
    private ModSlider xPosSlider;
    private ModSlider yPosSlider;
    private ModSlider zPosSlider;
    private EditBox xTrans;
    private EditBox yTrans;
    private EditBox zTrans;
    public FilteredSelectionWidget<String, FilteredSelectionWidget.SelectionEntry<String>> bodyPartSelection;
    private String currentPart;

    public PositionWidget(@Nullable NPCScreen parent, int pX, int pY, int pWidth, int pHeight, Component pMessage) {
        super(parent, pX, pY, pWidth, pHeight, pMessage);
    }

    @Override
    public void init(boolean rebuild) {
        bodyPartSelection = new FilteredSelectionWidget<>((getX() + width / 2) - 40, getY() + 1, 80, Component.empty(), selection -> {
            if (selection != null) {
                this.currentPart = selection;
                BodyPartTransforms bpt = parent.entity.getNpcData().getBodyPartTransforms().get(selection);
                if (bpt == null) {
                    bpt = new BodyPartTransforms(selection, 0f, 0f, 0f, 0f, 0f, 0f);
                    parent.entity.getNpcData().getBodyPartTransforms().put(selection, bpt);
                    NPCScreen.getNpcData().getBodyPartTransforms().put(selection, bpt);
                }
                xRotSlider.setValue(bpt.getxRot());
                yRotSlider.setValue(bpt.getyRot());
                zRotSlider.setValue(bpt.getzRot());
                xPosSlider.setValue(bpt.x);
                yPosSlider.setValue(bpt.y);
                zPosSlider.setValue(bpt.z);
            }
        });
        ResourceLocation entityRl = BuiltInRegistries.ENTITY_TYPE.getKey(parent.entity.getNpcData().getEntityType());
        Registry<EntityData> entityDataRegistry = EntityDataInit.getRegistry(Minecraft.getInstance().level.registryAccess());
        EntityData eData = entityDataRegistry.get(entityRl);
        for (String bp : eData.bodyPartNames().keySet()) {
            bodyPartSelection.addEntry(new FilteredSelectionWidget.SelectionEntry<>(bp, Component.literal(bp)));
        }
        addRenderableWidget(bodyPartSelection);
        xRotSlider = new ModSlider(getX() + 5, getY() + 33, 160, 10, Component.empty(), Component.empty(), -180, 180, 0, false, value -> {
            if (parent.entity.getNpcData().getBodyPartTransforms().get(currentPart) != null) {
                parent.entity.getNpcData().getBodyPartTransforms().get(currentPart).setxRot(value);
                NPCScreen.getNpcData().getBodyPartTransforms().get(currentPart).setxRot(value);
            }
        });
        yRotSlider = new ModSlider(getX() + 5, getY() + 53, 160, 10, Component.empty(), Component.empty(), -180, 180, 0, false, value -> {
            if (parent.entity.getNpcData().getBodyPartTransforms().get(currentPart) != null) {
                parent.entity.getNpcData().getBodyPartTransforms().get(currentPart).setyRot(value);
                NPCScreen.getNpcData().getBodyPartTransforms().get(currentPart).setyRot(value);
            }
        });
        zRotSlider = new ModSlider(getX() + 5, getY() + 72, 160, 10, Component.empty(), Component.empty(), -180, 180, 0, false, value -> {
            if (parent.entity.getNpcData().getBodyPartTransforms().get(currentPart) != null) {
                parent.entity.getNpcData().getBodyPartTransforms().get(currentPart).setzRot(value);
                NPCScreen.getNpcData().getBodyPartTransforms().get(currentPart).setzRot(value);
            }
        });
        xPosSlider = new ModSlider(getX() + 5, getY() + 92, 160, 10, Component.empty(), Component.empty(), -180, 180, 0, false, value -> {
            if (parent.entity.getNpcData().getBodyPartTransforms().get(currentPart) != null) {
                parent.entity.getNpcData().getBodyPartTransforms().get(currentPart).setX(value);
                NPCScreen.getNpcData().getBodyPartTransforms().get(currentPart).setX(value);
            }
        });
        yPosSlider = new ModSlider(getX() + 5, getY() + 112, 160, 10, Component.empty(), Component.empty(), -180, 180, 0, false, value -> {
            if (parent.entity.getNpcData().getBodyPartTransforms().get(currentPart) != null) {
                parent.entity.getNpcData().getBodyPartTransforms().get(currentPart).setY(value);
                NPCScreen.getNpcData().getBodyPartTransforms().get(currentPart).setY(value);
            }
        });
        zPosSlider = new ModSlider(getX() + 5, getY() + 132, 160, 10, Component.empty(), Component.empty(), -180, 180, 0, false, value -> {
            if (parent.entity.getNpcData().getBodyPartTransforms().get(currentPart) != null) {
                parent.entity.getNpcData().getBodyPartTransforms().get(currentPart).setZ(value);
                NPCScreen.getNpcData().getBodyPartTransforms().get(currentPart).setZ(value);
            }
        });


        xTrans = new EditBox(getFont(), getX() + 5, getY() + 153, 160, 10, Component.literal(NPCScreen.NPC_DATA.getxTrans()+""));
        xTrans.setResponder((name) -> {
            parent.entity.getNpcData().setxTrans(ModUtils.tryParseDouble(name, 0));
            NPCScreen.getNpcData().setxTrans(ModUtils.tryParseDouble(name, 0));
        });
        xTrans.setValue(NPCScreen.NPC_DATA.getxTrans()+"");
        yTrans = new EditBox(getFont(), getX() + 5, getY() + 175, 160, 10, Component.literal(NPCScreen.NPC_DATA.getyTrans()+""));
        yTrans.setResponder((name) -> {
            parent.entity.getNpcData().setyTrans(ModUtils.tryParseDouble(name, 0));
            NPCScreen.getNpcData().setyTrans(ModUtils.tryParseDouble(name, 0));
        });
        yTrans.setValue(NPCScreen.NPC_DATA.getyTrans()+"");
        zTrans = new EditBox(getFont(), getX() + 5, getY() + 197, 160, 10, Component.literal(NPCScreen.NPC_DATA.getzTrans()+""));
        zTrans.setResponder((name) -> {
            parent.entity.getNpcData().setzTrans(ModUtils.tryParseDouble(name, 0));
            NPCScreen.getNpcData().setzTrans(ModUtils.tryParseDouble(name, 0));
        });
        zTrans.setValue(NPCScreen.NPC_DATA.getzTrans()+"");
        addRenderableWidget(yRotSlider);
        addRenderableWidget(zRotSlider);
        addRenderableWidget(xRotSlider);
        addRenderableWidget(xPosSlider);
        addRenderableWidget(yPosSlider);
        addRenderableWidget(zPosSlider);
        addRenderableWidget(xTrans);
        addRenderableWidget(yTrans);
        addRenderableWidget(zTrans);
        bodyPartSelection.setFilter((filter,selection)->selection.object().contains(filter) || Objects.equals(bodyPartSelection.getSelected().object(), filter));
        bodyPartSelection.setSelected(bodyPartSelection.stream().findFirst().get(), true);
        this.currentPart = bodyPartSelection.stream().findFirst().get().object();
    }


    @Override
    protected void renderBackground(GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick) {
        pGuiGraphics.drawCenteredString(getFont(), Component.literal("X Rotation"), getX() + width / 2, getY() + 25, 0xFFFFFF);
        pGuiGraphics.drawCenteredString(getFont(), Component.literal("Y Rotation"), getX() + width / 2, getY() + 45, 0xFFFFFF);
        pGuiGraphics.drawCenteredString(getFont(), Component.literal("Z Rotation"), getX() + width / 2, getY() + 65, 0xFFFFFF);
        pGuiGraphics.drawCenteredString(getFont(), Component.literal("X Position"), getX() + width / 2, getY() + 85, 0xFFFFFF);
        pGuiGraphics.drawCenteredString(getFont(), Component.literal("Y Position"), getX() + width / 2, getY() + 105, 0xFFFFFF);
        pGuiGraphics.drawCenteredString(getFont(), Component.literal("Z Position"), getX() + width / 2, getY() + 125, 0xFFFFFF);
        pGuiGraphics.drawCenteredString(getFont(), Component.literal("X Translation"), getX() + width / 2, getY() + 144, 0xFFFFFF);
        pGuiGraphics.drawCenteredString(getFont(), Component.literal("Y Translation"), getX() + width / 2, getY() + 166, 0xFFFFFF);
        pGuiGraphics.drawCenteredString(getFont(), Component.literal("Z Translation"), getX() + width / 2, getY() + 188, 0xFFFFFF);
    }

    public Font getFont() {
        return Minecraft.getInstance().font;
    }

    @Override
    protected void renderForeground(GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick) {

    }
}
