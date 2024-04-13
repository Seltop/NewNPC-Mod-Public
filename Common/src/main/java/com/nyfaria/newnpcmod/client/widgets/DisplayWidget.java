package com.nyfaria.newnpcmod.client.widgets;

import com.nyfaria.newnpcmod.Constants;
import com.nyfaria.newnpcmod.api.CapeEnum;
import com.nyfaria.newnpcmod.api.EntityData;
import com.nyfaria.newnpcmod.api.ModSlider;
import com.nyfaria.newnpcmod.api.SkinType;
import com.nyfaria.newnpcmod.client.screens.NPCScreen;
import com.nyfaria.newnpcmod.client.widgets.api.ModCheckBox;
import com.nyfaria.newnpcmod.client.widgets.api.ParentWidget;
import com.nyfaria.newnpcmod.entity.NPCEntity;
import com.nyfaria.newnpcmod.init.EntityDataInit;
import com.nyfaria.newnpcmod.network.packets.c2s.SkinFromPlayerPacketC2S;
import commonnetwork.api.Network;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.apache.commons.io.IOUtils;

import java.io.IOException;
import java.net.URL;
import java.nio.ByteBuffer;
import java.util.Arrays;

public class DisplayWidget extends ParentWidget<NPCScreen> {
    private Font font;
    public EditBox name;
    public EditBox textures;
    public FilteredSelectionWidget<SkinType, FilteredSelectionWidget.SelectionEntry<SkinType>> skinType;
    public FilteredSelectionWidget<CapeEnum, FilteredSelectionWidget.SelectionEntry<CapeEnum>> capeSelector;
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
        name = new EditBox(this.font, getX() + 35, getY() + 2, 80, 10, Component.nullToEmpty("Name"));
        name.setResponder((name) -> {
            parent.entity.getEntityData().get(NPCEntity.NPC_DATA).setName(name);
            NPCScreen.NPC_DATA.setName(name);
        });
        name.setValue(NPCScreen.NPC_DATA.getName());
        textures = new EditBox(this.font, getX() + 35, getY() + 15, 80, 10, Component.nullToEmpty("texture"));
        skinType = new FilteredSelectionWidget<>(getX() + 35, getY() + 28, 80, Component.nullToEmpty("Skin Type"), (skinType) -> {
            parent.entity.getNpcData().setUrlSkinType(skinType);
            NPCScreen.NPC_DATA.setUrlSkinType(skinType);
        });
        FilteredSelectionWidget.SelectionEntry<SkinType> entry = new FilteredSelectionWidget.SelectionEntry<>(SkinType.DEFAULT, Component.nullToEmpty("Player"));
        FilteredSelectionWidget.SelectionEntry<SkinType> entry1 = new FilteredSelectionWidget.SelectionEntry<>(SkinType.SLIM, Component.nullToEmpty("Slim Player"));
        skinType.addEntry(entry);
        skinType.addEntry(entry1);
        skinType.setSelected(parent.entity.getNpcData().getUrlSkinType() == SkinType.DEFAULT ? entry : entry1, false);
        this.addRenderableWidget(name);
        this.addRenderableWidget(textures);
        this.addRenderableWidget(new ImageButton(getX() + 35 + 82, getY() + 15, 10, 9, 0, 0, 9, CHECK_MARK_GREEN, 10, 19, (p_214318_1_) -> {
//            Network.getNetworkHandler().sendToServer(new SkinFromPlayerPacketC2S(textures.getValue()));
            this.visible = false;
            parent.skinSelectionWidget.visible = true;
        }));
        colorPicker = new ColorPickerWidget<>(this, getX() + 35 + 82 + 11, getY() + 2, 130, 105, Component.nullToEmpty("Color Picker"), (color) -> {
            parent.entity.getEntityData().get(NPCEntity.NPC_DATA).setNameColor(color);
            NPCScreen.NPC_DATA.setNameColor(color);
        });
        colorPicker.visible = false;
        colorPicker.active = false;
        colorPicker.setFromRBG(NPCScreen.NPC_DATA.getNameColor());
        ModCheckBox checkbox = new ModCheckBox(getX() + 35 + 82 + 11, getY() + 2, 10, 10, Component.nullToEmpty("Show?"), NPCScreen.NPC_DATA.isShowName(), true) {
            @Override
            public void onPress() {
                super.onPress();
                parent.entity.getEntityData().get(NPCEntity.NPC_DATA).setShowName(this.selected());
                NPCScreen.NPC_DATA.setShowName(this.selected());
            }
        };
        ModCheckBox hurtTime = new ModCheckBox(getX() + 35 + 82 + 11, getY() + 15, 10, 10, Component.nullToEmpty("Hurt?"), NPCScreen.NPC_DATA.getHurtTime(), true) {
            @Override
            public void onPress() {
                super.onPress();
                parent.entity.getEntityData().get(NPCEntity.NPC_DATA).setHurtTime(this.selected());
                NPCScreen.NPC_DATA.setHurtTime(this.selected());
                parent.entity.hurtTime = this.selected() ? 10 : 0;
            }
        };

