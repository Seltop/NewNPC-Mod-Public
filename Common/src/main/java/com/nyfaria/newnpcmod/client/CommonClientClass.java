package com.nyfaria.newnpcmod.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
import com.nyfaria.newnpcmod.CommonClass;
import com.nyfaria.newnpcmod.api.EntityData;
import com.nyfaria.newnpcmod.api.NPCData;
import com.nyfaria.newnpcmod.init.EntityDataInit;
import com.nyfaria.newnpcmod.network.packets.c2s.SetTPToPointC2S;
import com.nyfaria.newnpcmod.platform.Services;
import commonnetwork.api.Network;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import org.apache.commons.lang3.ArrayUtils;

import java.io.File;
import java.io.IOException;
import java.io.Writer;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

public class CommonClientClass {
    public static Object2ObjectMap<String,NPCData> DATA_STORE = new Object2ObjectOpenHashMap<>();
    public static Int2ObjectMap<NPCData> EXISTING_NPCS = new Int2ObjectOpenHashMap<>();
    public static KeyMapping SET_POINT = new KeyMapping("key.newnpcmod.setpoint", InputConstants.KEY_F6, "key.categories.newnpcmod");
    public static KeyMapping TP_TO_POINT = new KeyMapping("key.newnpcmod.tp_to_point", InputConstants.KEY_F6, "key.categories.newnpcmod");

    public static void keyBindInit(){
        Minecraft.getInstance().options.keyMappings = ArrayUtils.add(Minecraft.getInstance().options.keyMappings, SET_POINT);
        Minecraft.getInstance().options.keyMappings = ArrayUtils.add(Minecraft.getInstance().options.keyMappings, TP_TO_POINT);
    }

    public static void keyBindEvent() {
        while (SET_POINT.consumeClick()) {
            Network.getNetworkHandler().sendToServer(new SetTPToPointC2S());
        }
        while (TP_TO_POINT.consumeClick()) {
            Network.getNetworkHandler().sendToServer(new SetTPToPointC2S());
        }
    }
    public static void runTimeDataGen() throws IOException {
        for (Map.Entry<ResourceKey<EntityType<?>>, EntityType<?>> resourceKeyEntityTypeEntry : BuiltInRegistries.ENTITY_TYPE.entrySet()) {
            EntityRenderer<?> entityRenderer = Services.PLATFORM.getEntityRenderer(resourceKeyEntityTypeEntry.getValue());
            if(entityRenderer instanceof LivingEntityRenderer<?,?> livingEntityRenderer) {
                ResourceLocation entityLocation = BuiltInRegistries.ENTITY_TYPE.getKey(resourceKeyEntityTypeEntry.getValue());
                List<String> modelParts = new ArrayList<>();
                EntityModel model = livingEntityRenderer.getModel();
                Field[] fields = model.getClass().getDeclaredFields();
                Field[] parentFields = model.getClass().getSuperclass().getDeclaredFields();
                Arrays.stream(fields).filter(field->{
                    Class typeClazz = field.getType();
                    return typeClazz == ModelPart.class;
                }).map(field->field.getName()).forEach(modelParts::add);
                Arrays.stream(parentFields).filter(field->{
                    Class typeClazz = field.getType();
                    return typeClazz == ModelPart.class;
                }).map(Field::getName).forEach(modelParts::add);
                if(model instanceof PlayerModel){
                    modelParts.add("cloak");
                }
                EntityData data = new EntityData(resourceKeyEntityTypeEntry.getValue(), false, modelParts);
                DataResult<JsonElement> json = JsonOps.INSTANCE.withEncoder(EntityData.CODEC).apply(data);
                Path newpath = Minecraft.getInstance().getResourcePackDirectory().resolve("/data/minecraft/newnpcmod/entity_data/"+entityLocation.getPath()+".json");
                newpath.toFile().getParentFile().mkdirs();
                newpath.toFile().createNewFile();
                try (Writer writer = Files.newBufferedWriter(newpath, StandardCharsets.UTF_8)) {
                    Gson gson = new GsonBuilder().setPrettyPrinting().create();
                    gson.toJson(json.get(), writer);
                } catch (IOException ignored) {
                    System.out.println("Failed to write data for "+entityLocation.getPath());
                    System.out.println(ignored.getMessage());
                }
            }
        }
    }
}
