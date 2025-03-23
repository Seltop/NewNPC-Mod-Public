package com.nyfaria.newnpcmod.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nyfaria.newnpcmod.client.screenshot.ScreenShotManager;
import net.minecraft.client.Camera;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ParticleEngine.class)
public class ParticleEngineMixin {
	@Inject(method = "render", at = @At("HEAD"), cancellable = true)
	public void npc$renderParticles(PoseStack pMatrixStack, MultiBufferSource.BufferSource pBuffer, LightTexture pLightTexture, Camera pActiveRenderInfo, float pPartialTicks, CallbackInfo ci) {
		if (ScreenShotManager.HIDE_PARTICLES) {
			ci.cancel();
		}
	}
}
