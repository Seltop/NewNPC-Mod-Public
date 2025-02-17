package com.nyfaria.newnpcmod.client.screens;

import com.nyfaria.newnpcmod.client.screenshot.IrisAPIHelper;
import com.nyfaria.newnpcmod.client.screenshot.ScreenShotManager;
import com.nyfaria.newnpcmod.client.widgets.ModButton;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class ScreenShotScreen extends Screen {
   public ScreenShotScreen() {
      super(Component.empty());
   }

   @Override
   protected void init() {
      super.init();
      int centerX = this.width / 2;
      int centerY = this.height / 2;
      this.addRenderableWidget(ModButton.modBuilder(Component.literal("1"), (button) -> {
         ScreenShotManager.RENDER_QUALITY = 1;
      }).width(38).pos(centerX - 76, this.height - 73).build());
      this.addRenderableWidget(ModButton.modBuilder(Component.literal("2"), (button) -> {
         ScreenShotManager.RENDER_QUALITY = 2;
      }).width(38).pos(centerX - 38, this.height - 73).build());
      this.addRenderableWidget(ModButton.modBuilder(Component.literal("3"), (button) -> {
         ScreenShotManager.RENDER_QUALITY = 3;
      }).width(38).pos(centerX, this.height - 73).build());
      this.addRenderableWidget(ModButton.modBuilder(Component.literal("4"), (button) -> {
         ScreenShotManager.RENDER_QUALITY = 4;
      }).width(38).pos(centerX + 38, this.height - 73).build());
      this.addRenderableWidget(ModButton.modBuilder(Component.literal("Take ScreenShot"), this::export).width(152).pos(centerX - 76, this.height - 50).build());
   }

   @Override
   public void renderBackground(GuiGraphics guiGraphics) {
      int centerX = this.width / 2;
      NPCScreen.drawBorder(guiGraphics, centerX - 88, this.height - 73 - 14, 176, 63, -1, 1);
      guiGraphics.fill(centerX - 87, this.height, 73 - 13, centerX + 87, this.height - 73 - 11 + 59, -822083584);
      guiGraphics.drawCenteredString(this.font, "Resolution", centerX, this.height - 82, -1);
   }

   @Override
   public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
      this.renderBackground(graphics);
      super.render(graphics, mouseX, mouseY, delta);
   }

   private void export(Button button) {
      ScreenShotManager.RENDER_METHOD = 1;
      ScreenShotManager.IS_RENDERING_ENTITIES = true;
      ScreenShotManager.IS_RENDERING_BLOCKS = true;
      ScreenShotManager.IS_RENDERING_SKY = true;
      if (IrisAPIHelper.areShadersEnabled()) {
         ScreenShotManager.IRIS_SHADERS_WERE_ENABLED = true;
         ScreenShotManager.RENDER_QUALITY = 1;
      } else if (ScreenShotManager.IRIS_SHADERS_WERE_ENABLED) {
         IrisAPIHelper.setShadersEnabledAndApply(true);
         ScreenShotManager.IRIS_SHADERS_WERE_ENABLED = false;
      }

      ScreenShotManager.SCREENSHOT_BEGIN_TICK = ScreenShotManager.TICKS;
      ScreenShotManager.SCREENSHOTTING = true;
   }
}