package com.nyfaria.newnpcmod.client.widgets;

import com.nyfaria.newnpcmod.Constants;
import com.nyfaria.newnpcmod.api.CustomSkinManager;
import com.nyfaria.newnpcmod.api.SkinDownloader;
import com.nyfaria.newnpcmod.client.screens.NPCScreen;
import com.nyfaria.newnpcmod.client.widgets.api.ParentWidget;
import com.nyfaria.newnpcmod.network.packets.c2s.SkinFromPlayerPacketC2S;
import commonnetwork.api.Network;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.concurrent.atomic.AtomicInteger;

public class SkinWidget extends ParentWidget<NPCScreen> {
    private File skinFolder;
    private EditBox filter;
    private DownloadSkinWidget downloadSkinWidget;
    private int widgetWidth = 181;
    private String skinFolderString = "new_npc_mod/skins";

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
        this.widgetWidth = 181;
        skinFolderString = "new_npc_mod/skins";
        if (parent.entity.getNpcData().getEntityType() != EntityType.PLAYER) {
            ResourceLocation resourceLocation = EntityType.getKey(parent.entity.getNpcData().getEntityType());
            skinFolderString = "new_npc_mod/skins/" + resourceLocation.getNamespace() + "/" + resourceLocation.getPath();
        }
        loadSkinsFromFolder("customnpcs/assets/customnpcs/textures");
        loadSkinsFromFolder(skinFolderString);
        downloadSkinWidget = new DownloadSkinWidget(this, getX() + this.width / 2 - 85, getY() + 60, this.widgetWidth - 10, 80, Component.empty());
        downloadSkinWidget.visible = false;
        ImageButton download = new ImageButton(getX() + this.widgetWidth - 55, getY() + 5, 20, 20, 0, 0, 20, new ResourceLocation(Constants.MODID, "textures/gui/button/plus_green.png"), 20, 40, (p_214318_1_) -> {
            downloadSkinWidget.init(true);
            downloadSkinWidget.visible = !downloadSkinWidget.visible;
        });
        download.setTooltip(Tooltip.create(Component.literal("Download Skin")));
        this.addRenderableNoScissorWidget(download);
        Button upload = ModButton.modBuilder(Component.literal("↑"), button -> {
            try {
                if (!skinFolder.exists())
                    skinFolder.mkdirs();
                Util.getPlatform().openUri(skinFolder.toURI());
            } catch (Exception ignore) {
            }
        }).pos(getX() + this.widgetWidth - 30, getY() + 5).width(20).build();
        upload.setTooltip(Tooltip.create(Component.literal("Open Skins Folder")));
        this.addRenderableNoScissorWidget(upload);
        rebuildSkins();
        filter = new EditBox(Minecraft.getInstance().font, this.getX() + 5, this.getY() + 32, this.widgetWidth - 5, 15, Component.empty());
        filter.setHint(Component.literal("Filter").withStyle(ChatFormatting.GRAY));
        filter.setResponder(value -> {
            rebuildSkins();
        });
        this.addRenderableNoScissorWidget(filter);
        this.addRenderableNoScissorWidget(downloadSkinWidget);
        downloadSkinWidget.visible = false;
        this.addRenderableNoScissorWidget(ModButton.modBuilder(Component.literal("<"), button -> {
            this.visible = false;
            parent.displayWidget.visible = true;
        }).pos(getX() + 5, getY() + 5).width(20).build());
    }

    public void rebuildSkins() {
        skinFolderString = "new_npc_mod/skins";
        if (parent.entity.getNpcData().getEntityType() != EntityType.PLAYER) {
            ResourceLocation resourceLocation = EntityType.getKey(parent.entity.getNpcData().getEntityType());
            skinFolderString = "new_npc_mod/skins/" + resourceLocation.getNamespace() + "/" + resourceLocation.getPath();
        }
        loadSkinsFromFolder("customnpcs/assets/customnpcs/textures");
        loadSkinsFromFolder(skinFolderString);
        this.children().removeAll(this.renderables);
        this.renderables.clear();
        ByteBuffer buffer = NPCScreen.getNpcData().getCachedSkinData();
        AtomicInteger x = new AtomicInteger();
        AtomicInteger y = new AtomicInteger();
        if (parent.entity.getNpcData().getEntityType() == EntityType.PLAYER) {
            CustomSkinManager.getAllSkins().forEach((skin, texture) -> {
                String name = texture.getLocation().getPath().substring(texture.getLocation().getPath().lastIndexOf("/") + 1);
                if (filter!=null && !filter.getValue().isEmpty() && !name.toLowerCase().contains(filter.getValue().toLowerCase()))
                    return;
                EntityDisplayWidget edWidget = new EntityDisplayWidget<>(
                        getX() + 2 + x.get(),
                        getY() + 48 + y.get(),
                        (this.widgetWidth - 4) / 3,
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
                );
                edWidget.setTooltip(Tooltip.create(Component.literal(name)));
                this.addRenderableWidget(edWidget);
                if (x.get() >= (this.widgetWidth - 1) - (this.widgetWidth - 1) / 3) {
                    x.set(0);
                    y.set(y.get() + 60);
                } else
                    x.set(x.get() + (this.widgetWidth - 1) / 3);
            });
        } else {
            CustomSkinManager.getAllSkinsForEntity(parent.entity.getNpcData().getEntityType()).forEach(skin -> {
                this.addRenderableWidget(new EntityDisplayWidget<>(
                        getX() + x.get(),
                        getY() + 48 + y.get(),
                        (this.widgetWidth - 3) / 3,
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
                if (x.get() >= this.widgetWidth - this.widgetWidth / 3) {
                    x.set(0);
                    y.set(y.get() + 60);
                } else
                    x.set(x.get() + this.widgetWidth / 3);
            });
        }
    }

    @Override
    public int getScissorsTopYOffset() {
        return 48;
    }


    @Override
    protected void renderBackground(GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick) {
    }

    @Override
    protected void renderForeground(GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick) {

    }

    void loadSkinsFromFolder(String folder) {
        skinFolder = Minecraft.getInstance().gameDirectory.toPath().resolve(folder).toFile();
        if (skinFolder.exists()) {
            for (File listFile : skinFolder.listFiles()) {
                if (listFile.getName().endsWith(".png")) {
                    try {
                        ByteBuffer buffer1 = SkinDownloader.getTextureBufferFromURL(listFile.toURI().toURL().toString());
                        if (parent.entity.getNpcData().getEntityType() == EntityType.PLAYER)
                            CustomSkinManager.getOrCreateSkinTexture(listFile.getName().replace(".png", ""), buffer1);
                        else
                            CustomSkinManager.getOrCreateEntitySkinTexture(parent.entity.getNpcData().getEntityType(), listFile.getName().replace(".png", ""), buffer1);
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
            }

        }
    }

    @Override
    public void renderAfterScissor(GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick) {
        super.renderAfterScissor(pGuiGraphics, pMouseX, pMouseY, pPartialTick);
        pGuiGraphics.pose().pushPose();
        pGuiGraphics.pose().scale(2, 2, 2);
        pGuiGraphics.drawString(Minecraft.getInstance().font, "Skins", Mth.floor((this.getX() + 30) * 0.5), Mth.floor((this.getY() + 8) * 0.5), 0xFFFFFFFF);
        pGuiGraphics.pose().popPose();
    }
}
