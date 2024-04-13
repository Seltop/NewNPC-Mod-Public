package com.nyfaria.newnpcmod.client.models;

import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.LivingEntity;

public class CustomPlayerModel<T extends LivingEntity> extends PlayerModel<T> {
    public CustomPlayerModel(ModelPart $$0, boolean $$1) {
        super($$0, $$1);
    }

    @Override
    public void setupAnim(T $$0, float $$1, float $$2, float $$3, float $$4, float $$5) {

    }

}
