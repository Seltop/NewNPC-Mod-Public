package com.nyfaria.newnpcmod.client.widgets;

import com.nyfaria.newnpcmod.api.BodyPartTransforms;
import com.nyfaria.newnpcmod.api.EntityData;
import com.nyfaria.newnpcmod.api.ModSlider;
import com.nyfaria.newnpcmod.client.screens.NPCScreen;
import com.nyfaria.newnpcmod.client.widgets.api.ParentWidget;
import com.nyfaria.newnpcmod.init.EntityDataInit;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

public class PositionWidget extends ParentWidget<NPCScreen> {

    public static final ResourceLocation POSITION = new ResourceLocation("newnpcmod", "textures/gui/position.png");

    private ModSlider xRotSlider;
    private ModSlider yRotSlider;
    private ModSlider zRotSlider;
    private ModSlider xPosSlider;
    private ModSlider yPosSlider;
    private ModSlider zPosSlider;
    private EditBox xRotBox;
    private EditBox yRotBox;
    private EditBox zRotBox;
    private EditBox xPosBox;
    private EditBox yPosBox;
    private EditBox zPosBox;
    //    public FilteredSelectionWidget<String, FilteredSelectionWidget.SelectionEntry<String>> bodyPartSelection;
    public FlexButtonLayout<?> bodyPartSelection;
    private String currentPart;
    private boolean showLabels = false;
    public PositionWidget(@Nullable NPCScreen parent, int pX, int pY, int pWidth, int pHeight, Component pMessage) {
        super(parent, pX, pY, pWidth, pHeight, pMessage);
    }

