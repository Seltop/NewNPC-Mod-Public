package com.nyfaria.newnpcmod.api;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.world.entity.EntityType;
import org.apache.commons.lang3.tuple.Pair;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class CustomSkinManager {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Set<ByteBuffer> INVALID_TEXTURES = new HashSet<>();
    private static final Map<ByteBuffer, CustomSkinTexture> SKINS = new HashMap<>();
    private static final Map<ByteBuffer, CustomSkinTexture> CAPES = new HashMap<>();
    private static final Map<ByteBuffer, CustomSkinTexture> LUNAR_CAPES = new HashMap<>();
    private static final Map<ByteBuffer, CustomSkinTexture> MINECRAFT_CAPES = new HashMap<>();
    private static final Multimap<EntityType<?>, Pair<ByteBuffer,CustomSkinTexture>> ENTITY_SKINS = HashMultimap.create();


    public static List<ByteBuffer> getAllSkins(){
        return List.copyOf(SKINS.keySet());
    }

    public static List<ByteBuffer> getAllCapes(){
        return List.copyOf(CAPES.keySet());
    }
    public static List<ByteBuffer> getAllLunarCapes(){
        return List.copyOf(LUNAR_CAPES.keySet());
    }
    public static List<ByteBuffer> getAllMinecraftCapes(){
        return List.copyOf(MINECRAFT_CAPES.keySet());
    }
    public static List<ByteBuffer> getAllSkinsForEntity(EntityType<?> type){
        return List.copyOf(ENTITY_SKINS.get(type).stream().map(Pair::getLeft).toList());
    }

    @Nullable
    public static CustomSkinTexture getOrCreateSkinTexture(ByteBuffer data) {
        CustomSkinTexture texture = SKINS.get(data);
        if(texture == null){
            texture = ENTITY_SKINS.values().stream().filter(a->a.getLeft().equals(data)).findFirst().map(Pair::getRight).orElse(null);
        }
        if (texture == null) {
            if (INVALID_TEXTURES.contains(data))
                return null;

            if (!PlayerSkinImageUtil.isValidNativeImage(data)) {
                INVALID_TEXTURES.add(data);
                LOGGER.warn("Tried to parse invalid skin texture data during npc rendering.");
                return null;
            }

            texture = CustomSkinTexture.create(PlayerSkinImageUtil.applyLegacySkinFixes(data));
            Minecraft.getInstance().getTextureManager().register(texture.getLocation(), texture);
            SKINS.put(data, texture);
            try {
                CustomSkinManager.saveToNBTFile();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        return texture;
    }
    @Nullable
    public static CustomSkinTexture getOrCreateEntitySkinTexture(EntityType type,ByteBuffer data) {
        CustomSkinTexture texture = ENTITY_SKINS.get(type).stream().filter(a->a.getLeft().equals(data)).findFirst().map(Pair::getRight).orElse(null);

        if (texture == null) {
            if (INVALID_TEXTURES.contains(data))
                return null;

            if (!PlayerSkinImageUtil.isValidNativeImage(data)) {
                INVALID_TEXTURES.add(data);
                LOGGER.warn("Tried to parse invalid skin texture data during npc rendering.");
                return null;
            }

            texture = CustomSkinTexture.create(data);
            Minecraft.getInstance().getTextureManager().register(texture.getLocation(), texture);
            ENTITY_SKINS.put(type,Pair.of(data,texture));
            try {
                CustomSkinManager.saveToNBTFile();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        return texture;
    }

    @Nullable
    public static CustomSkinTexture getOrCreateCapeTexture(ByteBuffer data) {
        if(LUNAR_CAPES.containsKey(data)){
            return LUNAR_CAPES.get(data);
        }
        if(MINECRAFT_CAPES.containsKey(data)){
            return MINECRAFT_CAPES.get(data);
        }
        CustomSkinTexture texture = CAPES.get(data);

        if (texture == null) {
            if (INVALID_TEXTURES.contains(data))
                return null;

            if (!PlayerSkinImageUtil.isValidNativeImage(data)) {
                INVALID_TEXTURES.add(data);
                LOGGER.warn("Tried to parse invalid skin texture data during npc rendering.");
                return null;
            }
            texture = CustomSkinTexture.create(data);
            Minecraft.getInstance().getTextureManager().register(texture.getLocation(), texture);
            CAPES.put(data, texture);
        }

        return texture;
    }
    public static CustomSkinTexture getOrCreateMinecraftCapeTexture(ByteBuffer data) {
        CustomSkinTexture texture = MINECRAFT_CAPES.get(data);

        if (texture == null) {
            if (INVALID_TEXTURES.contains(data))
                return null;

            if (!PlayerSkinImageUtil.isValidNativeImage(data)) {
                INVALID_TEXTURES.add(data);
                LOGGER.warn("Tried to parse invalid skin texture data during npc rendering.");
                return null;
            }
            texture = CustomSkinTexture.create(data);
            Minecraft.getInstance().getTextureManager().register(texture.getLocation(), texture);
            MINECRAFT_CAPES.put(data, texture);
        }

        return texture;
    }
    public static CustomSkinTexture getOrCreateLunarCapeTexture(ByteBuffer data) {
        CustomSkinTexture texture = LUNAR_CAPES.get(data);

        if (texture == null) {
            if (INVALID_TEXTURES.contains(data))
                return null;
            if(data.capacity() > 1000){
                INVALID_TEXTURES.add(data);
                return null;
            }
            if (!PlayerSkinImageUtil.isValidNativeImage(data)) {
                INVALID_TEXTURES.add(data);
                LOGGER.warn("Tried to parse invalid skin texture data during npc rendering.");
                return null;
            }
            texture = CustomSkinTexture.create(data);
            Minecraft.getInstance().getTextureManager().register(texture.getLocation(), texture);
            LUNAR_CAPES.put(data, texture);
        }

        return texture;
    }

    public static void saveToNBTFile() throws IOException {
        CompoundTag tag = new CompoundTag();
        for (Map.Entry<ByteBuffer, CustomSkinTexture> entry : SKINS.entrySet()) {
            tag.putByteArray("skin_" + entry.getValue().getLocation().toString(), entry.getKey().array());
        }
        for (Map.Entry<ByteBuffer, CustomSkinTexture> entry : CAPES.entrySet()) {
            tag.putByteArray("cape_" + entry.getValue().getLocation().toString(), entry.getKey().array());
        }
        for (Map.Entry<EntityType<?>, Pair<ByteBuffer, CustomSkinTexture>> entry : ENTITY_SKINS.entries()) {
            tag.putByteArray("entity_" + EntityType.getKey(entry.getKey()) + "_" + entry.getValue().getRight().getLocation().toString(), entry.getValue().getLeft().array());
        }
        File texturesFile = Minecraft.getInstance().gameDirectory.toPath().resolve("new_npc_mod/cache/textures.nbt").toFile();
        texturesFile.getParentFile().mkdirs();
        texturesFile.createNewFile();
        NbtIo.writeCompressed(tag, texturesFile);

    }

    public static void loadFromNBT() {
        File texturesFile = Minecraft.getInstance().gameDirectory.toPath().resolve("new_npc_mod/cache/textures.nbt").toFile();
        if (texturesFile.exists()) {
            try {
                CompoundTag tag = NbtIo.readCompressed(texturesFile);
                for (String key : tag.getAllKeys()) {
                    ByteBuffer buffer = ByteBuffer.wrap(tag.getByteArray(key));
                    if (key.contains("skin")) {
                        SKINS.put(buffer, CustomSkinManager.getOrCreateSkinTexture(buffer));
                    } else if (key.contains("cape")) {
                        CAPES.put(buffer, CustomSkinManager.getOrCreateCapeTexture(buffer));
                    } else if (key.contains("entity")) {
                        String[] split = key.split("_");
                        EntityType<?> type = EntityType.byString(split[1]).orElse(null);
                        if (type != null) {
                            ENTITY_SKINS.put(type, Pair.of(buffer, CustomSkinManager.getOrCreateEntitySkinTexture(type, buffer)));
                        }
                    }
                }
            } catch (Exception ignored) {
            }
        }
    }
    public static String getNeedsCoolerShoesLink(String url){
        return "https://minecraftcapes.net/api/gallery/banner-capes/lmc/"+ getCode(url) +"/000000/000000/scale";
    }
    public static String getCode(String uri) {
        System.out.println("URL: " + uri);
        try {
            String bannerCode = uri.substring(uri.lastIndexOf("?=") + 2);
            return bannerCode;
        } catch(Exception e){
            return null;
        }
    }
}
