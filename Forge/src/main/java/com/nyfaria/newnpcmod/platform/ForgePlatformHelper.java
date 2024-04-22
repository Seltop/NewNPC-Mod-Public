package com.nyfaria.newnpcmod.platform;

import com.nyfaria.newnpcmod.api.NPCData;
import com.nyfaria.newnpcmod.platform.services.IPlatformHelper;
import cpw.mods.modlauncher.api.INameMappingService;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.loading.FMLLoader;
import net.minecraftforge.fml.loading.LoadingModList;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;

import java.util.List;
import java.util.Map;

public class ForgePlatformHelper implements IPlatformHelper {

    @Override
    public String getPlatformName() {

        return "Forge";
    }

    @Override
    public boolean isModLoaded(String modId) {

        return ModList.get().isLoaded(modId);
    }

    @Override
    public boolean isDevelopmentEnvironment() {

        return !FMLLoader.isProduction();
    }

    @Override
    public void maniluplateModel(EntityModel<?> model, NPCData data) {

    }



    @Override
    public EntityRenderer<?> getEntityRenderer(EntityType<?> entityType) {
        Map<EntityType<?>, EntityRenderer<?>> renderers = Minecraft.getInstance().getEntityRenderDispatcher().renderers;
        return renderers.get(entityType);
    }

    @Override
    public String getObfuscatedName(String name, String blah) {
        return ObfuscationReflectionHelper.remapName(INameMappingService.Domain.FIELD,name.replace("private final net.minecraft.client.model.geom.ModelPart","").replace(" ",""));
    }
}