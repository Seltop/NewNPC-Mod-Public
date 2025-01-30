package com.nyfaria.newnpcmod.mixin;

import net.irisshaders.iris.pathways.HorizonRenderer;
import net.minecraft.client.renderer.ShaderInstance;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = HorizonRenderer.class, priority = 1)
public class ChromaColorSkyLevelRendererMixin {

    @Inject(method = "renderHorizon", at = @At(value = "HEAD"),  cancellable = true, remap = false)
    public void renderSky(Matrix4f modelView, Matrix4f projection, ShaderInstance shader, CallbackInfo ci){
//        ci.cancel();
    }

}
