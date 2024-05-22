package com.nyfaria.newnpcmod;

import com.nyfaria.newnpcmod.datagen.ModBlockStateProvider;
import com.nyfaria.newnpcmod.datagen.ModDataPackProvider;
import com.nyfaria.newnpcmod.datagen.ModItemModelProvider;
import com.nyfaria.newnpcmod.datagen.ModLangProvider;
import com.nyfaria.newnpcmod.datagen.ModLootTableProvider;
import com.nyfaria.newnpcmod.datagen.ModRecipeProvider;
import com.nyfaria.newnpcmod.datagen.ModSoundProvider;
import com.nyfaria.newnpcmod.datagen.ModTagProvider;
import dev.tr7zw.skinlayers.renderlayers.CustomLayerFeatureRenderer;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.data.event.GatherDataEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import java.util.Iterator;

@Mod(Constants.MODID)
@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD)
public class NewNPCMod {
    
    public NewNPCMod() {
        ImageIO.scanForPlugins();
        Constants.LOG.info("Hello Forge world!");
        CommonClass.init();
    }

    @SubscribeEvent
    public static void onGatherData(GatherDataEvent event) {
        PackOutput packOutput = event.getGenerator().getPackOutput();
        DataGenerator generator = event.getGenerator();
        ExistingFileHelper existingFileHelper = event.getExistingFileHelper();
        boolean includeServer = event.includeServer();
        boolean includeClient = event.includeClient();
        generator.addProvider(includeServer, new ModRecipeProvider(packOutput));
        generator.addProvider(includeServer, new ModLootTableProvider(packOutput));
        generator.addProvider(includeServer, new ModSoundProvider(packOutput, existingFileHelper));
        generator.addProvider(includeServer, new ModTagProvider.Blocks(packOutput,event.getLookupProvider(), existingFileHelper));
        generator.addProvider(includeServer, new ModTagProvider.Items(packOutput,event.getLookupProvider(), existingFileHelper));
        generator.addProvider(includeClient, new ModBlockStateProvider(packOutput, existingFileHelper));
        generator.addProvider(includeClient, new ModItemModelProvider(packOutput, existingFileHelper));
        generator.addProvider(includeClient, new ModLangProvider(packOutput));
        generator.addProvider(includeServer, new ModDataPackProvider(packOutput, event.getLookupProvider()));
    }
}