package com.nyfaria.newnpcmod;

import com.mojang.blaze3d.platform.InputConstants;
import com.nyfaria.newnpcmod.api.CustomSkinManager;
import com.nyfaria.newnpcmod.client.ImageHandler;
import com.nyfaria.newnpcmod.client.renderers.entity.NPCRenderer;
import com.nyfaria.newnpcmod.init.EntityInit;
import com.nyfaria.newnpcmod.keybind.NewNPCModKeyMapping;
import com.nyfaria.newnpcmod.network.PacketInit;
import com.nyfaria.newnpcmod.network.packets.c2s.SetTPToPointC2S;
import com.nyfaria.newnpcmod.network.packets.c2s.TPToPointC2S;
import commonnetwork.api.Network;
import de.siphalor.amecs.api.KeyModifiers;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.resources.ResourceLocation;

public class NewNPCModClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(EntityInit.NPC.get(), NPCRenderer::new);
        PacketInit.loadClass();
        ClientLifecycleEvents.CLIENT_STARTED.register(client -> {
            ImageHandler.createTextures();
        });

        KeyBindingHelper.registerKeyBinding(new NewNPCModKeyMapping(new ResourceLocation("newnpcmod", "setpoint"), InputConstants.Type.KEYSYM, InputConstants.KEY_F6, "key.categories.newnpcmod", new KeyModifiers(false,true,false), () -> true, () -> {
            Network.getNetworkHandler().sendToServer(new SetTPToPointC2S());
            return true;
        }));
        KeyBindingHelper.registerKeyBinding(new NewNPCModKeyMapping(new ResourceLocation("newnpcmod", "tp_to_point"), InputConstants.Type.KEYSYM, InputConstants.KEY_F7, "key.categories.newnpcmod", new KeyModifiers(false,true,false), () -> true, () -> {
            Network.getNetworkHandler().sendToServer(new TPToPointC2S());
            return true;
        }));
        CustomSkinManager.loadFromNBT();
    }
}
