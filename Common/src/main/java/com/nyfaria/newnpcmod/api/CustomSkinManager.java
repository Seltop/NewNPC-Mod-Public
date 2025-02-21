package com.nyfaria.newnpcmod.api;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import com.mojang.logging.LogUtils;
import com.nyfaria.newnpcmod.Constants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import org.apache.commons.lang3.tuple.Pair;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.*;

public class CustomSkinManager {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Set<ByteBuffer> INVALID_TEXTURES = new HashSet<>();
    private static final Map<ByteBuffer, CustomSkinTexture> SKINS = new HashMap<>();
    private static final Map<ByteBuffer, CustomSkinTexture> CAPES = new HashMap<>();
    private static final Map<ByteBuffer, CustomSkinTexture> LUNAR_CAPES = new HashMap<>();
    private static final Map<ByteBuffer, CustomSkinTexture> MINECRAFT_CAPES = new HashMap<>();
    private static final Multimap<EntityType<?>, Pair<ByteBuffer, CustomSkinTexture>> ENTITY_SKINS = HashMultimap.create();
    private static final Queue<CustomSkinTexture> TO_REGISTER = new LinkedList<>();
    private static int ticks;


    public static Map<ByteBuffer, CustomSkinTexture> getAllSkins() {
        return SKINS;
    }

    public static Map<ByteBuffer, CustomSkinTexture> getAllCapes() {
        return CAPES;
    }

    public static Map<ByteBuffer, CustomSkinTexture> getAllLunarCapes() {
        return LUNAR_CAPES;
    }

    public static List<CustomSkinTexture> getAllLunarCapeFiles() {
        return List.copyOf(LUNAR_CAPES.values());
    }

    public static Map<ByteBuffer, CustomSkinTexture> getAllMinecraftCapes() {
        return MINECRAFT_CAPES;
    }

    public static ResourceLocation getSkinLocation(ByteBuffer buffer) {
        if (SKINS.containsKey(buffer))
            return SKINS.get(buffer).getLocation();
        if(ENTITY_SKINS.values().stream().anyMatch(a -> a.getLeft().equals(buffer)))
            return ENTITY_SKINS.values().stream().filter(a -> a.getLeft().equals(buffer)).findFirst().map(Pair::getRight).get().getLocation();
        return new ResourceLocation(Constants.MODID, "textures/generated/missing.png");
    }

    public static ResourceLocation getCapeLocation(ByteBuffer buffer) {
        if (CAPES.containsKey(buffer))
            return CAPES.get(buffer).getLocation();
        if (LUNAR_CAPES.containsKey(buffer))
            return LUNAR_CAPES.get(buffer).getLocation();
        if (MINECRAFT_CAPES.containsKey(buffer))
            return MINECRAFT_CAPES.get(buffer).getLocation();
        return new ResourceLocation(Constants.MODID, "textures/generated/missing.png");
    }


    public static List<ByteBuffer> getAllSkinsForEntity(EntityType<?> type) {
        return List.copyOf(ENTITY_SKINS.get(type).stream().map(Pair::getLeft).toList());
    }

    public static int getLunarCount() {
        return LUNAR_CAPES.size();
    }

