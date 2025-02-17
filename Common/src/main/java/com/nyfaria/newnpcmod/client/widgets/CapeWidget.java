package com.nyfaria.newnpcmod.client.widgets;

import com.nyfaria.newnpcmod.api.BodyPartTransforms;
import com.nyfaria.newnpcmod.api.CustomSkinManager;
import com.nyfaria.newnpcmod.api.CustomSkinTexture;
import com.nyfaria.newnpcmod.api.SkinDownloader;
import com.nyfaria.newnpcmod.client.screens.NPCScreen;
import com.nyfaria.newnpcmod.client.widgets.api.ParentWidget;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

public class CapeWidget extends ParentWidget<NPCScreen> {
   private EditBox textures;
   private EditBox filter;
   private DownloadCapeWidget downloadCapeWidget;
   private int widgetWidth = 181;

   public CapeWidget(@Nullable NPCScreen parent, int pX, int pY, int pWidth, int pHeight, int columns) {
      super(parent, pX, pY, pWidth, pHeight, Component.empty());
      File file = Minecraft.getInstance().gameDirectory.toPath().resolve("new_npc_mod/capes").toFile();
      if (file.exists()) {
         File[] files = file.listFiles();

	      for (File listFile : files) {
		      if (listFile.getName().endsWith(".png")) {
			      try {
				      ByteBuffer buffer1 = SkinDownloader.getCapeTextureBufferFromURL(listFile.toURI().toURL().toString());
				      CustomSkinManager.getOrCreateCapeTexture(listFile.getName().replace(".png", ""), buffer1);
			      } catch (IOException var13) {
				      var13.printStackTrace();
			      }
		      }
	      }
      }

   }

   public boolean doesScissor() {
      return true;
   }



   @Override
   public boolean mouseScrolled(double pMouseX, double pMouseY, double pDelta) {
	   for (Renderable value : this.renderables) {
		   if (value instanceof EntityDisplayWidget widget) {
			   widget.setY(((EntityDisplayWidget) value).getY() + (int) pDelta * 10);
		   }
	   }

      return super.mouseScrolled(pMouseX, pMouseY, pDelta);
   }

   public void init(boolean rebuild) {
      this.widgetWidth = 181;
      this.addRenderableNoScissorWidget(new ImageButton(this.getX() + this.widgetWidth - 55, this.getY() + 5, 20, 20, 0, 0, 20, new ResourceLocation("newnpcmod", "textures/gui/button/plus_green.png"), 20, 40, (p_214318_1_) -> {
         this.downloadCapeWidget.init(true);
         this.downloadCapeWidget.visible = !this.downloadCapeWidget.visible;
      }));
      this.addRenderableNoScissorWidget(ModButton.modBuilder(Component.literal("↑"), (button) -> {
         try {
            File file = Minecraft.getInstance().gameDirectory.toPath().resolve("new_npc_mod/capes").toFile();
            if (!file.exists()) {
               file.mkdirs();
            }

            Util.getPlatform().openUri(Minecraft.getInstance().gameDirectory.toPath().resolve("new_npc_mod/capes").toUri());
         } catch (Exception var2) {
         }

      }).pos(this.getX() + this.widgetWidth - 30, this.getY() + 5).width(20).build());
      this.downloadCapeWidget = new DownloadCapeWidget(this, this.getX() + this.width / 2 - 85, this.getY() + 60, 170, 80, Component.empty());
      this.addSkinsFromList(CustomSkinManager.getAllCapes());
      TabsWidget.OnClickTab onClickTab = (tab) -> {
         if (tab == 0) {
            this.children().removeAll(this.renderables);
            this.renderables.clear();
            this.addSkinsFromList(CustomSkinManager.getAllCapes());
         } else if (tab == 1) {
            this.children().removeAll(this.renderables);
            this.renderables.clear();
            this.addSkinsFromList(CustomSkinManager.getAllMinecraftCapes());
         } else if (tab == 2) {
            this.children().removeAll(this.renderables);
            this.renderables.clear();
            this.addSkinsFromList(CustomSkinManager.getAllLunarCapes());
         }

      };
      TabsWidget tabsWidget;
      if (!CustomSkinManager.getAllLunarCapes().isEmpty()) {
         tabsWidget = new TabsWidget(this.getX(), this.getY() + 30, 12, this.widgetWidth + 3, Component.nullToEmpty("Tabs"), onClickTab, new String[]{"Personal", "Minecraft", "Lunar"});
      } else {
         tabsWidget = new TabsWidget(this.getX(), this.getY() + 30, 12, this.widgetWidth + 3, Component.nullToEmpty("Tabs"), onClickTab, new String[]{"Personal", "Minecraft"});
      }

      this.addRenderableNoScissorWidget(tabsWidget);
      this.filter = new EditBox(Minecraft.getInstance().font, this.getX() + 5, this.getY() + 45, this.widgetWidth - 5, 15, Component.empty());
      this.filter.setHint(Component.literal("Filter").withStyle(ChatFormatting.GRAY));
      this.filter.setResponder((p_214318_1_) -> {
         this.children().removeAll(this.renderables);
         this.renderables.clear();
         if (tabsWidget.getSelectedTab() == 0) {
            this.addSkinsFromList(CustomSkinManager.getAllCapes());
         } else if (tabsWidget.getSelectedTab() == 1) {
            this.addSkinsFromList(CustomSkinManager.getAllMinecraftCapes());
         } else if (tabsWidget.getSelectedTab() == 2) {
            this.addSkinsFromList(CustomSkinManager.getAllLunarCapes());
         }

      });
      this.addRenderableNoScissorWidget(this.filter);
      this.addRenderableNoScissorWidget(this.downloadCapeWidget);
      this.downloadCapeWidget.visible = false;
      this.addRenderableNoScissorWidget(ModButton.modBuilder(Component.literal("<"), (button) -> {
         this.visible = false;
         ((NPCScreen)this.parent).displayWidget.visible = true;
      }).pos(this.getX() + 5, this.getY() + 5).width(20).build());
   }

