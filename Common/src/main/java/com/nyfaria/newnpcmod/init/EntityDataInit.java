package com.nyfaria.newnpcmod.init;

import com.nyfaria.newnpcmod.Constants;
import com.nyfaria.newnpcmod.api.EntityData;
import com.nyfaria.newnpcmod.platform.Services;
import com.nyfaria.newnpcmod.registration.registries.DatapackRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.worldgen.BootstapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

public class EntityDataInit {
    public static DatapackRegistry<EntityData> ENTITY_DATA_REGISTRY = DatapackRegistry.<EntityData>builder(new ResourceLocation("newnpcmod:entity_data"))
            .withElementCodec(EntityData.CODEC)
            .withNetworkCodec(EntityData.CODEC)
            .withBootstrap(EntityDataInit::entityDataBootstrap)
            .build();

    public static void entityDataBootstrap(BootstapContext<EntityData> context) {
        context.register(Constants.PLAYER_ENTITY_DATA, new EntityData(EntityType.PLAYER, false, Map.of(
                "head","",
                "body","",
                "left_leg","",
                "right_leg","",
                "left_arm","",
                "right_arm","",
                "cape",""
        )));
//        context.register(Constants.PIG_ENTITY_DATA, new EntityData(EntityType.PIG, false, List.of(
//                "head",
//                "body",
//                "rightHindLeg",
//                "leftHindLeg",
//                "rightFrontLeg",
//                "leftFrontLeg"
//        )));
//        context.register(Constants.ENDER_DRAGON_ENTITY_DATA, new EntityData(EntityType.ENDER_DRAGON, false, List.of(
//                "head",
//                "neck",
//                "jaw",
//                "body",
//                "leftWing",
//                "leftWingTip",
//                "leftFrontLeg",
//                "leftFrontLegTip",
//                "leftFrontFoot",
//                "leftRearLeg",
//                "leftRearLegTip",
//                "leftRearFoot",
//                "rightWing",
//                "rightWingTip",
//                "rightFrontLeg",
//                "rightFrontLegTip",
//                "rightFronyFoot",
//                "rightRearLeg",
//                "rightRearLegTip",
//                "rightRearFoot"
//
//        )));

    }

    public static Registry<EntityData> getRegistry(RegistryAccess registryAccess) {
        return ENTITY_DATA_REGISTRY.get(registryAccess);
    }

    public static ResourceKey<EntityData> createKey(ResourceLocation name) {
        return ResourceKey.create(ENTITY_DATA_REGISTRY.key(), name);
    }

    public static void loadClass() {
    }
}
