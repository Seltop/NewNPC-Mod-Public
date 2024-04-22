package com.nyfaria.newnpcmod.api;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;

import java.util.List;
import java.util.Map;

public record EntityData(EntityType<?> type, Boolean isGLIB, Map<String,String> bodyPartNames) {
    public static Codec<EntityData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            BuiltInRegistries.ENTITY_TYPE.byNameCodec().fieldOf("type").forGetter(EntityData::type),
            Codec.BOOL.fieldOf("isGLIB").forGetter(EntityData::isGLIB),
            Codec.unboundedMap(Codec.STRING, Codec.STRING).fieldOf("bodyPartNames").forGetter(EntityData::bodyPartNames)
    ).apply(instance, EntityData::new));

    public Codec<EntityData> codec(){
        return CODEC;
    }

}
