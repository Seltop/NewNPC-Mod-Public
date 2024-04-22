package com.nyfaria.newnpcmod.mixin;

import com.nyfaria.newnpcmod.api.BlockLightGetter;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(EntityRenderer.class)
public abstract class EntityRendererMixin<T extends Entity> implements BlockLightGetter<T> {

    @Shadow protected abstract int getBlockLightLevel(T entity, BlockPos pos);

    @Override
    public int getLightValue(T entity, BlockPos pos) {
        return getBlockLightLevel(entity, pos);
    }
}
