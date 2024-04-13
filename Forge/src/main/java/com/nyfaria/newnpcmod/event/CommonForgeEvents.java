package com.nyfaria.newnpcmod.event;

import com.nyfaria.newnpcmod.CommonClass;
import com.nyfaria.newnpcmod.Constants;
import com.nyfaria.newnpcmod.api.NPCData;
import com.nyfaria.newnpcmod.api.NPCManager;
import com.nyfaria.newnpcmod.command.FlightSpeedCommand;
import com.nyfaria.newnpcmod.network.packets.s2c.SendPremadesToPlayerPacketS2C;
import commonnetwork.api.Network;
import it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.minecraft.nbt.NbtIo;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.server.ServerAboutToStartEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

@Mod.EventBusSubscriber(modid = Constants.MODID)
public class CommonForgeEvents {

    @SubscribeEvent
    public static void onEntityJoinLevel(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide) return;
        if (event.getEntity() instanceof Player player) {
            if (event.getLevel().isClientSide) return;
            Object2ObjectMap<String,NPCData> data = new Object2ObjectOpenHashMap<>();
            File file = event.getLevel().getServer().getServerDirectory().toPath().resolve("new_npc_mod/presets/premade").toFile();
            if (file.exists() && file.isDirectory()) {
                for (File listFile : file.listFiles()) {
                    try {
                        NPCData npcData = new NPCData();
                        npcData.deserialize(NbtIo.read(listFile));
                        String fileName = listFile.getName().split("\\.")[0];
                        data.put(fileName,npcData);
                    } catch (Exception ignored) {
                    }
                }
            }
            Network.getNetworkHandler().sendToClient(new SendPremadesToPlayerPacketS2C(data), (ServerPlayer) player);
            NPCManager.sendExistingToPlayer(player);
        }
    }
    @SubscribeEvent
    public static void onServerStarting(ServerStartedEvent event) {
        NPCManager.loadFromDisk(event.getServer());
    }
    @SubscribeEvent
    public static void onServerShutdown(ServerStoppingEvent event) {
        NPCManager.saveToDisk(event.getServer());
    }
    @SubscribeEvent
    public static void onCommandRegistration(RegisterCommandsEvent event) {
        FlightSpeedCommand.register(event.getDispatcher());
    }
}
