package com.nyfaria.newnpcmod.mixin;

import com.nyfaria.newnpcmod.Constants;
import com.nyfaria.newnpcmod.api.NPCDataReloadListener;
import net.fabricmc.fabric.api.resource.IdentifiableResourceReloadListener;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;
import org.spongepowered.asm.mixin.Mixin;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

@Mixin(NPCDataReloadListener.class)
public abstract class NPCDataReloadListenerMixin implements IdentifiableResourceReloadListener {

    @Override
    public ResourceLocation getFabricId() {
        return new ResourceLocation(Constants.MODID, "npc_data");
    }
}
