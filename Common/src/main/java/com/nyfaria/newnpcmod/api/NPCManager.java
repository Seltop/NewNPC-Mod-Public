package com.nyfaria.newnpcmod.api;

import com.nyfaria.newnpcmod.entity.NPCEntity;
import com.nyfaria.newnpcmod.init.EntityInit;
import com.nyfaria.newnpcmod.network.packets.s2c.SendExistingToPlayerPacketS2C;
import com.nyfaria.newnpcmod.network.packets.s2c.SendPremadesToPlayerPacketS2C;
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
import net.minecraft.world.level.storage.LevelResource;
import org.apache.commons.io.FileUtils;

import java.io.File;

public class NPCManager {
    public static Object2ObjectMap<String, NPCData> PREMADE_DATA_STORE = new Object2ObjectOpenHashMap<>();
    public static Int2ObjectMap<ExistingNPCs> EXISTING_NPCS = new Int2ObjectOpenHashMap<>();
    public static Object2ObjectMap<BlockPos, Integer> POS_TO_ID = new Object2ObjectOpenHashMap<>();
    private static final LevelResource RESOURCE = new LevelResource("new_npc_mod");

    public static void loadPreMades(ServerLevel serverLevel, ServerPlayer player) {
        File file = serverLevel.getServer().getServerDirectory().toPath().resolve("new_npc_mod/presets/premade").toFile();
        if (file.exists() && file.isDirectory()) {
            for (File listFile : file.listFiles()) {
                try {
                    NPCData npcData = new NPCData();
                    npcData.deserialize(NbtIo.readCompressed(listFile));
                    String fileName = listFile.getName().split("\\.")[0];
                    NPCManager.PREMADE_DATA_STORE.put(fileName, npcData);
                } catch (Exception ignored) {
                    ignored.printStackTrace();
                }
            }
        }
        Network.getNetworkHandler().sendToClient(new SendPremadesToPlayerPacketS2C(NPCManager.PREMADE_DATA_STORE), (ServerPlayer) player);
    }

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

    public static void updateExisting(NPCEntity entity) {
        updateExisting(entity.npcId, entity.blockPosition(), entity.getNpcData(), entity.level(), !entity.isRemoved());
    }

    public static void removeExisting(int id, Level level, boolean exists) {
        if (level.isClientSide()) return;
        EXISTING_NPCS.remove(id);
        level.players().forEach(NPCManager::sendExistingToPlayer);
        if (exists) {
            ((ServerLevel) level).getEntities(EntityInit.NPC.get(), j -> true).stream().filter(entity -> entity instanceof NPCEntity).forEach(entity -> {
                if (((NPCEntity) entity).npcId == id) {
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

    public static void saveExistingToDisk(MinecraftServer server) {
        File file = server.getWorldPath(RESOURCE).resolve("existing.nbt").toFile();
        file.getParentFile().mkdirs();
        CompoundTag existing = new CompoundTag();
        EXISTING_NPCS.forEach((s, npcData) -> {
            CompoundTag tag = new CompoundTag();
            tag.put("data", npcData.data().serialize());
            tag.putInt("posX", npcData.pos().getX());
            tag.putInt("posY", npcData.pos().getY());
            tag.putInt("posZ", npcData.pos().getZ());
            tag.putBoolean("requiresUpdate", npcData.requiresUpdate());
            existing.put(s + "", tag);
        });
        try {
            NbtIo.writeCompressed(existing, file);
        } catch (Exception ignored) {
        }
    }

    public static void loadExistingFromDisk(MinecraftServer server) {
        File file = server.getWorldPath(new LevelResource("new_npc_mod")).resolve("existing.nbt").toFile();
        if (file.exists()) {
            try {
                CompoundTag existing = NbtIo.readCompressed(file);
                for (String key : existing.getAllKeys()) {
                    CompoundTag tag = existing.getCompound(key);
                    NPCData data = new NPCData();
                    data.deserialize(tag.getCompound("data"));
                    BlockPos pos = new BlockPos(tag.getInt("posX"), tag.getInt("posY"), tag.getInt("posZ"));
                    boolean requiresUpdate = tag.getBoolean("requiresUpdate");
                    EXISTING_NPCS.put(Integer.parseInt(key), new ExistingNPCs(data, pos, requiresUpdate));
                }
            } catch (Exception ignored) {
            }
        }
    }

    public static Integer getNextId() {
        for (int i = 0; i < Integer.MAX_VALUE; i++) {
            if (!EXISTING_NPCS.containsKey(i)) {
                return i;
            }
        }
        return Integer.MAX_VALUE;
    }


    public static void loadLegacy(MinecraftServer server) {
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
                    NPCData npcData = NPCData.convertLegacy(nbtData, server);
                    File newFile = server.getServerDirectory().toPath().resolve("new_npc_mod/presets/premade/" + fileName + ".nbt").toFile();
                    NbtIo.writeCompressed(npcData.serialize(), newFile);
                } catch (Exception ignored) {
                    ignored.printStackTrace();
                }
            }
        }
    }

    public static void loadLegacyPersonal(MinecraftServer server) {
        for (int i = 0; i < 10; i++) {
            File file = server.getServerDirectory().toPath().resolve("customnpcs/clones/" + i).toFile();
            if (!file.exists()) {
                continue;
            }
            if (file.isDirectory()) {
                for (File listFile : file.listFiles()) {
                    try {
                        String fileName = listFile.getName().split("\\.")[0];
                        String data = FileUtils.readFileToString(listFile);
                        CompoundTag nbtData = NbtUtils.snbtToStructure(data);
                        NPCData npcData = NPCData.convertLegacy(nbtData, server);
                        File newFile = server.getServerDirectory().toPath().resolve("new_npc_mod/presets/personal/" + i + "/" + fileName + ".nbt").toFile();
                        NbtIo.writeCompressed(npcData.serialize(), newFile);
                    } catch (Exception ignored) {
                        ignored.printStackTrace();
                    }
                }
            }
        }
    }

    public record ExistingNPCs(NPCData data, BlockPos pos, boolean requiresUpdate) {

    }
}
