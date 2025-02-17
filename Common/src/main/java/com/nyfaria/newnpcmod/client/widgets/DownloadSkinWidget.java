package com.nyfaria.newnpcmod.client.widgets;

import com.nyfaria.newnpcmod.api.CustomSkinManager;
import com.nyfaria.newnpcmod.api.SkinDownloader;
import com.nyfaria.newnpcmod.client.screens.NPCScreen;
import com.nyfaria.newnpcmod.client.widgets.api.ParentWidget;
import com.nyfaria.newnpcmod.network.packets.c2s.SkinFromPlayerPacketC2S;
import commonnetwork.api.Network;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.regex.Pattern;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.EntityType;

public class DownloadSkinWidget extends ParentWidget<SkinWidget> {
   private ModEditBox name;
   private ModEditBox urlName;

   public DownloadSkinWidget(SkinWidget parent, int pX, int pY, int pWidth, int pHeight, Component pMessage) {
      super(parent, pX, pY, pWidth, pHeight, pMessage);
   }

   public void init(boolean rebuild) {
      if (rebuild) {
         this.clearWidgets();
      }

      Button yesButton = ModButton.modBuilder(Component.literal("Download"), this::yes).pos(this.getX() + 5, this.getY() + 55).size(80, 20).build();
      Button noButton = ModButton.modBuilder(Component.literal("Cancel"), this::no).pos(this.getX() + this.width - 85, this.getY() + 55).size(80, 20).build();
      this.name = new ModEditBox(Minecraft.getInstance().font, this.getX() + 5, this.getY() + 5, this.width - 10, 20, Component.empty());
      ModEditBox var10000 = this.name;
      MutableComponent var10001 = Component.literal("Texture Name");
      ChatFormatting var10002 = ChatFormatting.RED;
      var10000.setHint(var10001.withStyle(ChatFormatting.GRAY));
      this.name.setTooltip(Tooltip.create(Component.literal("Storage Name for the Texture, used for Searching")));
      this.urlName = new ModEditBox(Minecraft.getInstance().font, this.getX() + 5, this.getY() + 30, this.width - 10, 20, Component.empty());
      this.urlName.setMaxLength(1000);
      this.name.setFilter((s) -> {
         Pattern regex = Pattern.compile("[$&+,:;=\\\\?@#|/'<>.^*()%!-]");
         if (regex.matcher(s).find()) {
            this.name.setHint(Component.literal("Invalid Character").withStyle(ChatFormatting.RED));
            return false;
         } else {
            this.name.setHint(Component.literal("Storage Name for the Texture, used for Searching"));
            return true;
         }
      });
      String urlHint = this.parent.parent.entity.getNpcData().getEntityType() == EntityType.PLAYER ? "URL or Player Name" : "Enter URL";
      var10000 = this.urlName;
      var10001 = Component.literal(urlHint);
      var10000.setHint(var10001.withStyle(ChatFormatting.GRAY));
      String urlTooltip = ((NPCScreen) ((SkinWidget) this.parent).parent).entity.getType() == EntityType.PLAYER ? "URL or Player to download the Texture from" : "URL to download the Texture from";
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
               ByteBuffer buffer = SkinDownloader.getTextureBufferFromURL(this.urlName.getValue());
               if (((NPCScreen) ((SkinWidget) this.parent).parent).entity.getNpcData().getEntityType() == EntityType.PLAYER) {
                  if (CustomSkinManager.getOrCreateSkinTexture(this.name.getValue(), buffer) != null) {
                     NPCScreen.getNpcData().setCachedSkinData(buffer);
                     ((SkinWidget) this.parent).rebuildSkins();
                  }
               } else if (CustomSkinManager.getOrCreateEntitySkinTexture(((NPCScreen) ((SkinWidget) this.parent).parent).entity.getNpcData().getEntityType(), this.name.getValue(), buffer) != null) {
                  NPCScreen.getNpcData().setCachedSkinData(buffer);
                  ((SkinWidget) this.parent).rebuildSkins();
               }
            } catch (IOException var3) {
               throw new RuntimeException(var3);
            }
         } else if (!this.urlName.getValue().isEmpty()) {
            Network.getNetworkHandler().sendToServer(new SkinFromPlayerPacketC2S(this.name.getValue(), this.urlName.getValue(), false));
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