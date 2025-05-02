package com.nyfaria.newnpcmod;

import com.mojang.blaze3d.platform.InputConstants;
import com.nyfaria.newnpcmod.api.CustomSkinManager;
import com.nyfaria.newnpcmod.client.CommonClientClass;
import com.nyfaria.newnpcmod.client.ImageHandler;
import com.nyfaria.newnpcmod.client.renderers.entity.NPCRenderer;
import com.nyfaria.newnpcmod.client.screens.ScreenShotScreen;
import com.nyfaria.newnpcmod.init.EntityInit;
import com.nyfaria.newnpcmod.network.PacketInit;
import com.nyfaria.newnpcmod.network.packets.c2s.SetTPToPointC2S;
import com.nyfaria.newnpcmod.network.packets.c2s.TPToPointC2S;
import committee.nova.mkb.api.IKeyBinding;
import committee.nova.mkb.keybinding.KeyModifier;
import commonnetwork.api.Network;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

public class NewNPCModClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(EntityInit.NPC.get(), NPCRenderer::new);
        PacketInit.loadClass();
        ClientLifecycleEvents.CLIENT_STARTED.register(client -> {
            CustomSkinManager.loadSkinsFromNBT();
            CustomSkinManager.loadCapesFromNBT();
            CustomSkinManager.loadEntitySkinsFromNBT();
            CustomSkinManager.loadLunarNBTCache();
            ImageHandler.createTextures();
        });

        ClientPlayConnectionEvents.DISCONNECT.register(((handler, client) -> CommonClientClass.clearNpcs()));


        KeyMapping setTpToKey = KeyBindingHelper.registerKeyBinding(new KeyMapping("newnpcmod.setpoint", InputConstants.Type.KEYSYM, InputConstants.KEY_F6, "key.categories.newnpcmod"));
        KeyMapping screenShotKey = KeyBindingHelper.registerKeyBinding(new KeyMapping("newnpcmod.screenshot", InputConstants.Type.KEYSYM, InputConstants.KEY_F7, "key.categories.newnpcmod"));
        ((IKeyBinding)setTpToKey).setKeyModifierAndCode(KeyModifier.CONTROL, setTpToKey.getDefaultKey());
        KeyMapping tpToKey = KeyBindingHelper.registerKeyBinding(new KeyMapping("newnpcmod.tp_to_point", InputConstants.Type.KEYSYM, InputConstants.KEY_F6, "key.categories.newnpcmod"));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while(setTpToKey.consumeClick()) {
                Network.getNetworkHandler().sendToServer(new SetTPToPointC2S());
            }
            while (tpToKey.consumeClick()) {
                Network.getNetworkHandler().sendToServer(new TPToPointC2S());
            }
            while(screenShotKey.consumeClick()) {
                Minecraft.getInstance().setScreen(new ScreenShotScreen());
            }

            CustomSkinManager.tick();
//            if(!ImageHandler.lunarLoaderThread.isAlive()){
//                ImageHandler.lunarLoaderThread.start();
//            }
        });
    }
}
