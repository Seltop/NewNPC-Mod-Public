package com.nyfaria.newnpcmod.mixin;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.vertex.PoseStack;
import com.nyfaria.newnpcmod.client.screenshot.ScreenShotManager;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.awt.*;

@Mixin(LevelRenderer.class)
public class LevelRendererMixin {
    @Inject(method ="renderLevel", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/profiling/ProfilerFiller;popPush(Ljava/lang/String;)V", ordinal = 11))
    public void renderLevelMixin(PoseStack $$0, float $$1, long $$2, boolean $$3, Camera $$4, GameRenderer $$5, LightTexture $$6, Matrix4f $$7, CallbackInfo ci) {
        if (!ScreenShotManager.IS_RENDERING_SKY) {
            Color color = ScreenShotManager.SKY_COLOR;
            GlStateManager._clearColor(color.getRed() / 255f, color.getGreen() / 255f, color.getBlue() / 255f, 1f);
            GlStateManager._clear(GL11.GL_COLOR_BUFFER_BIT, false);
        }
    }
}
