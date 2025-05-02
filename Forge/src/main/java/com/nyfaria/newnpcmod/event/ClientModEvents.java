package com.nyfaria.newnpcmod.event;

import com.nyfaria.newnpcmod.Constants;
import com.nyfaria.newnpcmod.api.CustomSkinManager;
import com.nyfaria.newnpcmod.client.CommonClientClass;
import com.nyfaria.newnpcmod.client.ImageHandler;
import com.nyfaria.newnpcmod.client.renderers.entity.NPCRenderer;
import com.nyfaria.newnpcmod.init.EntityInit;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.ForgeHooksClient;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

import java.io.IOException;

@Mod.EventBusSubscriber(modid = Constants.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientModEvents {

    @SubscribeEvent
    public static void onFMLClient(FMLClientSetupEvent event) {
        CustomSkinManager.loadSkinsFromNBT();
        CustomSkinManager.loadCapesFromNBT();
        CustomSkinManager.loadEntitySkinsFromNBT();
        ImageHandler.createTextures();
    }

    @SubscribeEvent
    public static void onLoadComplete(EntityRenderersEvent.AddLayers event) throws IOException {
//        CommonClientClass.runTimeDataFix();
//        CommonClientClass.runTimeDataGen();
    }
    @SubscribeEvent
    public static void onEntityRenderersRegistry(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(EntityInit.NPC.get(), NPCRenderer::new);
    }
}
