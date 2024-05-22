package com.nyfaria.newnpcmod.mixin;

import com.nyfaria.newnpcmod.client.screenshot.ScreenShotManager;
import net.minecraft.client.renderer.LevelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public class ChromaLiquidBlockRendererMixin {
    @Inject(method = "renderChunkLayer", at = @At("HEAD"), cancellable = true)
    private void getBlockState(CallbackInfo ci) {
        if (ScreenShotManager.SCREENSHOTTING && ScreenShotManager.IS_RENDERING_ENTITIES) {
            ci.cancel();
        }

    }
}