        capeSelector = new FilteredSelectionWidget<>(getX() + 35, getY() + 41, 80, Component.nullToEmpty("Cape"), (capeEnum) -> {
            parent.entity.getNpcData().setCapeEnum(capeEnum);
            NPCScreen.NPC_DATA.setCapeEnum(capeEnum);
            try {
                parent.entity.getNpcData().setCachedCapeData(ByteBuffer.wrap(IOUtils.toByteArray(new URL(capeEnum.getUrl()))));
                NPCScreen.NPC_DATA.setCachedCapeData(ByteBuffer.wrap(IOUtils.toByteArray(new URL(capeEnum.getUrl()))));
            } catch (IOException ignored) {
            }

        });
        Arrays.stream(CapeEnum.values()).forEach((capeEnum) -> {
            capeSelector.addEntry(new FilteredSelectionWidget.SelectionEntry<>(capeEnum, Component.nullToEmpty(capeEnum.name())));
        });
        yBodyRotSlider = new ModSlider(getX() + 5, getY() + 164, 160, 10, Component.empty(), Component.empty(), -180, 180, 0, false, value -> {
            parent.entity.getNpcData().setyRot(value);
            NPCScreen.getNpcData().setyRot(value);
        });
        xBodyRotSlider = new ModSlider(getX() + 5, getY() + 184, 160, 10, Component.empty(), Component.empty(), -180, 180, 0, false, value -> {
            parent.entity.getNpcData().setxRot(value);
            NPCScreen.getNpcData().setxRot(value);
        });
        zBodyRotSlider = new ModSlider(getX() + 5, getY() + 204, 160, 10, Component.empty(), Component.empty(), -180, 180, 0, false, value -> {
            parent.entity.getNpcData().setzRot(value);
            NPCScreen.getNpcData().setzRot(value);
        });
        entityType = new FilteredSelectionWidget<>(getX() + 35, getY() + 54, 80, Component.nullToEmpty("Entity Type"), (type) -> {
            parent.entity.getNpcData().setEntityType((EntityType<? extends LivingEntity>) type);
            NPCScreen.getNpcData().setEntityType((EntityType<? extends LivingEntity>) type);
            parent.positionWidget.bodyPartSelection.clearEntries();
            ResourceLocation entityRl = BuiltInRegistries.ENTITY_TYPE.getKey(parent.entity.getNpcData().getEntityType());
            Registry<EntityData> entityDataRegistry = EntityDataInit.getRegistry(Minecraft.getInstance().level.registryAccess());
            EntityData eData = entityDataRegistry.get(entityRl);
            for (String bp : eData.bodyPartNames()) {
                parent.positionWidget.bodyPartSelection.addEntry(new FilteredSelectionWidget.SelectionEntry<>(bp, Component.literal(bp)));
            }
        });
        EntityDataInit.getRegistry(Minecraft.getInstance().level.registryAccess()).forEach((entityData) -> {
            entityType.addEntry(new FilteredSelectionWidget.SelectionEntry<>(entityData.type(), Component.translatableWithFallback(entityData.type().getDescriptionId(), "error")));
        });
        if (NPCScreen.NPC_DATA.getEntityType() != null) {
            entityType.setSelected(new FilteredSelectionWidget.SelectionEntry<>(NPCScreen.NPC_DATA.getEntityType(), Component.translatable(NPCScreen.NPC_DATA.getEntityType().getDescriptionId(), "error")), false);
        }

        this.addRenderableWidget(skinType);
        this.addRenderableWidget(capeSelector);
        this.addRenderableWidget(checkbox);
        this.addRenderableWidget(hurtTime);
        this.addRenderableWidget(yBodyRotSlider);
        this.addRenderableWidget(xBodyRotSlider);
        this.addRenderableWidget(zBodyRotSlider);
        this.addRenderableWidget(entityType);
        this.addRenderableWidget(new ImageButton(getX() + 35 + 82, getY() + 2, 10, 10, 0, 0, 10, COLOR_WHEEL, 10, 20, (p_214318_1_) -> {
            if (colorPicker.visible) {
                colorPicker.visible = false;
                colorPicker.active = false;
                checkbox.active = true;
                checkbox.visible = true;
                hurtTime.active = true;
                hurtTime.visible = true;
            } else {
                colorPicker.visible = true;
                colorPicker.active = true;
                checkbox.active = false;
                checkbox.visible = false;
                hurtTime.active = false;
                hurtTime.visible = false;
            }
        }));
        this.addRenderableWidget(colorPicker);
    }

    @Override
    protected void renderBackground(GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick) {
        pGuiGraphics.drawString(font, "Name:", getX() + 2, getY() + 2, 14737632);
        pGuiGraphics.drawString(font, "Skin:", getX() + 2, getY() + 16, 14737632);
        pGuiGraphics.drawString(font, "Type:", getX() + 2, getY() + 30, 14737632);
        pGuiGraphics.drawString(font, "Cape:", getX() + 2, getY() + 43, 14737632);
        pGuiGraphics.drawCenteredString(font, Component.literal("X Rotation"), getX() + width / 2, getY() + 157, 0xFFFFFF);
        pGuiGraphics.drawCenteredString(font, Component.literal("Y Rotation"), getX() + width / 2, getY() + 177, 0xFFFFFF);
        pGuiGraphics.drawCenteredString(font, Component.literal("Z Position"), getX() + width / 2, getY() + 197, 0xFFFFFF);

    }

    @Override
    protected void renderForeground(GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick) {

    }

    public Minecraft getMinecraft() {
        return Minecraft.getInstance();
    }
}
