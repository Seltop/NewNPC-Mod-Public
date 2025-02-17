package com.nyfaria.newnpcmod.client.widgets;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

public class ModButton extends Button {
   public static final ResourceLocation WIDGETS_LOCATION = new ResourceLocation("newnpcmod", "textures/gui/widgets.png");

   protected ModButton(int pX, int pY, int pWidth, int pHeight, Component pMessage, Button.OnPress pOnPress, Button.CreateNarration pCreateNarration) {
      super(pX, pY, pWidth, pHeight, pMessage, pOnPress, pCreateNarration);
   }

   public static ModButton.Builder modBuilder(Component pMessage, Button.OnPress pOnPress) {
      return new ModButton.Builder(pMessage, pOnPress);
   }

   @Override
   protected void renderWidget(GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick) {
      Minecraft minecraft = Minecraft.getInstance();
      pGuiGraphics.setColor(1.0F, 1.0F, 1.0F, this.alpha);
      RenderSystem.enableBlend();
      RenderSystem.enableDepthTest();
      pGuiGraphics.blitNineSliced(WIDGETS_LOCATION, this.getX(), this.getY(), this.getWidth(), this.getHeight(), 20, 4, 200, 20, 0, this.getTextureY());
      pGuiGraphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
      int i = this.active ? 16777215 : 10526880;
      this.renderString(pGuiGraphics, minecraft.font, i | Mth.ceil(this.alpha * 255.0F) << 24);
   }

   private int getTextureY() {
      int i = 1;
      if (!this.active) {
         i = 0;
      } else if (this.isHoveredOrFocused()) {
         i = 2;
      }

      return 46 + i * 20;
   }

   public static class Builder {
      private final Component message;
      private final Button.OnPress onPress;
      @Nullable
      private Tooltip tooltip;
      private int x;
      private int y;
      private int width = 150;
      private int height = 20;
      private Button.CreateNarration createNarration;

      public Builder(Component pMessage, Button.OnPress pOnPress) {
         this.createNarration = ModButton.DEFAULT_NARRATION;
         this.message = pMessage;
         this.onPress = pOnPress;
      }

      public ModButton.Builder pos(int pX, int pY) {
         this.x = pX;
         this.y = pY;
         return this;
      }

      public ModButton.Builder width(int pWidth) {
         this.width = pWidth;
         return this;
      }

      public ModButton.Builder size(int pWidth, int pHeight) {
         this.width = pWidth;
         this.height = pHeight;
         return this;
      }

      public ModButton.Builder bounds(int pX, int pY, int pWidth, int pHeight) {
         return this.pos(pX, pY).size(pWidth, pHeight);
      }

      public ModButton.Builder tooltip(@Nullable Tooltip pTooltip) {
         this.tooltip = pTooltip;
         return this;
      }

      public ModButton.Builder createNarration(Button.CreateNarration pCreateNarration) {
         this.createNarration = pCreateNarration;
         return this;
      }

      public ModButton build() {
         ModButton button = new ModButton(this.x, this.y, this.width, this.height, this.message, this.onPress, this.createNarration);
         button.setTooltip(this.tooltip);
         return button;
      }
   }
}