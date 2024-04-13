package com.nyfaria.newnpcmod.platform;

import com.nyfaria.newnpcmod.api.NPCData;
import com.nyfaria.newnpcmod.platform.services.IPlatformHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;

public class FabricPlatformHelper implements IPlatformHelper {

    @Override
    public String getPlatformName() {
        return "Fabric";
    }

    @Override
    public boolean isModLoaded(String modId) {

        return FabricLoader.getInstance().isModLoaded(modId);
    }

    @Override
    public boolean isDevelopmentEnvironment() {

        return FabricLoader.getInstance().isDevelopmentEnvironment();
    }

    @Override
    public void maniluplateModel(EntityModel<?> model, NPCData data) {

    }

    @Override
    public EntityRenderer<?> getEntityRenderer(EntityType<?> entityType) {
        return null;
    }
}
