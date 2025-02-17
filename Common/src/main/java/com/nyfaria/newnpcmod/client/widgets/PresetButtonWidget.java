package com.nyfaria.newnpcmod.client.widgets;

import com.nyfaria.newnpcmod.api.NPCData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;

public class PresetButtonWidget<T extends LivingEntity> extends AbstractButton {
   private T entity;
   private PresetButtonWidget.OnPress onPress;
   private NPCData npcData;

   public PresetButtonWidget(Component value, int x, int y, int width, int height, T entity, PresetButtonWidget.OnPress onPress, NPCData npcData) {
      super(x, y, width, height, value);
      this.entity = entity;
      this.onPress = onPress;
      this.npcData = npcData;
   }

   public void onPress() {
      this.onPress.onPress(this);
   }

   protected void renderWidget(GuiGraphics guiGraphics, int i, int i1, float v) {
      if (this.isHovered()) {
         guiGraphics.fill(this.getX(), this.getY(), this.getX() + this.width, this.getY() + this.height, -1);
      }

      guiGraphics.fill(this.getX() + 1, this.getY() + 1, this.getX() + this.width - 1, this.getY() + this.height - 1, -16777216);
      ResourceLocation loc = BuiltInRegistries.ENTITY_TYPE.getKey(this.npcData.getEntityType());
      String var10004 = loc.getNamespace();
      guiGraphics.blit(new ResourceLocation("newnpcmod", "textures/gui/entityicon/" + var10004 + "/" + loc.getPath() + ".png"), this.getX() + 1, this.getY() + 1, 0.0F, 0.0F, 9, 9, 9, 9);
      guiGraphics.drawString(Minecraft.getInstance().font, this.getMessage(), this.getX() + 13, this.getY() + 2, 16777215);
   }

   protected void updateWidgetNarration(NarrationElementOutput narrationElementOutput) {
   }

   public interface OnPress {
      void onPress(PresetButtonWidget var1);
   }
}