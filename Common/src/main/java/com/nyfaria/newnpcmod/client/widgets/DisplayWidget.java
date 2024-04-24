package com.nyfaria.newnpcmod.client.widgets;

import com.nyfaria.newnpcmod.Constants;
import com.nyfaria.newnpcmod.api.EntityData;
import com.nyfaria.newnpcmod.api.ModSlider;
import com.nyfaria.newnpcmod.api.SkinType;
import com.nyfaria.newnpcmod.client.screens.NPCScreen;
import com.nyfaria.newnpcmod.client.widgets.api.ModCheckBox;
import com.nyfaria.newnpcmod.client.widgets.api.ParentWidget;
import com.nyfaria.newnpcmod.entity.NPCEntity;
import com.nyfaria.newnpcmod.init.EntityDataInit;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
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
    private FilteredSelectionWidget<EntityType<?>, FilteredSelectionWidget.SelectionEntry<EntityType<?>>> entityType;
    public static final ResourceLocation COLOR_WHEEL = new ResourceLocation(Constants.MODID, "textures/gui/button/color_wheel.png");
    public static final ResourceLocation CHECK_MARK_GREEN = new ResourceLocation(Constants.MODID, "textures/gui/button/check_mark_green.png");

    public DisplayWidget(NPCScreen parent, int pX, int pY, int pWidth, int pHeight, Component pMessage) {
        super(parent, pX, pY, pWidth, pHeight, pMessage);
    }

    @Override
    public void init(boolean rebuild) {
        this.font = this.getMinecraft().font;
        name = new EditBox(this.font, getX() + 35, getY() + 2, 80, 18, Component.nullToEmpty("Name"));
        name.setResponder((name) -> {
            parent.entity.getEntityData().get(NPCEntity.NPC_DATA).setName(name);
            NPCScreen.NPC_DATA.setName(name);
        });
        name.setValue(NPCScreen.NPC_DATA.getName());
        this.addRenderableWidget(Button.builder(Component.literal("Change"), button -> {
                    this.visible = false;
                    parent.skinSelectionWidget.visible = true;
                })
                .pos(getX() + 34, getY() + 23)
                .size(70, 18)
                .build());
        this.addRenderableWidget(Button.builder(Component.literal("Remove"), button -> {
                    NPCScreen.getNpcData().setCachedSkinData(null);
                    parent.entity.getNpcData().setCachedSkinData(null);
                })
                .pos(getX() + 35 + 73, getY() + 23)
                .size(70, 18)
                .build());
        skinType = new FilteredSelectionWidget<>(getX() + 35, getY() + 44, 142, Component.nullToEmpty("Skin Type"), (skinType) -> {
            parent.entity.getNpcData().setUrlSkinType(skinType);
            NPCScreen.NPC_DATA.setUrlSkinType(skinType);
        });
        this.addRenderableWidget(Button.builder(Component.literal("Change"), button -> {
                    this.visible = false;
                    parent.capeSelectionWidget.visible = true;
                })
                .pos(getX() + 34, getY() + 65)
                .size(70, 18)
                .build());
        this.addRenderableWidget(Button.builder(Component.literal("Remove"), button -> {
                    NPCScreen.getNpcData().setCachedCapeData(null);
                    parent.entity.getNpcData().setCachedCapeData(null);
                    parent.entity.getNpcData().setHasCape(false);
                    NPCScreen.getNpcData().setHasCape(false);
                })
                .pos(getX() + 35 + 73, getY() + 65)
                .size(70, 18)
                .build());
        FilteredSelectionWidget.SelectionEntry<SkinType> entry = new FilteredSelectionWidget.SelectionEntry<>(SkinType.DEFAULT, Component.nullToEmpty("Player"));
        FilteredSelectionWidget.SelectionEntry<SkinType> entry1 = new FilteredSelectionWidget.SelectionEntry<>(SkinType.SLIM, Component.nullToEmpty("Slim Player"));
        skinType.addEntry(entry);
        skinType.addEntry(entry1);
        skinType.setSelected(parent.entity.getNpcData().getUrlSkinType() == SkinType.DEFAULT ? entry : entry1, false);
        this.addRenderableWidget(name);
        colorPicker = new ColorPickerWidget<>(this, getX() + 180, getY() + 2, 130, 105, Component.nullToEmpty("Color Picker"), (color) -> {
            parent.entity.getEntityData().get(NPCEntity.NPC_DATA).setNameColor(color);
            NPCScreen.NPC_DATA.setNameColor(color);
        });
        colorPicker.visible = false;
        colorPicker.active = false;
        colorPicker.setFromRBG(NPCScreen.NPC_DATA.getNameColor());
        ModCheckBox checkbox = new ModCheckBox(getX() + 35 + 82, getY() + 2, 10, 10, Component.nullToEmpty("Show?"), NPCScreen.NPC_DATA.isShowName(), true) {
            @Override
            public void onPress() {
                super.onPress();
                parent.entity.getEntityData().get(NPCEntity.NPC_DATA).setShowName(this.selected());
                NPCScreen.NPC_DATA.setShowName(this.selected());
            }
        };
        ModCheckBox crouchCheckbox = new ModCheckBox(getX() + 2, getY() + 107, 10, 10, Component.nullToEmpty("Sneak?"), NPCScreen.NPC_DATA.isSneaking(), true) {
            @Override
            public void onPress() {
                super.onPress();
                parent.entity.getEntityData().get(NPCEntity.NPC_DATA).setSneaking(this.selected());
                NPCScreen.NPC_DATA.setSneaking(this.selected());
            }
        };
        ModCheckBox hurtTime = new ModCheckBox(getX() + 2, getY() + 120, 10, 10, Component.nullToEmpty("Hurt?"), NPCScreen.NPC_DATA.getHurtTime(), true) {
            @Override
            public void onPress() {
                super.onPress();
                parent.entity.getEntityData().get(NPCEntity.NPC_DATA).setHurtTime(this.selected());
                NPCScreen.NPC_DATA.setHurtTime(this.selected());
                parent.entity.hurtTime = this.selected() ? 10 : 0;
            }
        };
        ModCheckBox livingAnimations = new ModCheckBox(getX() + 2, getY() + 133, 10, 10, Component.nullToEmpty("Living Animations?"), NPCScreen.NPC_DATA.getHurtTime(), true) {
            @Override
            public void onPress() {
                super.onPress();
                parent.entity.getEntityData().get(NPCEntity.NPC_DATA).setHasLivingAnimations(this.selected());
                NPCScreen.NPC_DATA.setHasLivingAnimations(this.selected());
            }
        };
        yBodyRotSlider = new ModSlider(getX() + 5, getY() + 184, 160, 10, Component.empty(), Component.empty(), -180, 180, 0, false, value -> {
            parent.entity.getNpcData().setyRot(value);
            NPCScreen.getNpcData().setyRot(value);
        });
        xBodyRotSlider = new ModSlider(getX() + 5, getY() + 164, 160, 10, Component.empty(), Component.empty(), -180, 180, 0, false, value -> {
            parent.entity.getNpcData().setxRot(value);
            NPCScreen.getNpcData().setxRot(value);
        });
        zBodyRotSlider = new ModSlider(getX() + 5, getY() + 204, 160, 10, Component.empty(), Component.empty(), -180, 180, 0, false, value -> {
            parent.entity.getNpcData().setzRot(value);
            NPCScreen.getNpcData().setzRot(value);
        });
        entityType = new FilteredSelectionWidget<>(getX() + 35, getY() + 86, 121, Component.nullToEmpty("Entity Type"), (type) -> {
            parent.entity.getNpcData().setEntityType((EntityType<? extends LivingEntity>) type);
            NPCScreen.getNpcData().setEntityType((EntityType<? extends LivingEntity>) type);
            parent.entity.getNpcData().setCachedSkinData(null);
            NPCScreen.getNpcData().setCachedSkinData(null);
            parent.positionWidget.bodyPartSelection.clearEntries();
            ResourceLocation entityRl = BuiltInRegistries.ENTITY_TYPE.getKey(parent.entity.getNpcData().getEntityType());
            Registry<EntityData> entityDataRegistry = EntityDataInit.getRegistry(Minecraft.getInstance().level.registryAccess());
            EntityData eData = entityDataRegistry.get(entityRl);
            for (String bp : eData.bodyPartNames().keySet()) {
                parent.positionWidget.bodyPartSelection.addEntry(new FilteredSelectionWidget.SelectionEntry<>(bp, Component.literal(bp)));
            }
            parent.positionWidget.bodyPartSelection.setSelected(parent.positionWidget.bodyPartSelection.stream().findFirst().get(), true);
            parent.skinSelectionWidget.rebuild();
        });
        EntityDataInit.getRegistry(Minecraft.getInstance().level.registryAccess()).forEach((entityData) -> {
            ResourceLocation entityRl = BuiltInRegistries.ENTITY_TYPE.getKey(entityData.type());
            entityType.addEntry(new FilteredSelectionWidget.SelectionEntry<>(entityData.type(), Component.translatableWithFallback(entityData.type().getDescriptionId(), "error"), new ResourceLocation(Constants.MODID, "textures/gui/entityicon/" + entityRl.getNamespace() + "/" + entityRl.getPath() + ".png")));
        });
        if (NPCScreen.NPC_DATA.getEntityType() != null) {
            entityType.setSelected(new FilteredSelectionWidget.SelectionEntry<>(NPCScreen.NPC_DATA.getEntityType(), Component.translatable(NPCScreen.NPC_DATA.getEntityType().getDescriptionId(), "error"), new ResourceLocation(Constants.MODID, "textures/gui/entityicon/minecraft/player.png")), false);
        }
        entityType.setFilter((text, selection) -> {
            if (entityType.getSelected().object().getDescription().getString().equalsIgnoreCase(text))
                return true;
            return selection.object().getDescription().getString().toLowerCase().contains(text.toLowerCase());
        });


        this.addRenderableWidget(skinType);
        this.addRenderableWidget(checkbox);
        this.addRenderableWidget(crouchCheckbox);
        this.addRenderableWidget(hurtTime);
        this.addRenderableWidget(yBodyRotSlider);
        this.addRenderableWidget(xBodyRotSlider);
        this.addRenderableWidget(zBodyRotSlider);
        this.addRenderableWidget(entityType);
        this.addRenderableWidget(new ImageButton(getX() + 180 - 12 - 9, getY() + 2, 20, 20, 0, 0, 20, COLOR_WHEEL, 20, 40, (p_214318_1_) -> {
            if (colorPicker.visible) {
                colorPicker.visible = false;
                colorPicker.active = false;
            } else {
                colorPicker.visible = true;
                colorPicker.active = true;
            }
        }));
        this.addRenderableWidget(colorPicker);
        this.addRenderableWidget(livingAnimations);
    }

    @Override
    protected void renderBackground(GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick) {
        pGuiGraphics.drawString(font, "Name:", getX() + 2, getY() + 2, 14737632);
        pGuiGraphics.drawString(font, "Skin:", getX() + 2, getY() + 23, 14737632);
        pGuiGraphics.drawString(font, "Type:", getX() + 2, getY() + 44, 14737632);
        pGuiGraphics.drawString(font, "Cape:", getX() + 2, getY() + 65, 14737632);
        pGuiGraphics.drawString(font, "Entity:", getX() + 2, getY() + 86, 14737632);
        pGuiGraphics.drawCenteredString(font, Component.literal("X Rotation"), getX() + width / 2 / 2, getY() + 157, 0xFFFFFF);
        pGuiGraphics.drawCenteredString(font, Component.literal("Y Rotation"), getX() + width / 2 / 2, getY() + 177, 0xFFFFFF);
        pGuiGraphics.drawCenteredString(font, Component.literal("Z Position"), getX() + width / 2 / 2, getY() + 197, 0xFFFFFF);
        if (entityType.getSelected().icon() != null) {
            pGuiGraphics.blit(entityType.getSelected().icon(), getX() + 35 + 82 +41, getY() + 86, 0, 0, 18, 18, 18, 18);
        }
    }

    @Override
    protected void renderForeground(GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick) {

    }

    public Minecraft getMinecraft() {
        return Minecraft.getInstance();
    }
}
