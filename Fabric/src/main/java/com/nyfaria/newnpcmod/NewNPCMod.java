package com.nyfaria.newnpcmod;

import com.nyfaria.newnpcmod.api.NPCData;
import com.nyfaria.newnpcmod.api.NPCManager;
import com.nyfaria.newnpcmod.command.FlightSpeedCommand;
import com.nyfaria.newnpcmod.init.EntityInit;
import com.nyfaria.newnpcmod.network.packets.s2c.SendPremadesToPlayerPacketS2C;
import commonnetwork.api.Network;
import it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityWorldChangeEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.server.level.ServerPlayer;
import org.apache.commons.io.FileUtils;

import java.io.File;

public class NewNPCMod implements ModInitializer {

    @Override
    public void onInitialize() {
        CommonClass.init();
        EntityInit.attributeSuppliers.forEach(
                p -> FabricDefaultAttributeRegistry.register(p.entityTypeSupplier().get(), p.factory().get().build())
        );
        ServerLifecycleEvents.SERVER_STARTED.register(NPCManager::loadLegacy);
        ServerEntityWorldChangeEvents.AFTER_PLAYER_CHANGE_WORLD.register(
                (player, origin, destination) -> {
                    Object2ObjectMap<String, NPCData> data = new Object2ObjectOpenHashMap<>();
                    File file = player.level().getServer().getServerDirectory().toPath().resolve("new_npc_mod/presets/premade").toFile();
                    if (file.exists() && file.isDirectory()) {
                        for (File listFile : file.listFiles()) {
                            try {
                                NPCData npcData = new NPCData();
                                npcData.deserialize(NbtIo.read(listFile));
                                String fileName = listFile.getName().split("\\.")[0];
                                data.put(fileName, npcData);
                            } catch (Exception ignored) {
                            }
                        }
                    }
                    Network.getNetworkHandler().sendToClient(new SendPremadesToPlayerPacketS2C(data), (ServerPlayer) player);

                }
        );
        CommandRegistrationCallback.EVENT.register((commandDispatcher, buildContext, commandSelection) -> {
            FlightSpeedCommand.register(commandDispatcher);
        });
    }
}
