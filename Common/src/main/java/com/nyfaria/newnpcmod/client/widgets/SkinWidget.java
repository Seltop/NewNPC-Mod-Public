package com.nyfaria.newnpcmod.client.widgets;

import com.nyfaria.newnpcmod.Constants;
import com.nyfaria.newnpcmod.api.CustomSkinManager;
import com.nyfaria.newnpcmod.api.SkinDownloader;
import com.nyfaria.newnpcmod.client.screens.NPCScreen;
import com.nyfaria.newnpcmod.client.widgets.api.ParentWidget;
import com.nyfaria.newnpcmod.network.packets.c2s.SkinFromPlayerPacketC2S;
import commonnetwork.api.Network;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import org.jetbrains.annotations.Nullable;

import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.concurrent.atomic.AtomicInteger;

public class SkinWidget extends ParentWidget<NPCScreen> {
    private EditBox textures;
    private File skinFolder;

    public SkinWidget(@Nullable NPCScreen parent, int pX, int pY, int pWidth, int pHeight, int columns) {
        super(parent, pX, pY, pWidth, pHeight, Component.empty());
    }

    @Override
    public boolean doesScissor() {
        return true;
    }

    @Override
    public boolean mouseScrolled(double pMouseX, double pMouseY, double pDelta) {
        for (Renderable renderable : renderables) {
            if (renderable instanceof EntityDisplayWidget) {
                ((EntityDisplayWidget<?>) renderable).setY(((EntityDisplayWidget<?>) renderable).getY() + (int) pDelta * 10);
            }
        }
        return super.mouseScrolled(pMouseX, pMouseY, pDelta);
    }

    @Override
    public void init(boolean rebuild) {
        String folder = "new_npc_mod/skins";
        if(parent.entity.getNpcData().getEntityType()!= EntityType.PLAYER){
            ResourceLocation resourceLocation = EntityType.getKey(parent.entity.getNpcData().getEntityType());
            folder = "new_npc_mod/skins/"+ resourceLocation.getNamespace() + "/" + resourceLocation.getPath();
        }
        skinFolder = Minecraft.getInstance().gameDirectory.toPath().resolve(folder).toFile();
        if (skinFolder.exists()){
            for (File listFile : skinFolder.listFiles()) {
                if (listFile.getName().endsWith(".png")) {
                    try {
                        ByteBuffer buffer1 = SkinDownloader.getTextureBufferFromURL(listFile.toURI().toURL().toString());
                        if(parent.entity.getNpcData().getEntityType() == EntityType.PLAYER)
                            CustomSkinManager.getOrCreateSkinTexture(buffer1);
                        else
                            CustomSkinManager.getOrCreateEntitySkinTexture(parent.entity.getNpcData().getEntityType(), buffer1);
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
            }

        }
        this.textures = new EditBox(Minecraft.getInstance().font, this.getX() + 10, this.getY() + 5, this.width - 80, 20, Component.empty());
        this.addRenderableNoScissorWidget(textures);
        this.addRenderableNoScissorWidget(new ImageButton(getX() + width - 55, getY() + 5, 20, 20, 0, 0, 20, new ResourceLocation(Constants.MODID, "textures/gui/button/plus_green.png"), 20, 40, (p_214318_1_) -> {
            if (textures.getValue().contains("http")) {
                try {
                    ByteBuffer buffer = SkinDownloader.getTextureBufferFromURL(textures.getValue());
                    if(parent.entity.getNpcData().getEntityType() == EntityType.PLAYER) {
                        if (CustomSkinManager.getOrCreateSkinTexture(buffer) != null) {
                            NPCScreen.getNpcData().setCachedSkinData(buffer);
                            rebuild();
                        }
                    } else {
                        if (CustomSkinManager.getOrCreateEntitySkinTexture(parent.entity.getNpcData().getEntityType(), buffer) != null) {
                            NPCScreen.getNpcData().setCachedSkinData(buffer);
                            rebuild();
                        }
                    }
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }

            } else if (!textures.getValue().isEmpty()) {
                Network.getNetworkHandler().sendToServer(new SkinFromPlayerPacketC2S(textures.getValue()));
            }
        }));
        textures.setMaxLength(10000);
        this.addRenderableNoScissorWidget(Button.builder(Component.literal("↑"), button -> {
            try {
                if (!skinFolder.exists())
                    skinFolder.mkdirs();
                Util.getPlatform().openUri(skinFolder.toURI());
            } catch (Exception ignore) {
            }
        }).pos(getX() + this.width - 30, getY() + 5).width(20).build());
        ByteBuffer buffer = NPCScreen.getNpcData().getCachedSkinData();
        AtomicInteger x = new AtomicInteger();
        AtomicInteger y = new AtomicInteger();
        if(parent.entity.getNpcData().getEntityType() == EntityType.PLAYER) {
            CustomSkinManager.getAllSkins().forEach(skin -> {
                this.addRenderableWidget(new EntityDisplayWidget<>(
                        getX() + x.get(),
                        getY() + 30 + y.get(),
                        (width - 3) / 3,
                        60,
                        parent.entity,
                        entity -> {
                            entity.getNpcData().setCachedSkinData(skin);
                        },
                        entity -> {
                            entity.getNpcData().setCachedSkinData(buffer);
                        },
                        widget -> {
                            NPCScreen.getNpcData().setCachedSkinData(skin);
                            this.visible = false;
                            parent.displayWidget.visible = true;
                        }
                ));
                if (x.get() >= this.width - this.width / 3) {
                    x.set(0);
                    y.set(y.get() + 60);
                } else
                    x.set(x.get() + this.width / 3);
            });
        } else {
            CustomSkinManager.getAllSkinsForEntity(parent.entity.getNpcData().getEntityType()).forEach(skin -> {
                this.addRenderableWidget(new EntityDisplayWidget<>(
                        getX() + x.get(),
                        getY() + 30 + y.get(),
                        (width - 3) / 3,
                        60,
                        parent.entity,
                        entity -> {
                            entity.getNpcData().setCachedSkinData(skin);
                        },
                        entity -> {
                            entity.getNpcData().setCachedSkinData(buffer);
                        },
                        widget -> {
                            NPCScreen.getNpcData().setCachedSkinData(skin);
                            this.visible = false;
                            parent.displayWidget.visible = true;
                        }
                ));
                if (x.get() >= this.width - this.width / 3) {
                    x.set(0);
                    y.set(y.get() + 60);
                } else
                    x.set(x.get() + this.width / 3);
            });
        }
    }

    @Override
    public int getScissorsTopYOffset() {
        return 30;
    }


    @Override
    protected void renderBackground(GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick) {

    }

    @Override
    protected void renderForeground(GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick) {

    }
}
