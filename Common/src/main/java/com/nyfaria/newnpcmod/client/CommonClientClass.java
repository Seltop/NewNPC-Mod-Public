package com.nyfaria.newnpcmod.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.serialization.JsonOps;
import com.nyfaria.newnpcmod.api.EntityData;
import com.nyfaria.newnpcmod.api.NPCData;
import com.nyfaria.newnpcmod.client.screens.NPCFinderScreen;
import com.nyfaria.newnpcmod.client.screens.NPCScreen;
import com.nyfaria.newnpcmod.client.screens.PresetSaveScreen;
import com.nyfaria.newnpcmod.client.screens.PresetScreen;
import com.nyfaria.newnpcmod.client.screens.ScreenShotScreen;
import com.nyfaria.newnpcmod.entity.NPCEntity;
import com.nyfaria.newnpcmod.network.packets.c2s.SetTPToPointC2S;
import com.nyfaria.newnpcmod.network.packets.c2s.TPToPointC2S;
import com.nyfaria.newnpcmod.platform.Services;
import commonnetwork.api.Network;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.apache.commons.lang3.ArrayUtils;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Map;
import java.util.Optional;

public class CommonClientClass {
    public static Object2ObjectMap<String,NPCData> PREMADE_DATA_STORE = new Object2ObjectOpenHashMap<>();
    public static Int2ObjectMap<NPCData> EXISTING_NPCS = new Int2ObjectOpenHashMap<>();
    public static KeyMapping SET_POINT = new KeyMapping("key.newnpcmod.setpoint", InputConstants.KEY_F6, "key.categories.newnpcmod");
    public static KeyMapping TP_TO_POINT = new KeyMapping("key.newnpcmod.tp_to_point", InputConstants.KEY_F6, "key.categories.newnpcmod");
    public static KeyMapping SCREEN_SHOT_SCREEN = new KeyMapping("key.newnpcmod.screen_shot", InputConstants.KEY_F7, "key.categories.newnpcmod");

    public static void keyBindInit(){
        Minecraft.getInstance().options.keyMappings = ArrayUtils.add(Minecraft.getInstance().options.keyMappings, SET_POINT);
        Minecraft.getInstance().options.keyMappings = ArrayUtils.add(Minecraft.getInstance().options.keyMappings, TP_TO_POINT);
        Minecraft.getInstance().options.keyMappings = ArrayUtils.add(Minecraft.getInstance().options.keyMappings, SCREEN_SHOT_SCREEN);
    }

    public static void clearNpcs() {
        PREMADE_DATA_STORE.clear();
        EXISTING_NPCS.clear();
    }

