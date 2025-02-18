package com.nyfaria.newnpcmod.init;

import com.nyfaria.newnpcmod.Constants;
import com.nyfaria.newnpcmod.item.*;
import com.nyfaria.newnpcmod.registration.RegistrationProvider;
import com.nyfaria.newnpcmod.registration.RegistryObject;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class ItemInit {
    public static final RegistrationProvider<Item> ITEMS = RegistrationProvider.get(Registries.ITEM, Constants.MODID);
    public static final RegistrationProvider<CreativeModeTab> CREATIVE_MODE_TABS = RegistrationProvider.get(Registries.CREATIVE_MODE_TAB, Constants.MODID);
    public static final RegistryObject<CreativeModeTab> TAB = CREATIVE_MODE_TABS.register(Constants.MODID, () -> CreativeModeTab.builder(CreativeModeTab.Row.TOP, 0)
            .icon(() -> new ItemStack(ItemInit.NPC_WAND.get()))
            .displayItems(
                    (itemDisplayParameters, output) -> {
                        output.accept(ItemInit.NPC_WAND.get());
                        output.accept(ItemInit.NPC_PRESETS.get());
                        output.accept(ItemInit.NPC_ROTATOR.get());
                        output.accept(ItemInit.NPC_STAMP.get());
                        output.accept(ItemInit.NPC_DEACTIVATOR.get());
                        output.accept(ItemInit.NPC_DELETE.get());
                    }).title(Component.translatable("itemGroup." + Constants.MODID + ".tab"))
            .build());

    public static final RegistryObject<Item> NPC_WAND = ITEMS.register("npc_wand", () -> new NPCWand(getItemProperties()));
    public static final RegistryObject<Item> NPC_PRESETS = ITEMS.register("npc_presets", () -> new NPCPresets(getItemProperties()));
    public static final RegistryObject<Item> NPC_ROTATOR = ITEMS.register("npc_rotator", () -> new NPCRotator(getItemProperties()));
    public static final RegistryObject<Item> NPC_STAMP = ITEMS.register("npc_stamp", () -> new NPCStamp(getItemProperties()));
    public static final RegistryObject<Item> NPC_DEACTIVATOR = ITEMS.register("npc_deactivator", () -> new NPCDeactivator(getItemProperties()));
    public static final RegistryObject<Item> NPC_DELETE = ITEMS.register("npc_delete", () -> new NPCDelete(getItemProperties()));
    public static Item.Properties getItemProperties() {
        return new Item.Properties().stacksTo(1);
    }

    public static void loadClass() {
    }
}
