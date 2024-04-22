package com.nyfaria.newnpcmod.mixin;

import com.nyfaria.newnpcmod.client.models.CustomPlayerModel;
import com.nyfaria.newnpcmod.client.renderers.entity.CustomPlayerRenderer;
import com.nyfaria.newnpcmod.compat.CustomLayerFeatureRenderer;
import com.nyfaria.newnpcmod.compat.NoLoadCompatHelp;
import com.nyfaria.newnpcmod.entity.NPCEntity;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CustomPlayerRenderer.class)
public abstract class CustomPlayerRendererMixin extends LivingEntityRenderer<NPCEntity, CustomPlayerModel<NPCEntity>> {

    public CustomPlayerRendererMixin(EntityRendererProvider.Context context, CustomPlayerModel<NPCEntity> entityModel, float f) {
        super(context, entityModel, f);
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void onInit(CallbackInfo ci) {
        if(FabricLoader.getInstance().isModLoaded("skinlayers3d")) {
            addLayer(NoLoadCompatHelp.addLayer((CustomPlayerRenderer) (Object) this));
        }
    }
}
