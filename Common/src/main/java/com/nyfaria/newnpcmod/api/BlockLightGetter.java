package com.nyfaria.newnpcmod.api;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;

public interface BlockLightGetter<T extends Entity> {
    int getLightValue(T entity, BlockPos pos);
}
