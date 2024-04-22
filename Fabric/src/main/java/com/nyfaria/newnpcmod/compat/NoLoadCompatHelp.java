package com.nyfaria.newnpcmod.compat;

import com.nyfaria.newnpcmod.client.renderers.entity.CustomPlayerRenderer;
import com.nyfaria.newnpcmod.mixin.CustomPlayerRendererMixin;
import net.minecraft.client.renderer.entity.layers.RenderLayer;

public class NoLoadCompatHelp {
    public static RenderLayer addLayer(CustomPlayerRenderer customPlayerRenderer) {
        return new CustomLayerFeatureRenderer(customPlayerRenderer);
    }
}
