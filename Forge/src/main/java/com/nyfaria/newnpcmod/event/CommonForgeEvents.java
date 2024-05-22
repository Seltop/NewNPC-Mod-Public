package com.nyfaria.newnpcmod.event;

import com.nyfaria.newnpcmod.Constants;
import com.nyfaria.newnpcmod.api.NPCDataReloadListener;
import com.nyfaria.newnpcmod.api.NPCManager;
import com.nyfaria.newnpcmod.command.FlightSpeedCommand;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Constants.MODID)
public class CommonForgeEvents {

    @SubscribeEvent
    public static void onEntityJoinLevel(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide) return;
        if (event.getEntity() instanceof ServerPlayer player) {
            if (event.getLevel().isClientSide) return;
        }
    }
    @SubscribeEvent
    public static void onReloadListeners(AddReloadListenerEvent event) {
        event.addListener(new NPCDataReloadListener());
    }
    @SubscribeEvent
    public static void onServerStarting(ServerStartedEvent event) {
        NPCManager.loadLegacy(event.getServer());
        NPCManager.loadLegacyPersonal(event.getServer());
        NPCManager.loadExistingFromDisk(event.getServer());
    }
    @SubscribeEvent
    public static void onServerShutdown(ServerStoppingEvent event) {
        NPCManager.saveExistingToDisk(event.getServer());
    }
    @SubscribeEvent
    public static void onCommandRegistration(RegisterCommandsEvent event) {
        FlightSpeedCommand.register(event.getDispatcher());
    }
}
