package com.nyfaria.newnpcmod.mixin;

import com.mojang.blaze3d.platform.GlStateManager;
import com.nyfaria.newnpcmod.client.screenshot.ScreenShotManager;
import net.minecraft.client.renderer.FogRenderer;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.awt.*;

@Mixin(FogRenderer.class)
public class ChromaFogRendererMixin {
    @Inject(method = "setupFog", at = @At("HEAD"), cancellable = true)
    private static void fog(CallbackInfo ci) {
        if (!ScreenShotManager.IS_RENDERING_SKY) {
            Color color = ScreenShotManager.SKY_COLOR;
            GlStateManager._clearColor(color.getRed() / 255f, color.getGreen() / 255f, color.getBlue() / 255f, 1f);
            GlStateManager._clear(GL11.GL_COLOR_BUFFER_BIT, false);
            ci.cancel();
        }
    }

    @Inject(method = "levelFogColor", at = @At("HEAD"), cancellable = true)
    private static void levelFogColor(CallbackInfo ci) {
        if (!ScreenShotManager.IS_RENDERING_SKY) {
            Color color = ScreenShotManager.SKY_COLOR;
            GlStateManager._clearColor(color.getRed() / 255f, color.getGreen() / 255f, color.getBlue() / 255f, 1f);
            GlStateManager._clear(GL11.GL_COLOR_BUFFER_BIT, false);
            ci.cancel();
        }
    }

}
