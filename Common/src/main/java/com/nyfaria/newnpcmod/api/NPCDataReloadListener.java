package com.nyfaria.newnpcmod.api;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.nyfaria.newnpcmod.Constants;
import com.nyfaria.newnpcmod.item.NPCPresets;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.profiling.ProfilerFiller;

import java.io.IOException;
import java.io.Reader;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

public class NPCDataReloadListener extends SimplePreparableReloadListener<Map<ResourceLocation, CompoundTag>> {

    private static final Map<ResourceLocation, CompoundTag> output = new HashMap<>();

    public NPCDataReloadListener() {
        super();
    }

    @Override
    protected Map<ResourceLocation, CompoundTag> prepare(ResourceManager resourceManager, ProfilerFiller profilerFiller) {
        scanDirectory(resourceManager, "npc_data", output);
        return output;
    }

    @Override
    protected void apply(Map<ResourceLocation, CompoundTag> resourceLocationCompoundTagMap, ResourceManager resourceManager, ProfilerFiller profilerFiller) {
        resourceLocationCompoundTagMap.forEach((resourceLocation, compoundTag) -> {
            NPCData data = new NPCData();
            data.deserialize(compoundTag);
            NPCManager.PREMADE_DATA_STORE.put(resourceLocation.getPath(), data);
        });
    }
    public static void scanDirectory(ResourceManager resourceManager, String name, Map<ResourceLocation, CompoundTag> output) {
        FileToIdConverter fileToIdConverter = new FileToIdConverter(name,".nbt");
        Iterator var5 = fileToIdConverter.listMatchingResources(resourceManager).entrySet().iterator();

        while(var5.hasNext()) {
            Map.Entry<ResourceLocation, Resource> entry = (Map.Entry)var5.next();
            ResourceLocation resourceLocation = (ResourceLocation)entry.getKey();
            ResourceLocation resourceLocation2 = fileToIdConverter.fileToId(resourceLocation);

            try {
                CompoundTag value = NbtIo.readCompressed(entry.getValue().open());
                output.put(resourceLocation2, value);
            } catch (IllegalArgumentException | IOException | JsonParseException var14) {
                Exception exception = var14;
                Constants.LOG.error("Couldn't parse data file {} from {}", new Object[]{resourceLocation2, resourceLocation, exception});
            }
        }

    }
}