    public static void keyBindEvent() {
        while (SET_POINT.consumeClick()) {
            Network.getNetworkHandler().sendToServer(new SetTPToPointC2S());
        }
        while (TP_TO_POINT.consumeClick()) {
            Network.getNetworkHandler().sendToServer(new TPToPointC2S());
        }
        while (SCREEN_SHOT_SCREEN.consumeClick()) {
            Minecraft.getInstance().setScreen(new ScreenShotScreen());
        }
    }
    public static void runTimeDataFix() throws IOException {
        for (Map.Entry<ResourceKey<EntityType<?>>, EntityType<?>> resourceKeyEntityTypeEntry : BuiltInRegistries.ENTITY_TYPE.entrySet()) {
            ResourceLocation entityLocation = BuiltInRegistries.ENTITY_TYPE.getKey(resourceKeyEntityTypeEntry.getValue());
            Path newpath = Minecraft.getInstance().getResourcePackDirectory().resolve("D:/MinecraftModding/NewNPCMod/Forge/src/main/resources/data/minecraft/newnpcmod/entity_data/"+entityLocation.getPath()+".json");
            if(newpath.toFile().exists()){
                Gson gson = new Gson();
//                JsonReader reader = new JsonReader(Files.newBufferedReader(newpath));
                Reader reader = Files.newBufferedReader(newpath);
                JsonObject object = gson.fromJson(reader, JsonObject.class);
                EntityData data = EntityData.CODEC.parse(JsonOps.INSTANCE, object).getOrThrow(false, System.out::println);
                if(data != null){
                    Object2ObjectMap<String,String> modelParts = new Object2ObjectOpenHashMap<>();
                    data.bodyPartNames().forEach(
                            (key, value) -> {
                                modelParts.put(Services.PLATFORM.getObfuscatedName(key,key),key);
                            }
                    );
                    EntityData newData = new EntityData(resourceKeyEntityTypeEntry.getValue(), false, modelParts);
                    Optional<JsonElement> json = EntityData.CODEC.encodeStart(JsonOps.INSTANCE, newData).result();
                    try (Writer writer = Files.newBufferedWriter(newpath, StandardCharsets.UTF_8)) {
                        gson = new GsonBuilder().setPrettyPrinting().create();
                        gson.toJson(json.get(), writer);
                    } catch (IOException ignored) {
                        System.out.println("Failed to write data for "+entityLocation.getPath());
                        System.out.println(ignored.getMessage());
                    }
                }
            }

        }
    }
    public static void runTimeDataGen() throws IOException {
        for (Map.Entry<ResourceKey<EntityType<?>>, EntityType<?>> resourceKeyEntityTypeEntry : BuiltInRegistries.ENTITY_TYPE.entrySet()) {
            EntityRenderer<?> entityRenderer = Services.PLATFORM.getEntityRenderer(resourceKeyEntityTypeEntry.getValue());
            if(entityRenderer instanceof LivingEntityRenderer<?,?> livingEntityRenderer) {
                ResourceLocation entityLocation = BuiltInRegistries.ENTITY_TYPE.getKey(resourceKeyEntityTypeEntry.getValue());
                Object2ObjectMap<String,String> modelParts = new Object2ObjectOpenHashMap<>();
                EntityModel model = livingEntityRenderer.getModel();
                if(model!=null) {
                    Field[] fields = model.getClass().getDeclaredFields();
                    Field[] parentFields = model.getClass().getSuperclass().getDeclaredFields();
                    Field[] nextParentFields = model.getClass().getSuperclass().getSuperclass().getDeclaredFields();
                    Field[] nextNextParentFields = model.getClass().getSuperclass().getSuperclass().getSuperclass().getDeclaredFields();
                    Arrays.stream(fields).filter(field -> {
                        Class typeClazz = field.getType();
                        return typeClazz == ModelPart.class;
                    }).forEach(name -> {
                        modelParts.put(name.getName(), Services.PLATFORM.getObfuscatedName(name.toString(),""));
                    });
                    Arrays.stream(parentFields).filter(field -> {
                        Class typeClazz = field.getType();
                        return typeClazz == ModelPart.class;
                    }).forEach(name -> {
                        modelParts.put(name.getName(), Services.PLATFORM.getObfuscatedName(name.toString(),""));
                    });
                    Arrays.stream(nextParentFields).filter(field -> {
                        Class typeClazz = field.getType();
                        return typeClazz == ModelPart.class;
                    }).forEach(name -> {
                        modelParts.put(name.getName(), Services.PLATFORM.getObfuscatedName(name.toString(),""));
                    });
                    Arrays.stream(nextNextParentFields).filter(field -> {
                        Class typeClazz = field.getType();
                        return typeClazz == ModelPart.class;
                    }).forEach(name -> {
                        modelParts.put(name.getName(), Services.PLATFORM.getObfuscatedName(name.toString(),""));
                    });
                    EntityData data = new EntityData(resourceKeyEntityTypeEntry.getValue(), false, modelParts);
                    Optional<JsonElement> json = EntityData.CODEC.encodeStart(JsonOps.INSTANCE, data).result();
                    Path newpath = Minecraft.getInstance().getResourcePackDirectory().resolve("D:/MinecraftModding/NewNPCMod/Fabric/src/main/resources/data/minecraft/newnpcmod/entity_data/" + entityLocation.getPath() + ".json");
                    newpath.toFile().getParentFile().mkdirs();
                    newpath.toFile().createNewFile();
                    try (Writer writer = Files.newBufferedWriter(newpath, StandardCharsets.UTF_8)) {
                        Gson gson = new GsonBuilder().setPrettyPrinting().create();
                        gson.toJson(json.get(), writer);
                    } catch (IOException ignored) {
                        System.out.println("Failed to write data for " + entityLocation.getPath());
                        System.out.println(ignored.getMessage());
                    }
                }
            }
        }
    }
    public static void openNPCScreen(Vec3 position){
        Minecraft.getInstance().setScreen(new NPCScreen(position));
    }
    public static void openNPCScreen(Vec3 position, int id, NPCData data){
        NPCScreen.setNpcData(data.copy());
        Minecraft.getInstance().setScreen(new NPCScreen(position,id, false));
    }
    public static void openNPCFinderScreen(){
        Minecraft.getInstance().setScreen(new NPCFinderScreen());
    }

    public static void openPresetSaveScreen(NPCEntity npc, ItemStack stack){
        Minecraft.getInstance().setScreen(new PresetSaveScreen(npc, stack));
    }
    public static void openPresetScreen(Vec3 pos, ItemStack stack){
        Minecraft.getInstance().setScreen(new PresetScreen(pos,stack));
    }


}
