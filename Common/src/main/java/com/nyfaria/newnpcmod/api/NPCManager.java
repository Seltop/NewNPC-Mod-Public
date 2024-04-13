package com.nyfaria.newnpcmod.api;

import com.nyfaria.newnpcmod.entity.NPCEntity;
import com.nyfaria.newnpcmod.network.packets.s2c.SendExistingToPlayerPacketS2C;
import commonnetwork.api.Network;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.apache.commons.compress.utils.Lists;
import org.apache.commons.io.FileUtils;

import java.io.File;
import java.util.List;

public class NPCManager {
    public static Int2ObjectMap<ExistingNPCs> EXISTING_NPCS = new Int2ObjectOpenHashMap<>();
    public static Object2ObjectMap<BlockPos, Integer> POS_TO_ID = new Object2ObjectOpenHashMap<>();

    public static void addExisting(int id, BlockPos pos, NPCData data, Level level) {
        if (level.isClientSide()) return;
        EXISTING_NPCS.put(id, new ExistingNPCs(data, pos, false));
        level.players().forEach(NPCManager::sendExistingToPlayer);
    }

    public static void updateExisting(int id, BlockPos pos, NPCData data, Level level, boolean exists) {
        if (level.isClientSide()) return;
        EXISTING_NPCS.put(id, new ExistingNPCs(data, pos, !exists));
        level.players().forEach(NPCManager::sendExistingToPlayer);
    }

    public static void removeExisting(int id, Level level, boolean exists) {
        if (level.isClientSide()) return;
        EXISTING_NPCS.remove(id);
        level.players().forEach(NPCManager::sendExistingToPlayer);
        if(exists) {
            Lists.newArrayList(((ServerLevel)level).getAllEntities().iterator()).stream().filter(entity -> entity instanceof NPCEntity).forEach(entity -> {
                if(((NPCEntity) entity).npcId == id){
                    entity.discard();
                }
            });
        }

    }

    public static void sendExistingToPlayer(Player player) {
        if (player.level().isClientSide()) return;
        Int2ObjectMap<NPCData> data = new Int2ObjectOpenHashMap<>();
        EXISTING_NPCS.forEach((s, npcData) -> {
            data.put(s, npcData.data());
        });
        Network.getNetworkHandler().sendToClient(new SendExistingToPlayerPacketS2C(data), (ServerPlayer) player);
    }
    public static void saveToDisk(MinecraftServer server){
        File file = server.getServerDirectory().toPath().resolve("new_npc_mod/existing.nbt").toFile();
        if (!file.getParentFile().exists()) {
            file.mkdirs();
        }
        CompoundTag existing = new CompoundTag();
        EXISTING_NPCS.forEach((s, npcData) -> {
            CompoundTag tag = new CompoundTag();
            tag.put("data", npcData.data().serialize());
            tag.putInt("posX", npcData.pos().getX());
            tag.putInt("posY", npcData.pos().getY());
            tag.putInt("posZ", npcData.pos().getZ());
            tag.putBoolean("requiresUpdate", npcData.requiresUpdate());
            existing.put(s+"",tag);
        });
        try {
            NbtIo.write(existing,file);
        } catch (Exception ignored) {
        }
    }

    public static void loadFromDisk(MinecraftServer server){
        File file = server.getServerDirectory().toPath().resolve("new_npc_mod/existing.nbt").toFile();
        if (file.exists()) {
            try {
                CompoundTag existing = NbtIo.read(file);
                for (String key : existing.getAllKeys()) {
                    CompoundTag tag = existing.getCompound(key);
                    NPCData data = new NPCData();
                    data.deserialize(tag.getCompound("data"));
                    BlockPos pos = new BlockPos(tag.getInt("posX"),tag.getInt("posY"),tag.getInt("posZ"));
                    boolean requiresUpdate = tag.getBoolean("requiresUpdate");
                    EXISTING_NPCS.put(Integer.parseInt(key),new ExistingNPCs(data,pos,requiresUpdate));
                }
            } catch (Exception ignored) {
            }
        }
    }

    public static Integer getNextId() {
        for(int i = 0; i < Integer.MAX_VALUE; i++){
            if(!EXISTING_NPCS.containsKey(i)){
                return i;
            }
        }
        return Integer.MAX_VALUE;
    }


    public static void loadLegacy(MinecraftServer server){
        File file = server.getServerDirectory().toPath().resolve("new_npc_mod/presets/premade/legacy").toFile();
        if (!file.exists()) {
            return;
        }
        if (file.isDirectory()) {
            for (File listFile : file.listFiles()) {
                try {
                    String fileName = listFile.getName().split("\\.")[0];
                    String data = FileUtils.readFileToString(listFile);
                    CompoundTag nbtData = NbtUtils.snbtToStructure(data);
                    NPCData npcData = NPCData.convertLegacy(nbtData);
                    File newFile = server.getServerDirectory().toPath().resolve("new_npc_mod/presets/premade/" + fileName + ".nbt").toFile();
                    NbtIo.write(npcData.serialize(), newFile);
                } catch (Exception ignored) {
                }
            }
        }
    }

    public record ExistingNPCs(NPCData data, BlockPos pos, boolean requiresUpdate) {

    }
}
