package com.nyfaria.newnpcmod.client.widgets;

import com.nyfaria.newnpcmod.api.CustomSkinManager;
import com.nyfaria.newnpcmod.api.SkinDownloader;
import com.nyfaria.newnpcmod.client.screens.NPCScreen;
import com.nyfaria.newnpcmod.client.widgets.api.ParentWidget;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.regex.Pattern;

public class DownloadCapeWidget extends ParentWidget<CapeWidget> {
   private ModEditBox name;
   private ModEditBox urlName;

   public DownloadCapeWidget(CapeWidget parent, int pX, int pY, int pWidth, int pHeight, Component pMessage) {
      super(parent, pX, pY, pWidth, pHeight, pMessage);
   }

   public void init(boolean rebuild) {
      if (rebuild) {
         this.clearWidgets();
      }

      Button yesButton = ModButton.modBuilder(Component.literal("Download"), this::yes).pos(this.getX() + 5, this.getY() + 55).size(80, 20).build();
      Button noButton = ModButton.modBuilder(Component.literal("Cancel"), this::no).pos(this.getX() + this.width - 85, this.getY() + 55).size(80, 20).build();
      this.name = new ModEditBox(Minecraft.getInstance().font, this.getX() + 5, this.getY() + 5, this.width - 10, 20, Component.empty());
      this.name.setHint(Component.literal("Texture Name").withStyle(ChatFormatting.GRAY));
      this.name.setTooltip(Tooltip.create(Component.literal("Storage Name for the Texture, used for Searching")));
      this.urlName = new ModEditBox(Minecraft.getInstance().font, this.getX() + 5, this.getY() + 30, this.width - 10, 20, Component.empty());
      this.urlName.setMaxLength(1000);
      this.name.setFilter((s) -> {
         Pattern regex = Pattern.compile("[$&+,:;=\\\\?@#|/'<>.^*()%!-]");
         if (regex.matcher(s).find()) {
            this.name.setError(true);
            this.name.setTooltip(Tooltip.create(Component.literal("Invalid Character").withStyle(ChatFormatting.RED)));
            return false;
         } else {
            this.name.setTooltip(Tooltip.create(Component.literal("Storage Name for the Texture, used for Searching")));
            return true;
         }
      });
      String urlHint = "Enter URL";
      this.urlName.setHint(Component.literal(urlHint).withStyle(ChatFormatting.GRAY));
      String urlTooltip = "URL to download the Texture from";
      this.urlName.setTooltip(Tooltip.create(Component.literal(urlTooltip)));
      this.addRenderableWidget(this.name);
      this.addRenderableWidget(this.urlName);
      this.addRenderableWidget(yesButton);
      this.addRenderableWidget(noButton);
   }

   public void yes(Button button) {
      if (this.urlName.getValue().isEmpty()) {
         this.name.setError(true);
      } else if (this.name.getValue().isEmpty()) {
         this.urlName.setError(true);
      } else {
         if (this.urlName.getValue().contains("http")) {
            try {
               String url = this.urlName.getValue().contains("needcoolershoes") ? CustomSkinManager.getNeedsCoolerShoesLink(this.urlName.getValue()) : this.urlName.getValue();
               ByteBuffer buffer = SkinDownloader.getTextureBufferFromURL(url);
               if (CustomSkinManager.getOrCreateCapeTexture(this.name.getValue(), buffer) != null) {
                  NPCScreen.getNpcData().setCachedCapeData(buffer);
                  NPCScreen.getNpcData().setHasCape(true);
                  this.visible = false;
                  ((CapeWidget)this.parent).visible = false;
                  ((NPCScreen)((CapeWidget)this.parent).parent).displayWidget.visible = true;
               }
            } catch (IOException var4) {
               throw new RuntimeException(var4);
            }
         }

      }
   }

   public void no(Button button) {
      this.visible = false;
   }

   protected void renderBackground(GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick) {
      pGuiGraphics.fill(this.getX(), this.getY(), this.getX() + this.width, this.getY() + this.height, -1);
      pGuiGraphics.fill(this.getX() + 1, this.getY() + 1, this.getX() + this.width - 1, this.getY() + this.height - 1, -16777216);
   }

   protected void renderForeground(GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick) {
   }
}