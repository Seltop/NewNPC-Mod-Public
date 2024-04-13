package com.nyfaria.newnpcmod.datagen;

import com.nyfaria.newnpcmod.Constants;
import com.nyfaria.newnpcmod.api.BodyPart;
import com.nyfaria.newnpcmod.api.EntityData;
import com.nyfaria.newnpcmod.init.EntityDataInit;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.data.PackOutput;
import net.minecraft.data.worldgen.BootstapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.common.data.DatapackBuiltinEntriesProvider;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

public class ModDataPackProvider extends DatapackBuiltinEntriesProvider {
    public static final ResourceKey<EntityData> ENTITY_DATA_RESOURCE_KEY = ResourceKey.create(EntityDataInit.ENTITY_DATA_REGISTRY.key(), new ResourceLocation(Constants.MODID,"entity_data"));

    public ModDataPackProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, createBuilder(),Set.of(Constants.MODID,"minecraft"));
    }

    public static RegistrySetBuilder createBuilder() {
        RegistrySetBuilder builder = new RegistrySetBuilder();
        EntityDataInit.ENTITY_DATA_REGISTRY.addToSet(builder);
        return builder;
    }
}
