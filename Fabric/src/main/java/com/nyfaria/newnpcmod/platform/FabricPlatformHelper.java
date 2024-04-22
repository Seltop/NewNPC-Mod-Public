package com.nyfaria.newnpcmod.platform;

import com.nyfaria.newnpcmod.api.NPCData;
import com.nyfaria.newnpcmod.platform.services.IPlatformHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.MappingResolver;
import net.fabricmc.loader.impl.LazyMappingResolver;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;

import java.util.List;
import java.util.Map;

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
        Map<EntityType<?>, EntityRenderer<?>> renderers = Minecraft.getInstance().getEntityRenderDispatcher().renderers;
        return renderers.get(entityType);
    }

    @Override
    public String getObfuscatedName(String name, String fieldName) {
        String split = name.split(" ")[3];
        String classLocation = split.replace("."+fieldName,"");
        MappingResolver mappingResolver = FabricLoader.getInstance().getMappingResolver();
        if(mappingResolver instanceof LazyMappingResolver lmr){

        }
        List<String> nameSpaces = mappingResolver.getNamespaces().stream().toList();
        String mappedFieldName = mappingResolver.mapFieldName("intermediary", classLocation, fieldName, "Lnet/minecraft/class_630;");
        return mappedFieldName;
    }
}
