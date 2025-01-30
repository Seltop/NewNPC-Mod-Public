package com.nyfaria.newnpcmod.client.widgets;

import com.nyfaria.newnpcmod.Constants;
import com.nyfaria.newnpcmod.api.CustomSkinManager;
import com.nyfaria.newnpcmod.api.ModSlider;
import com.nyfaria.newnpcmod.api.ModUtils;
import com.nyfaria.newnpcmod.api.SkinType;
import com.nyfaria.newnpcmod.client.screens.NPCScreen;
import com.nyfaria.newnpcmod.client.widgets.api.ModCheckBox;
import com.nyfaria.newnpcmod.client.widgets.api.ParentWidget;
import com.nyfaria.newnpcmod.entity.NPCEntity;
import com.nyfaria.newnpcmod.init.EntityDataInit;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public class DisplayWidget extends ParentWidget<NPCScreen> {
    private Font font;
    public EditBox name;
    public FilteredSelectionWidget<SkinType, FilteredSelectionWidget.SelectionEntry<SkinType>> skinType;
    public Vec3 pos;
    public ColorPickerWidget colorPicker;
    private ModSlider yBodyRotSlider;
    private ModSlider xBodyRotSlider;
    private ModSlider zBodyRotSlider;
    private EditBox xBodyRot;
    private EditBox yBodyRot;
    private EditBox zBodyRot;
    private EditBox xTrans;
    private EditBox yTrans;
    private EditBox zTrans;
    private EditBox scale;
    private FilteredSelectionWidget<EntityType<?>, FilteredSelectionWidget.SelectionEntry<EntityType<?>>> entityType;
    public static final ResourceLocation COLOR_WHEEL = new ResourceLocation(Constants.MODID, "textures/gui/button/color_wheel.png");
    public static final ResourceLocation ROTATE = new ResourceLocation(Constants.MODID, "textures/gui/rotate.png");
    private Button skinChange;
    private Button skinRemove;
    private Button capeChange;
    private Button capeRemove;


    public DisplayWidget(NPCScreen parent, int pX, int pY, int pWidth, int pHeight, Component pMessage) {
        super(parent, pX, pY, pWidth, pHeight, pMessage);

    }

    @Override
    public void init(boolean rebuild) {
        this.font = this.getMinecraft().font;
        name = new EditBox(this.font, getX() + 35, getY() + 5 + 2, 80, 18, Component.nullToEmpty("Name"));
        name.setResponder((name) -> {
            parent.entity.getEntityData().get(NPCEntity.NPC_DATA).setName(name);
            NPCScreen.NPC_DATA.setName(name);
        });
        name.setValue(NPCScreen.NPC_DATA.getName());
        skinType = new FilteredSelectionWidget<>(getX() + 35, getY() + 5 + 44, 142, Component.nullToEmpty("Skin Type"), (skinType) -> {
            parent.entity.getNpcData().setUrlSkinType(skinType);
            NPCScreen.NPC_DATA.setUrlSkinType(skinType);
        });
        FilteredSelectionWidget.SelectionEntry<SkinType> entry = new FilteredSelectionWidget.SelectionEntry<>(SkinType.DEFAULT, Component.nullToEmpty("Player"));
        FilteredSelectionWidget.SelectionEntry<SkinType> entry1 = new FilteredSelectionWidget.SelectionEntry<>(SkinType.SLIM, Component.nullToEmpty("Slim Player"));
        skinType.addEntry(entry);
        skinType.addEntry(entry1);
        skinType.setSelected(parent.entity.getNpcData().getUrlSkinType() == SkinType.DEFAULT ? entry : entry1, false);

        colorPicker = new ColorPickerWidget<>(this, getX() + 180, getY() + 5 + 2, 130, 120, Component.nullToEmpty("Color Picker"), (color) -> {
            parent.entity.getEntityData().get(NPCEntity.NPC_DATA).setNameColor(color);
            NPCScreen.NPC_DATA.setNameColor(color);
        });
        colorPicker.visible = false;
        colorPicker.active = false;
        colorPicker.setFromRBG(NPCScreen.NPC_DATA.getNameColor());
        ModCheckBox checkbox = new ModCheckBox(getX() + 2 + 35 + 82 + 21, getY() + 5 + 2 + 5, 10, 10, Component.nullToEmpty("Show"), NPCScreen.NPC_DATA.isShowName(), true) {
            @Override
            public void onPress() {
                super.onPress();
                parent.entity.getEntityData().get(NPCEntity.NPC_DATA).setShowName(this.selected());
                NPCScreen.NPC_DATA.setShowName(this.selected());
            }
        };
        ModCheckBox crouchCheckbox = new ModCheckBox(getX() + 2 + 2, getY() + 5 + 114, 10, 10, Component.nullToEmpty("Sneak"), NPCScreen.NPC_DATA.isSneaking(), true) {
            @Override
            public void onPress() {
                super.onPress();
                parent.entity.getEntityData().get(NPCEntity.NPC_DATA).setSneaking(this.selected());
                NPCScreen.NPC_DATA.setSneaking(this.selected());
                parent.entity.refreshDimensions();
            }
        };
        ModCheckBox hurtTime = new ModCheckBox(getX() + 2 + 2 + 44 + 21, getY() + 5 + 114, 10, 10, Component.nullToEmpty("Hurt"), NPCScreen.NPC_DATA.getHurtTime(), true) {
            @Override
            public void onPress() {
                super.onPress();
                parent.entity.getEntityData().get(NPCEntity.NPC_DATA).setHurtTime(this.selected());
                NPCScreen.NPC_DATA.setHurtTime(this.selected());
                parent.entity.hurtTime = this.selected() ? 10 : 0;
            }
        };
        ModCheckBox livingAnimations = new ModCheckBox(getX() + width / 2 - 47, getY() + 5 + 114    , 10, 10, Component.nullToEmpty("Breath"), NPCScreen.NPC_DATA.isHasLivingAnimations(), true) {
            @Override
            public void onPress() {
                super.onPress();
                parent.entity.getEntityData().get(NPCEntity.NPC_DATA).setHasLivingAnimations(this.selected());
                NPCScreen.NPC_DATA.setHasLivingAnimations(this.selected());
            }
        };
        xBodyRotSlider = new ModSlider(getX() + 2 + 5 + 30, getY() + 5 + 142, width / 2 - 10 - 30, 12, Component.empty(), Component.empty(), -180, 180, 0, false, value -> {
            parent.entity.getNpcData().setxRot(value);
            NPCScreen.getNpcData().setxRot(value);
            xBodyRot.setValue(String.valueOf(Mth.floor(value)));
        });
        xBodyRot = new EditBox(font, getX() + 2 + 5, getY() + 5 + 143, 30, 10, Component.empty());
        xBodyRot.setResponder(s -> {
            if (s.isEmpty())
                return;
            try {
                double value = Double.parseDouble(s);
                xBodyRotSlider.setValue(Integer.parseInt(s));
                parent.entity.getNpcData().setxRot(value);
                NPCScreen.getNpcData().setxRot(value);
            } catch (Exception ignored) {
            }
        });
        yBodyRotSlider = new ModSlider(getX() + 2 + 5 + 30, getY() + 5 + 159, width / 2 - 10 - 30, 12, Component.empty(), Component.empty(), -180, 180, 0, false, value -> {
            parent.entity.getNpcData().setyRot(value);
            NPCScreen.getNpcData().setyRot(value);
            yBodyRot.setValue(String.valueOf(Mth.floor(value)));

        });
        yBodyRot = new EditBox(font, getX() + 2 + 5, getY() + 5 + 160, 30, 10, Component.empty());
        yBodyRot.setResponder(s -> {
            if (s.isEmpty())
                return;
            try {
                double value = Double.parseDouble(s);
                yBodyRotSlider.setValue(Integer.parseInt(s));
                parent.entity.getNpcData().setyRot(value);
                NPCScreen.getNpcData().setyRot(value);
            } catch (Exception ignored) {
            }
        });
        zBodyRotSlider = new ModSlider(getX() + 2 + 5 + 30, getY() + 5 + 176, width / 2 - 10 - 30, 12, Component.empty(), Component.empty(), -180, 180, 0, false, value -> {
            parent.entity.getNpcData().setzRot(value);
            NPCScreen.getNpcData().setzRot(value);
            zBodyRot.setValue(String.valueOf(Mth.floor(value)));
        });
        zBodyRot = new EditBox(font, getX() + 2 + 5, getY() + 5 + 177, 30, 10, Component.empty());
        zBodyRot.setResponder(s -> {
            if (s.isEmpty())
                return;
            try {
                double value = Double.parseDouble(s);
                zBodyRotSlider.setValue(Integer.parseInt(s));
                parent.entity.getNpcData().setzRot(value);
                NPCScreen.getNpcData().setzRot(value);
            } catch (Exception ignored) {
            }
        });
        entityType = new FilteredSelectionWidget<>(getX() + 2 + 35, getY() + 5 + 86, 121, Component.nullToEmpty("Entity Type"), (type) -> {
            parent.entity.getNpcData().setEntityType((EntityType<? extends LivingEntity>) type);
            NPCScreen.getNpcData().setEntityType((EntityType<? extends LivingEntity>) type);
            parent.entity.getNpcData().setCachedSkinData(null);
            NPCScreen.getNpcData().setCachedSkinData(null);
            parent.positionWidget.updateButtons();
            if(type == EntityType.PLAYER){
                skinType.active = true;
                capeChange.active = true;
                capeRemove.active = true;
            } else {
                skinType.active = false;
                capeChange.active = false;
                capeRemove.active = false;
            }
            parent.skinSelectionWidget.rebuild();
        });
        EntityDataInit.getRegistry(Minecraft.getInstance().level.registryAccess()).forEach((entityData) -> {
            ResourceLocation entityRl = BuiltInRegistries.ENTITY_TYPE.getKey(entityData.type());
            entityType.addEntry(new FilteredSelectionWidget.SelectionEntry<>(entityData.type(), Component.translatableWithFallback(entityData.type().getDescriptionId(), "error"), new ResourceLocation(Constants.MODID, "textures/gui/entityicon/" + entityRl.getNamespace() + "/" + entityRl.getPath() + ".png")));
        });
        if (NPCScreen.NPC_DATA.getEntityType() != null) {
            entityType.setSelected(entityType.stream().filter(e -> e.object().equals(NPCScreen.NPC_DATA.getEntityType())).findFirst().orElse(null), false);
        }
        entityType.setFilter((text, selection) -> {
            if (entityType.getSelected().object().getDescription().getString().equalsIgnoreCase(text))
                return true;
            return selection.object().getDescription().getString().toLowerCase().contains(text.toLowerCase());
        });


        xTrans = new EditBox(font, getX() + 2 + 5, getY() + 5 + 210, 54, 15, Component.literal(NPCScreen.NPC_DATA.getxTrans() + ""));
        xTrans.setResponder((name) -> {
            parent.entity.getNpcData().setxTrans(ModUtils.tryParseDouble(name, 0));
            NPCScreen.getNpcData().setxTrans(ModUtils.tryParseDouble(name, 0));
        });
        xTrans.setValue(NPCScreen.NPC_DATA.getxTrans() + "");
        yTrans = new EditBox(font, getX() + 2 + 5 + 58, getY() + 5 + 210, 54, 15, Component.literal(NPCScreen.NPC_DATA.getyTrans() + ""));
        yTrans.setResponder((name) -> {
            parent.entity.getNpcData().setyTrans(ModUtils.tryParseDouble(name, 0));
            NPCScreen.getNpcData().setyTrans(ModUtils.tryParseDouble(name, 0));
        });
        yTrans.setValue(NPCScreen.NPC_DATA.getyTrans() + "");
        zTrans = new EditBox(font, getX() + 2 + 5 + 58 + 58, getY() + 5 + 210, 54, 15, Component.literal(NPCScreen.NPC_DATA.getzTrans() + ""));
        zTrans.setResponder((name) -> {
            parent.entity.getNpcData().setzTrans(ModUtils.tryParseDouble(name, 0));
            NPCScreen.getNpcData().setzTrans(ModUtils.tryParseDouble(name, 0));
        });
        zTrans.setValue(NPCScreen.NPC_DATA.getzTrans() + "");
        xTrans.setHint(Component.literal("X").withStyle(ChatFormatting.RED));
        yTrans.setHint(Component.literal("Y"));
        zTrans.setHint(Component.literal("Z"));

        xTrans.setFormatter((value, i)-> {
            return Component.literal(value).withStyle(ChatFormatting.RED).getVisualOrderText();
        });
        yTrans.setFormatter((value, i)-> {
            return Component.literal(value).withStyle(ChatFormatting.GREEN).getVisualOrderText();
        });
        zTrans.setFormatter((value, i)-> {
            return Component.literal(value).withStyle(ChatFormatting.BLUE).getVisualOrderText();
        });
        xBodyRot.setFormatter((value, i)-> {
            return Component.literal(value).withStyle(ChatFormatting.RED).getVisualOrderText();
        });
        yBodyRot.setFormatter((value, i)-> {
            return Component.literal(value).withStyle(ChatFormatting.GREEN).getVisualOrderText();
        });
        zBodyRot.setFormatter((value, i)-> {
            return Component.literal(value).withStyle(ChatFormatting.BLUE).getVisualOrderText();
        });
        yBodyRotSlider.setValue(NPCScreen.getNpcData().getyRot());
        xBodyRotSlider.setValue(NPCScreen.getNpcData().getxRot());
        zBodyRotSlider.setValue(NPCScreen.getNpcData().getzRot());
        xBodyRot.setValue((int) NPCScreen.getNpcData().getxRot() + "");
        yBodyRot.setValue((int) NPCScreen.getNpcData().getyRot() + "");
        zBodyRot.setValue((int) NPCScreen.getNpcData().getzRot() + "");

        scale = new EditBox(font, getX() + 2 + 35, getY() + 5 + 240, 142, 15, Component.literal(NPCScreen.NPC_DATA.getScale() + ""));
        scale.setResponder((name) -> {
            parent.entity.getNpcData().setScale(ModUtils.tryParseInt(name, 5));
            NPCScreen.getNpcData().setScale(ModUtils.tryParseInt(name, 5));
            parent.entity.refreshDimensions();
        });
        scale.setValue(NPCScreen.NPC_DATA.getScale() + "");
        this.addRenderableWidget(scale);
        this.addWidget(skinType);
        this.addWidget(entityType);
        this.addRenderableWidget(skinChange = ModButton.modBuilder(Component.literal("Change"), button -> {
                    this.visible = false;
                    parent.skinSelectionWidget.rebuildSkins();
                    parent.skinSelectionWidget.visible = true;
                })
                .pos(getX() + 34, getY() + 5 + 23)
                .size(70, 18)
                .build());
        this.addRenderableWidget(skinRemove = ModButton.modBuilder(Component.literal("Remove"), button -> {
                    NPCScreen.getNpcData().setCachedSkinData(null);
                    parent.entity.getNpcData().setCachedSkinData(null);
                })
                .pos(getX() + 35 + 73, getY() + 5 + 23)
                .size(70, 18)
                .build());
        this.addRenderableWidget(capeChange = ModButton.modBuilder(Component.literal("Change"), button -> {
                    this.visible = false;
                    parent.capeSelectionWidget.visible = true;
                })
                .pos(getX() + 34, getY() + 5 + 65)
                .size(70, 18)
                .build());
        this.addRenderableWidget(capeRemove = ModButton.modBuilder(Component.literal("Remove"), button -> {
                    NPCScreen.getNpcData().setCachedCapeData(null);
                    parent.entity.getNpcData().setCachedCapeData(null);
                    parent.entity.getNpcData().setHasCape(false);
                    NPCScreen.getNpcData().setHasCape(false);
                })
                .pos(getX() + 35 + 73, getY() + 5 + 65)
                .size(70, 18)
                .build());
        this.addRenderableWidget(checkbox);
        this.addRenderableWidget(crouchCheckbox);
        this.addRenderableWidget(hurtTime);
        this.addRenderableWidget(yBodyRotSlider);
        this.addRenderableWidget(xBodyRotSlider);
        this.addRenderableWidget(zBodyRotSlider);
        ImageButton colorWheel;
        this.addRenderableWidget(colorWheel = new ImageButton(getX() + 2 + 35 + 82, getY() + 5 + 1, 20, 20, 0, 0, 20, COLOR_WHEEL, 20, 40, (p_214318_1_) -> {
            if (colorPicker.visible) {
                colorPicker.visible = false;
                colorPicker.active = false;
            } else {
                colorPicker.visible = true;
                colorPicker.active = true;
            }
        }));
        colorWheel.setTooltip(Tooltip.create(Component.literal("Change Name Color")));
        this.addRenderableWidget(colorPicker);
        this.addRenderableWidget(livingAnimations);
        addRenderableWidget(xTrans);
        addRenderableWidget(yTrans);
        addRenderableWidget(zTrans);
        addRenderableWidget(xBodyRot);
        addRenderableWidget(yBodyRot);
        addRenderableWidget(zBodyRot);
        this.addRenderableWidget(name);
        this.renderables.add(entityType);
        this.renderables.add(skinType);
        checkbox.setTooltip(Tooltip.create(Component.literal("Hide/Show Name")));
        xBodyRotSlider.setTooltip(Tooltip.create(Component.literal("X Rotation")));
        yBodyRotSlider.setTooltip(Tooltip.create(Component.literal("Y Rotation")));
        zBodyRotSlider.setTooltip(Tooltip.create(Component.literal("Z Rotation")));
        xTrans.setTooltip(Tooltip.create(Component.literal("X")));
        yTrans.setTooltip(Tooltip.create(Component.literal("Y")));
        zTrans.setTooltip(Tooltip.create(Component.literal("Z")));
    }

    @Override
    protected void renderBackground(GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick) {
        pGuiGraphics.drawString(font, "Name", getX() + 2 + 2, getY() + 5 + 6, 14737632);
        pGuiGraphics.drawString(font, "Skin", getX() + 2 + 2, getY() + 5 + 29, 14737632);
        pGuiGraphics.drawString(font, "Type", getX() + 2 + 2, getY() + 5 + 50, 14737632);
        pGuiGraphics.drawString(font, "Cape", getX() + 2 + 2, getY() + 5 + 71, 14737632);
        pGuiGraphics.drawString(font, "Entity", getX() + 2 + 2, getY() + 5 + 92, 14737632);
        pGuiGraphics.blit(ROTATE, getX() - 12 + width / 2 / 2, getY() + 8 + 130, 0, 0, 8, 8, 8, 8);
        pGuiGraphics.drawCenteredString(font, Component.literal("Rotation"), getX() + 18 + width / 2 / 2, getY() + 8 + 130, 0xFFFFFF);
        if (entityType.getSelected().icon() != null) {
            if (entityType.getSelected().object() == EntityType.PLAYER && NPCScreen.NPC_DATA.getCachedSkinData() != null) {
                ResourceLocation skin = NPCScreen.NPC_DATA.getFileSkin();
                pGuiGraphics.blit(skin, getX() + 2 + 35 + 82 + 41, getY() + 5 + 86, 18, 18, 8, 8, 8, 8, 64, 64);
                pGuiGraphics.blit(skin, getX() + 2 + 35 + 82 + 41, getY() + 5 + 86, 18, 18, 40, 8, 8, 8, 64, 64);
            } else {
                pGuiGraphics.blit(entityType.getSelected().icon(), getX() + 2 + 35 + 82 + 41, getY() + 5 + 86, 0, 0, 18, 18, 18, 18);
            }
        }
        pGuiGraphics.drawCenteredString(font, Component.literal("Position Offset"), getX() + 2 + width / 2 / 2, getY() + 5 + 200, 0xFFFFFF);
        pGuiGraphics.drawString(font, "Scale", getX() + 2 + 2, getY() + 5 + 244, 0xFFFFFF);

//        pGuiGraphics.drawCenteredString(font, Component.literal("Y Translation"), getX() + 2 + width / 2 / 2, getY() + 5 + 86 + 165, 0xFFFFFF);
//        pGuiGraphics.drawCenteredString(font, Component.literal("Z Translation"), getX() + 2 + width / 2 / 2, getY() + 5 + 86 + 187, 0xFFFFFF);
    }

    @Override
    protected void renderForeground(GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick) {

    }

    public Minecraft getMinecraft() {
        return Minecraft.getInstance();
    }
}
