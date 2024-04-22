package com.nyfaria.newnpcmod.mixin;

import com.mojang.blaze3d.platform.NativeImage;
import com.nyfaria.newnpcmod.client.screenshot.CombineByMask;
import com.nyfaria.newnpcmod.client.screenshot.IrisAPIHelper;
import com.nyfaria.newnpcmod.client.screenshot.ScreenShotManager;
import com.nyfaria.newnpcmod.client.screenshot.ScreenshotFeatureHelper;
import marvin.image.MarvinImage;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ParticleStatus;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public class MinecraftMixin {

    @Inject(method = "tick", at = @At("TAIL"))
    private void onClientTick(CallbackInfo ci) {
        ScreenShotManager.TICKS++;
    }
    @Inject(method = "runTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/profiling/ProfilerFiller;popPush(Ljava/lang/String;)V", ordinal = 0))
    public void renderTickStart(CallbackInfo ci) {
        ScreenShotManager.onRenderTick();
    }
    @Inject(method = "runTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/profiling/ProfilerFiller;pop()V", ordinal = 4))
    public void renderTickEnd(CallbackInfo ci) {
        ScreenShotManager.onRenderTick();
    }
}