    @Override
    public void init(boolean rebuild) {
        bodyPartSelection = new FlexButtonLayout<>(this, getX() + 2 + 5, getY() + 5 + 1, width - 10, 20, Component.empty());
        updateButtons();

//        bodyPartSelection = new FilteredSelectionWidget<>((getX() + 2 + width / 2) - 40, getY() + 5 + 1, 80, Component.empty(), selection -> {
//            if (selection != null) {
//                this.currentPart = selection;
//                BodyPartTransforms bpt = parent.entity.getNpcData().getBodyPartTransforms().get(selection);
//                if (bpt == null) {
//                    bpt = new BodyPartTransforms(selection, 0f, 0f, 0f, 0f, 0f, 0f);
//                    parent.entity.getNpcData().getBodyPartTransforms().put(selection, bpt);
//                    NPCScreen.getNpcData().getBodyPartTransforms().put(selection, bpt);
//                }
//                xRotSlider.setValue(bpt.getxRot());
//                yRotSlider.setValue(bpt.getyRot());
//                zRotSlider.setValue(bpt.getzRot());
//                xPosSlider.setValue(bpt.x);
//                yPosSlider.setValue(bpt.y);
//                zPosSlider.setValue(bpt.z);
//            }
//        });
//        ResourceLocation entityRl = BuiltInRegistries.ENTITY_TYPE.getKey(parent.entity.getNpcData().getEntityType());
//        Registry<EntityData> entityDataRegistry = EntityDataInit.getRegistry(Minecraft.getInstance().level.registryAccess());
//        EntityData eData = entityDataRegistry.get(entityRl);
//        for (String bp : eData.bodyPartNames().keySet()) {
//            bodyPartSelection.addEntry(new FilteredSelectionWidget.SelectionEntry<>(bp, Component.literal(bp)));
//        }
        addRenderableWidget(bodyPartSelection);
        xRotSlider = new ModSlider(getX() + 2 + 5 + 30, getY() +  178, width - 10 - 30, 12, Component.empty(), Component.empty(), -180, 180, 0, false, value -> {
            if (parent.entity.getNpcData().getBodyPartTransforms().get(currentPart) != null) {
                parent.entity.getNpcData().getBodyPartTransforms().get(currentPart).setxRot(value);
                NPCScreen.getNpcData().getBodyPartTransforms().get(currentPart).setxRot(value);
            }
            xRotBox.setValue(String.valueOf(Mth.floor(value)));
        });
        xRotBox = new EditBox(getFont(), getX() + 2 + 5, getY() + 179, 30, 10, Component.empty());
        xRotBox.setResponder(s -> {
            if (s.isEmpty())
                return;
            try {
                double value = Double.parseDouble(s);
                xRotSlider.setValue(Integer.parseInt(s));
                if (parent.entity.getNpcData().getBodyPartTransforms().get(currentPart) != null) {
                    parent.entity.getNpcData().getBodyPartTransforms().get(currentPart).setxRot(value);
                    NPCScreen.getNpcData().getBodyPartTransforms().get(currentPart).setxRot(value);
                }
            } catch (Exception ignored) {
            }
        });
        yRotSlider = new ModSlider(getX() + 2 + 5 + 30, getY() + 195, width - 10 - 30, 12, Component.empty(), Component.empty(), -180, 180, 0, false, value -> {
            if (parent.entity.getNpcData().getBodyPartTransforms().get(currentPart) != null) {
                parent.entity.getNpcData().getBodyPartTransforms().get(currentPart).setyRot(value);
                NPCScreen.getNpcData().getBodyPartTransforms().get(currentPart).setyRot(value);
            }
            yRotBox.setValue(String.valueOf(Mth.floor(value)));
        });
        yRotBox = new EditBox(getFont(), getX() + 2 + 5, getY() + 196, 30, 10, Component.empty());
        yRotBox.setResponder(s -> {
            if (s.isEmpty())
                return;
            try {
                Double value = Double.parseDouble(s);
                yRotSlider.setValue(Integer.parseInt(s));
                if (parent.entity.getNpcData().getBodyPartTransforms().get(currentPart) != null) {
                    parent.entity.getNpcData().getBodyPartTransforms().get(currentPart).setyRot(value);
                    NPCScreen.getNpcData().getBodyPartTransforms().get(currentPart).setyRot(value);
                }
            } catch (Exception ignored) {
            }
        });
        zRotSlider = new ModSlider(getX() + 2 + 5 + 30, getY() + 212, width - 10 - 30, 12, Component.empty(), Component.empty(), -180, 180, 0, false, value -> {
            if (parent.entity.getNpcData().getBodyPartTransforms().get(currentPart) != null) {
                parent.entity.getNpcData().getBodyPartTransforms().get(currentPart).setzRot(value);
                NPCScreen.getNpcData().getBodyPartTransforms().get(currentPart).setzRot(value);
            }
            zRotBox.setValue(String.valueOf(Mth.floor(value)));
        });
        zRotBox = new EditBox(getFont(), getX() + 2 + 5, getY() + 213, 30, 10, Component.empty());
        zRotBox.setResponder(s -> {
            if (s.isEmpty())
                return;
            try {
                Double value = Double.parseDouble(s);
                zRotSlider.setValue(Integer.parseInt(s));
                if (parent.entity.getNpcData().getBodyPartTransforms().get(currentPart) != null) {
                    parent.entity.getNpcData().getBodyPartTransforms().get(currentPart).setzRot(value);
                    NPCScreen.getNpcData().getBodyPartTransforms().get(currentPart).setzRot(value);
                }
            } catch (Exception ignored) {
            }
        });
        xPosSlider = new ModSlider(getX() + 2 + 5 + 30, getY() + 262 - 17, width - 10 - 30, 12, Component.empty(), Component.empty(), -180, 180, 0, false, value -> {
            if (parent.entity.getNpcData().getBodyPartTransforms().get(currentPart) != null) {
                parent.entity.getNpcData().getBodyPartTransforms().get(currentPart).setX(value);
                NPCScreen.getNpcData().getBodyPartTransforms().get(currentPart).setX(value);
            }
            xPosBox.setValue(String.valueOf(Mth.floor(value)));
        });
        xPosBox = new EditBox(getFont(), getX() + 2 + 5, getY() + 263 - 17, 30, 10, Component.empty());
        xPosBox.setResponder(s -> {
            if (s.isEmpty())
                return;
            try {
                Double value = Double.parseDouble(s);
                xPosSlider.setValue(Integer.parseInt(s));
                if (parent.entity.getNpcData().getBodyPartTransforms().get(currentPart) != null) {
                    parent.entity.getNpcData().getBodyPartTransforms().get(currentPart).setX(value);
                    NPCScreen.getNpcData().getBodyPartTransforms().get(currentPart).setX(value);
                }
            } catch (Exception ignored) {
            }
        });
        yPosSlider = new ModSlider(getX() + 2 + 5 + 30, getY() + 262, width - 10 - 30, 12, Component.empty(), Component.empty(), -180, 180, 0, false, value -> {
            if (parent.entity.getNpcData().getBodyPartTransforms().get(currentPart) != null) {
                parent.entity.getNpcData().getBodyPartTransforms().get(currentPart).setY(value);
                NPCScreen.getNpcData().getBodyPartTransforms().get(currentPart).setY(value);
            }
            yPosBox.setValue(String.valueOf(Mth.floor(value)));
        });
        yPosBox = new EditBox(getFont(), getX() + 2 + 5, getY() + 263, 30, 10, Component.empty());
        yPosBox.setResponder(s -> {
            if (s.isEmpty())
                return;
            try {
                Double value = Double.parseDouble(s);
                yPosSlider.setValue(Integer.parseInt(s));
                if (parent.entity.getNpcData().getBodyPartTransforms().get(currentPart) != null) {
                    parent.entity.getNpcData().getBodyPartTransforms().get(currentPart).setY(value);
                    NPCScreen.getNpcData().getBodyPartTransforms().get(currentPart).setY(value);
                }
            } catch (Exception ignored) {
            }
        });
        zPosSlider = new ModSlider(getX() + 2 + 5 + 30, getY() + 262 + 17, width - 10 - 30, 12, Component.empty(), Component.empty(), -180, 180, 0, false, value -> {
            if (parent.entity.getNpcData().getBodyPartTransforms().get(currentPart) != null) {
                parent.entity.getNpcData().getBodyPartTransforms().get(currentPart).setZ(value);
                NPCScreen.getNpcData().getBodyPartTransforms().get(currentPart).setZ(value);
            }
            zPosBox.setValue(String.valueOf(Mth.floor(value)));
        });
        zPosBox = new EditBox(getFont(), getX() + 2 + 5, getY() + 263 + 17, 30, 10, Component.empty());
        zPosBox.setResponder(s -> {
            if (s.isEmpty())
                return;
            try {
                Double value = Double.parseDouble(s);
                zPosSlider.setValue(Integer.parseInt(s));
                if (parent.entity.getNpcData().getBodyPartTransforms().get(currentPart) != null) {
                    parent.entity.getNpcData().getBodyPartTransforms().get(currentPart).setZ(value);
                    NPCScreen.getNpcData().getBodyPartTransforms().get(currentPart).setZ(value);
                }
            } catch (Exception ignored) {
            }
        });
        xRotBox.setFormatter((value, i)->{
            return Component.literal(value).withStyle(ChatFormatting.RED).getVisualOrderText();
        });
        yRotBox.setFormatter((value, i)->{
            return Component.literal(value).withStyle(ChatFormatting.GREEN).getVisualOrderText();
        });
        zRotBox.setFormatter((value, i)->{
            return Component.literal(value).withStyle(ChatFormatting.BLUE).getVisualOrderText();
        });
        xPosBox.setFormatter((value, i)->{
            return Component.literal(value).withStyle(ChatFormatting.RED).getVisualOrderText();
        });
        yPosBox.setFormatter((value, i)->{
            return Component.literal(value).withStyle(ChatFormatting.GREEN).getVisualOrderText();
        });
        zPosBox.setFormatter((value, i)->{
            return Component.literal(value).withStyle(ChatFormatting.BLUE).getVisualOrderText();
        });
        xPosSlider.visible = false;
        xPosSlider.setTooltip(Tooltip.create(Component.literal("X Position")));
        yPosSlider.visible = false;
        yPosSlider.setTooltip(Tooltip.create(Component.literal("Y Position")));
        zPosSlider.visible = false;
        zPosSlider.setTooltip(Tooltip.create(Component.literal("Z Position")));
        xPosBox.visible = false;
        yPosBox.visible = false;
        zPosBox.visible = false;
        xRotSlider.visible = false;
        xRotSlider.setTooltip(Tooltip.create(Component.literal("X Rotation")));
        yRotSlider.visible = false;
        yRotSlider.setTooltip(Tooltip.create(Component.literal("Y Rotation")));
        zRotSlider.visible = false;
        zRotSlider.setTooltip(Tooltip.create(Component.literal("Z Rotation")));
        xRotBox.visible = false;
        yRotBox.visible = false;
        zRotBox.visible = false;
        addRenderableWidget(yRotSlider);
        addRenderableWidget(zRotSlider);
        addRenderableWidget(xRotSlider);
        addRenderableWidget(xPosSlider);
        addRenderableWidget(yPosSlider);
        addRenderableWidget(zPosSlider);
        addRenderableWidget(xRotBox);
        addRenderableWidget(yRotBox);
        addRenderableWidget(zRotBox);
        addRenderableWidget(xPosBox);
        addRenderableWidget(yPosBox);
        addRenderableWidget(zPosBox);
//        bodyPartSelection.setFilter((filter,selection)->selection.object().contains(filter) || Objects.equals(bodyPartSelection.getSelected().object(), filter));
//        bodyPartSelection.setSelected(bodyPartSelection.stream().findFirst().get(), true);
        this.currentPart = bodyPartSelection.getButtons().stream().findFirst().get().buttons().stream().findFirst().get().getMessage().getString();
    }


