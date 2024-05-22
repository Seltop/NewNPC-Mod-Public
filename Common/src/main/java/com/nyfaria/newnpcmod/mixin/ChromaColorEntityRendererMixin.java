package com.nyfaria.newnpcmod.mixin;

import com.nyfaria.newnpcmod.client.screenshot.ScreenShotManager;
import com.nyfaria.newnpcmod.entity.NPCEntity;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRenderDispatcher.class)
public class ChromaColorEntityRendererMixin<E extends Entity> {
    @Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
    private void shouldRender(E pEntity, Frustum pFrustum, double pCamX, double pCamY, double pCamZ, CallbackInfoReturnable<Boolean> ci) {
        if (!ScreenShotManager.IS_RENDERING_ENTITIES && pEntity instanceof NPCEntity) {
            //Hide Custom NPCS
            ci.setReturnValue(false);
        }
        if(ScreenShotManager.CURRENT_NPC != null && pEntity != ScreenShotManager.CURRENT_NPC){
            ci.setReturnValue(false);
        }

        if (ScreenShotManager.SCREENSHOTTING
                && ScreenShotManager.IS_RENDERING_ENTITIES && !(pEntity instanceof NPCEntity)) {
            //When rendering NPCs, don't render other entities
            ci.setReturnValue(false);
        }
    }
}