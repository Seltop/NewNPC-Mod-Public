package com.nyfaria.newnpcmod.mixin;

import com.nyfaria.newnpcmod.client.screenshot.ScreenShotManager;
import net.minecraft.client.renderer.chunk.ChunkRenderDispatcher;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.concurrent.atomic.AtomicReference;

@Mixin(ChunkRenderDispatcher.RenderChunk.class)
public abstract class ChromaColorBlockRendererMixin {
    @Shadow @Final public AtomicReference<ChunkRenderDispatcher.CompiledChunk> compiled;

    @Inject(method = "getCompiledChunk", at = @At("HEAD"), cancellable = true)
    private void getCompiledChunk(CallbackInfoReturnable<ChunkRenderDispatcher.CompiledChunk> ci) {
        if (!ScreenShotManager.IS_RENDERING_BLOCKS) {
            ChunkRenderDispatcher.CompiledChunk compiledChunk = new ChunkRenderDispatcher.CompiledChunk();
            ci.setReturnValue(compiledChunk);
        } else {
            ci.setReturnValue(compiled.get());
        }
    }
}