   public void addSkinsFromList(Map<ByteBuffer, CustomSkinTexture> list) {
      ByteBuffer buffer = NPCScreen.getNpcData().getCachedCapeData();
      AtomicInteger x = new AtomicInteger();
      AtomicInteger y = new AtomicInteger();
      BodyPartTransforms blah = (BodyPartTransforms)NPCScreen.getNpcData().getBodyPartTransforms().get("cape");
      BodyPartTransforms test = new BodyPartTransforms("cape", 0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D);
      double yrot = NPCScreen.getNpcData().getyRot();
      boolean hasCape = NPCScreen.getNpcData().hasCape();
      list.forEach((cape, texture) -> {
         String name = texture.getLocation().getPath().replace("textures/generated/", "");
         if (this.filter == null || this.filter.getValue().isEmpty() || name.toLowerCase().contains(this.filter.getValue().toLowerCase())) {
            EntityDisplayWidget<?> edwidget = new EntityDisplayWidget<>(this.getX() + 2 + x.get(), this.getY() + 62 + y.get(), (this.widgetWidth - 4) / 3, 60, this.parent.entity, (entity) -> {
               entity.getNpcData().setHasCape(true);
               entity.getNpcData().setCachedCapeData(cape);
               entity.getNpcData().getBodyPartTransforms().put("cape", test);
               entity.getNpcData().setyRot(180.0D);
            }, (entity) -> {
               entity.getNpcData().setHasCape(hasCape);
               entity.getNpcData().setCachedCapeData(buffer);
               entity.getNpcData().setyRot(yrot);
               if (blah != null) {
                  entity.getNpcData().getBodyPartTransforms().put("cape", blah);
               }

            }, (widget) -> {
               NPCScreen.getNpcData().setCachedCapeData(cape);
               NPCScreen.getNpcData().setHasCape(true);
               this.visible = false;
               ((NPCScreen)this.parent).displayWidget.visible = true;
            }, 0.5F);
            edwidget.setTooltip(Tooltip.create(Component.literal(name)));
            this.addRenderableWidget(edwidget);
            if (x.get() >= this.widgetWidth - 1 - (this.widgetWidth - 1) / 3) {
               x.set(0);
               y.set(y.get() + 60);
            } else {
               x.set(x.get() + (this.widgetWidth - 1) / 3);
            }

         }
      });
   }

   public int getScissorsTopYOffset() {
      return 61;
   }

   protected void renderBackground(GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick) {
   }

   protected void renderForeground(GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick) {
   }

   public void renderAfterScissor(GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick) {
      NPCScreen.drawBorder(pGuiGraphics, this.getX(), this.getY() + 30, this.widgetWidth + 3, 13, -1, 1);
      super.renderAfterScissor(pGuiGraphics, pMouseX, pMouseY, pPartialTick);
      pGuiGraphics.pose().pushPose();
      pGuiGraphics.pose().scale(2.0F, 2.0F, 2.0F);
      pGuiGraphics.drawString(Minecraft.getInstance().font, "Capes", Mth.floor((double)(this.getX() + 30) * 0.5D), Mth.floor((double)(this.getY() + 8) * 0.5D), -1);
      pGuiGraphics.pose().popPose();
   }
}