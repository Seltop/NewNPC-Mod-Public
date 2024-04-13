package com.nyfaria.newnpcmod.api;

import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.resources.ResourceLocation;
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


    public static List<ByteBuffer> getAllSkins(){
        return List.copyOf(SKINS.keySet());
    }

    public static List<ByteBuffer> getAllCapes(){
        return List.copyOf(CAPES.keySet());
    }


    @Nullable
    public static CustomSkinTexture getOrCreateSkinTexture(ByteBuffer data) {
        CustomSkinTexture texture = SKINS.get(data);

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
    public static CustomSkinTexture getOrCreateCapeTexture(ByteBuffer data) {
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

    public static void saveToNBTFile() throws IOException {
        CompoundTag tag = new CompoundTag();
        for (Map.Entry<ByteBuffer, CustomSkinTexture> entry : SKINS.entrySet()) {
            tag.putByteArray("skin_" + entry.getValue().getLocation().toString(), entry.getKey().array());
        }
        for (Map.Entry<ByteBuffer, CustomSkinTexture> entry : CAPES.entrySet()) {
            tag.putByteArray("cape_" + entry.getValue().getLocation().toString(), entry.getKey().array());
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
                    } else {
                        CAPES.put(buffer, CustomSkinManager.getOrCreateCapeTexture(buffer));
                    }
                }
            } catch (Exception ignored) {
            }
        }
    }
}