    @Nullable
    public static CustomSkinTexture getOrCreateSkinTexture(String name, ByteBuffer data) {
        CustomSkinTexture texture = SKINS.get(data);
        if (texture == null) {
            texture = ENTITY_SKINS.values().stream().filter(a -> a.getLeft().equals(data)).findFirst().map(Pair::getRight).orElse(null);
        }
        if (texture == null) {
            if (INVALID_TEXTURES.contains(data))
                return null;

            if (!PlayerSkinImageUtil.isValidNativeImage(data)) {
                INVALID_TEXTURES.add(data);
                LOGGER.warn("Tried to parse invalid skin texture data during npc rendering.");
                return null;
            }

            texture = CustomSkinTexture.create(name.toLowerCase(), PlayerSkinImageUtil.applyLegacySkinFixes(data));
            TO_REGISTER.add(texture);
            SKINS.put(data, texture);
            try {
                CustomSkinManager.saveSkinsToNBTFile();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        return texture;
    }

    public static void tick() {
        ticks++;

        if (ticks % 5 != 0) return;


        CustomSkinTexture texture = TO_REGISTER.poll();
        if (texture == null) return;
        Minecraft.getInstance().getTextureManager().register(texture.getLocation(), texture);
    }

    @Nullable
    public static CustomSkinTexture getOrCreateEntitySkinTexture(EntityType type, String name, ByteBuffer data) {
        CustomSkinTexture texture = ENTITY_SKINS.get(type).stream().filter(a -> a.getLeft().equals(data)).findFirst().map(Pair::getRight).orElse(null);

        if (texture == null) {
            if (INVALID_TEXTURES.contains(data))
                return null;

            if (!PlayerSkinImageUtil.isValidNativeImage(data)) {
                INVALID_TEXTURES.add(data);
                LOGGER.warn("Tried to parse invalid skin texture data during npc rendering.");
                return null;
            }

            texture = CustomSkinTexture.create(name.toLowerCase(), data);
            Minecraft.getInstance().getTextureManager().register(texture.getLocation(), texture);
            ENTITY_SKINS.put(type, Pair.of(data, texture));
            try {
                CustomSkinManager.saveEntitySkinsToNBTFile();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        return texture;
    }

    @Nullable
    public static CustomSkinTexture getOrCreateCapeTexture(String name, ByteBuffer data) {
        if (LUNAR_CAPES.containsKey(data)) {
            return LUNAR_CAPES.get(data);
        }
        if (MINECRAFT_CAPES.containsKey(data)) {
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
            texture = CustomSkinTexture.create(name.toLowerCase(), data);
            Minecraft.getInstance().getTextureManager().register(texture.getLocation(), texture);
            CAPES.put(data, texture);
            try {
                CustomSkinManager.saveCapesToNBTFile();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        return texture;
    }

    public static CustomSkinTexture getOrCreateMinecraftCapeTexture(String name, ByteBuffer data) {
        CustomSkinTexture texture = MINECRAFT_CAPES.get(data);

        if (texture == null) {
            if (INVALID_TEXTURES.contains(data))
                return null;

            if (!PlayerSkinImageUtil.isValidNativeImage(data)) {
                INVALID_TEXTURES.add(data);
                LOGGER.warn("Tried to parse invalid skin texture data during npc rendering.");
                return null;
            }
            texture = CustomSkinTexture.create(name.toLowerCase(), data);
            Minecraft.getInstance().getTextureManager().register(texture.getLocation(), texture);
            MINECRAFT_CAPES.put(data, texture);
        }

        return texture;
    }

    public static CustomSkinTexture getOrCreateLunarCapeTexture(String name, ByteBuffer data) {
        CustomSkinTexture texture = LUNAR_CAPES.get(data);

        if (texture == null) {
            if (INVALID_TEXTURES.contains(data))
                return null;
            if (data.capacity() > 30000) {
                INVALID_TEXTURES.add(data);
                return null;
            }
//            if (!PlayerSkinImageUtil.isValidNativeImage(data)) {
//                INVALID_TEXTURES.add(data);
//                LOGGER.warn("Tried to parse invalid skin texture data during npc rendering.");
//                return null;
//            }
            String newName = name.replace("lunar_", "");
            texture = CustomSkinTexture.createLunarCapeTexture(newName, data);
            Minecraft.getInstance().getTextureManager().register(texture.getLocation(), texture);
            LUNAR_CAPES.put(data, texture);
        }

        return texture;
    }

    public static void createLunarNBTCache() {
        CompoundTag tag = new CompoundTag();
        for (Map.Entry<ByteBuffer, CustomSkinTexture> entry : LUNAR_CAPES.entrySet()) {
            tag.putByteArray(entry.getValue().getLocation().toString().replace(Constants.MODID + ":textures/generated/", ""), entry.getKey().array());
        }
        File texturesFile = Minecraft.getInstance().gameDirectory.toPath().resolve("new_npc_mod/cache/lunar_cache.nbt").toFile();
        texturesFile.getParentFile().mkdirs();
        try {
            texturesFile.createNewFile();
            NbtIo.writeCompressed(tag, texturesFile);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static void loadLunarNBTCache() {
        File texturesFile = Minecraft.getInstance().gameDirectory.toPath().resolve("new_npc_mod/cache/lunar_cache.nbt").toFile();
        if (texturesFile.exists()) {
            try {
                CompoundTag tag = NbtIo.readCompressed(texturesFile);
                for (String key : tag.getAllKeys()) {
                    ByteBuffer buffer = ByteBuffer.wrap(tag.getByteArray(key));
                    LUNAR_CAPES.put(buffer, CustomSkinManager.getOrCreateLunarCapeTexture(key, buffer));
                }
            } catch (Exception ignored) {
            }
        }
    }

    public static void saveSkinsToNBTFile() throws IOException {
        CompoundTag tag = new CompoundTag();
        for (Map.Entry<ByteBuffer, CustomSkinTexture> entry : SKINS.entrySet()) {
            tag.putByteArray(entry.getValue().getLocation().toString().substring(entry.getValue().getLocation().toString().lastIndexOf("/")+1), entry.getKey().array());
        }
        File texturesFile = Minecraft.getInstance().gameDirectory.toPath().resolve("new_npc_mod/cache/skins.nbt").toFile();
        texturesFile.getParentFile().mkdirs();
        texturesFile.createNewFile();
        NbtIo.writeCompressed(tag, texturesFile);

    }

    public static void saveCapesToNBTFile() throws IOException {
        CompoundTag tag = new CompoundTag();
        for (Map.Entry<ByteBuffer, CustomSkinTexture> entry : CAPES.entrySet()) {
            tag.putByteArray(entry.getValue().getLocation().getPath().substring(entry.getValue().getLocation().getPath().lastIndexOf("/") + 1), entry.getKey().array());
        }
        File texturesFile = Minecraft.getInstance().gameDirectory.toPath().resolve("new_npc_mod/cache/capes.nbt").toFile();
        texturesFile.getParentFile().mkdirs();
        texturesFile.createNewFile();
        NbtIo.writeCompressed(tag, texturesFile);

    }

    public static void saveEntitySkinsToNBTFile() throws IOException {
        CompoundTag tag = new CompoundTag();
        ENTITY_SKINS.keySet().forEach(
                entityType -> {
                    CompoundTag entityTag = new CompoundTag();
                    ENTITY_SKINS.get(entityType).forEach(
                            pair -> {
                                entityTag.putByteArray(pair.getRight().getLocation().getPath().substring(pair.getRight().getLocation().getPath().lastIndexOf("/")+1), pair.getLeft().array());
                            }
                    );
                    tag.put(EntityType.getKey(entityType).toString(), entityTag);
                }
        );
        File texturesFile = Minecraft.getInstance().gameDirectory.toPath().resolve("new_npc_mod/cache/entity_skins.nbt").toFile();
        texturesFile.getParentFile().mkdirs();
        texturesFile.createNewFile();
        NbtIo.writeCompressed(tag, texturesFile);

    }

    public static void loadSkinsFromNBT() {
        File texturesFile = Minecraft.getInstance().gameDirectory.toPath().resolve("new_npc_mod/cache/skins.nbt").toFile();
        if (texturesFile.exists()) {
            try {
                CompoundTag tag = NbtIo.readCompressed(texturesFile);
                for (String key : tag.getAllKeys()) {
                    ByteBuffer buffer = ByteBuffer.wrap(tag.getByteArray(key));
                    SKINS.put(buffer, CustomSkinManager.getOrCreateSkinTexture(key, buffer));
                }
            } catch (Exception ignored) {
                ignored.printStackTrace();
            }
        }
    }

    public static void loadCapesFromNBT() {
        File texturesFile = Minecraft.getInstance().gameDirectory.toPath().resolve("new_npc_mod/cache/capes.nbt").toFile();
        if (texturesFile.exists()) {
            try {
                CompoundTag tag = NbtIo.readCompressed(texturesFile);
                for (String key : tag.getAllKeys()) {
                    ByteBuffer buffer = ByteBuffer.wrap(tag.getByteArray(key));
                    CAPES.put(buffer, CustomSkinManager.getOrCreateCapeTexture(key, buffer));
                }
            } catch (Exception ignored) {
            }
        }
    }

    public static void loadEntitySkinsFromNBT() {
        File texturesFile = Minecraft.getInstance().gameDirectory.toPath().resolve("new_npc_mod/cache/entity_skins.nbt").toFile();
        if (texturesFile.exists()) {
            try {
                CompoundTag tag = NbtIo.readCompressed(texturesFile);
                for (String key : tag.getAllKeys()) {
                    EntityType<?> entityType = EntityType.byString(key).orElse(null);
                    if (entityType == null)
                        continue;
                    CompoundTag entityTag = tag.getCompound(key);
                    for (String entityKey : entityTag.getAllKeys()) {
                        ByteBuffer buffer = ByteBuffer.wrap(entityTag.getByteArray(entityKey));
                        ENTITY_SKINS.put(entityType, Pair.of(buffer, CustomSkinManager.getOrCreateEntitySkinTexture(entityType, entityKey, buffer)));
                    }
                }
            } catch (Exception ignored) {
            }
        }
    }

    public static String getNeedsCoolerShoesLink(String url) {
        return "https://minecraftcapes.net/api/gallery/banner-capes/lmc/" + getCode(url) + "/000000/000000/scale";
    }

    public static String getCode(String uri) {
        System.out.println("URL: " + uri);
        try {
            String bannerCode = uri.substring(uri.lastIndexOf("?=") + 2);
            return bannerCode;
        } catch (Exception e) {
            return null;
        }
    }
}
