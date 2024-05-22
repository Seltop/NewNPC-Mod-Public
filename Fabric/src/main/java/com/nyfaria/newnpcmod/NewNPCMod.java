package com.nyfaria.newnpcmod;

import com.nyfaria.newnpcmod.api.NPCDataReloadListener;
import com.nyfaria.newnpcmod.api.NPCManager;
import com.nyfaria.newnpcmod.client.CommonClientClass;
import com.nyfaria.newnpcmod.command.FlightSpeedCommand;
import com.nyfaria.newnpcmod.init.EntityInit;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityWorldChangeEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.resource.IdentifiableResourceReloadListener;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.impl.event.lifecycle.LifecycleEventsImpl;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.ResourceManager;

import java.io.IOException;

public class NewNPCMod implements ModInitializer {

    @Override
    public void onInitialize() {
        CommonClass.init();
        EntityInit.attributeSuppliers.forEach(
                p -> FabricDefaultAttributeRegistry.register(p.entityTypeSupplier().get(), p.factory().get().build())
        );
        ServerLifecycleEvents.SERVER_STARTED.register(NPCManager::loadLegacy);
        ServerLifecycleEvents.SERVER_STARTED.register(NPCManager::loadLegacyPersonal);
        ServerLifecycleEvents.SERVER_STARTED.register(NPCManager::loadExistingFromDisk);
        ServerLifecycleEvents.SERVER_STOPPED.register(NPCManager::saveExistingToDisk);
        CommandRegistrationCallback.EVENT.register((commandDispatcher, buildContext, commandSelection) -> {
            FlightSpeedCommand.register(commandDispatcher);
        });
        ResourceManagerHelper.get(PackType.SERVER_DATA).registerReloadListener((IdentifiableResourceReloadListener) new NPCDataReloadListener());
    }
}