    public void updateButtons() {
        bodyPartSelection.clearButtons();
        ResourceLocation entityRl = BuiltInRegistries.ENTITY_TYPE.getKey(parent.entity.getNpcData().getEntityType());
        Registry<EntityData> entityDataRegistry = EntityDataInit.getRegistry(Minecraft.getInstance().level.registryAccess());
        EntityData eData = entityDataRegistry.get(entityRl);
        for (String bp : eData.bodyPartNames().keySet()) {
            bodyPartSelection.addButton(ModButton.modBuilder(Component.literal(bp), button -> {
                this.currentPart = bp;
                BodyPartTransforms bpt = parent.entity.getNpcData().getBodyPartTransforms().get(bp);
                if (bpt == null) {
                    bpt = new BodyPartTransforms(bp, 0f, 0f, 0f, 0f, 0f, 0f);
                    parent.entity.getNpcData().getBodyPartTransforms().put(bp, bpt);
                    NPCScreen.getNpcData().getBodyPartTransforms().put(bp, bpt);
                }
                xRotSlider.setValue(bpt.getxRot());
                xRotBox.setValue(String.valueOf(bpt.getxRot()));
                yRotSlider.setValue(bpt.getyRot());
                yRotBox.setValue(String.valueOf(bpt.getyRot()));
                zRotSlider.setValue(bpt.getzRot());
                zRotBox.setValue(String.valueOf(bpt.getzRot()));
                xPosSlider.setValue(bpt.x);
                xPosBox.setValue(String.valueOf(bpt.x));
                yPosSlider.setValue(bpt.y);
                yPosBox.setValue(String.valueOf(bpt.y));
                zPosSlider.setValue(bpt.z);
                zPosBox.setValue(String.valueOf(bpt.z));
                xPosSlider.visible = true;
                yPosSlider.visible = true;
                zPosSlider.visible = true;
                xPosBox.visible = true;
                yPosBox.visible = true;
                zPosBox.visible = true;
                xRotSlider.visible = true;
                yRotSlider.visible = true;
                zRotSlider.visible = true;
                xRotBox.visible = true;
                yRotBox.visible = true;
                zRotBox.visible = true;
                showLabels = true;
            }).size(getFont().width(bp + 8), 18).build());
        }
        bodyPartSelection.init(true);
        this.currentPart = bodyPartSelection.getButtons().stream().findFirst().get().buttons().stream().findFirst().get().getMessage().getString();
    }

    @Override
    protected void renderBackground(GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick) {
        if(showLabels) {
            pGuiGraphics.blit(DisplayWidget.ROTATE, getX() - 12 + width / 2, getY() + 10 + 146 + 14, 0, 0, 8, 8, 8, 8);
            pGuiGraphics.drawCenteredString(getFont(), Component.literal("Rotation"), getX() + 2 + 15 + width / 2, getY() + 10 + 146 + 14, 0xFFFFFF);
            pGuiGraphics.blit(POSITION, getX() - 12 + width / 2, getY() + 5 + 146 + 84, 0, 0, 8, 8, 8, 8);
            pGuiGraphics.drawCenteredString(getFont(), Component.literal("Position"), getX() + 2 + 15 + width / 2, getY() + 5 + 146 + 84, 0xFFFFFF);
        }
    }

    public Font getFont() {
        return Minecraft.getInstance().font;
    }

    @Override
    protected void renderForeground(GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick) {

    }
}
