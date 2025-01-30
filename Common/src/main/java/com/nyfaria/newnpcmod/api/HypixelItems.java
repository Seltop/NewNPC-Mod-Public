package com.nyfaria.newnpcmod.api;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import com.mojang.blaze3d.systems.RenderSystem;
import com.nyfaria.newnpcmod.Constants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeableLeatherItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.awt.*;
import java.io.BufferedReader;
import java.io.IOException;
import java.net.URL;
import java.net.URLConnection;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class HypixelItems {
    public static NonNullList<ItemStack> SKYBLOCK_ITEMS = NonNullList.create();
    public static NonNullList<ItemStack> BEDWAR_ITEMS = NonNullList.create();

    private static boolean added = false;

    public static void addToTabs() {
        if (added) return;
        added = true;

        bedwars();
        skyblock();
    }


    public static NonNullList<ItemStack> skyblock() {
//        if (!SKYBLOCK_ITEMS.isEmpty()) {
//            return SKYBLOCK_ITEMS;
//        }
//        try {
//            URL url = new URL("https://api.hypixel.net/resources/skyblock/items");
//            URLConnection connection = url.openConnection();
//            BufferedReader reader = new BufferedReader(new java.io.InputStreamReader(connection.getInputStream()));
//            StringBuilder builder = new StringBuilder();
//            String line;
//            while ((line = reader.readLine()) != null) {
//                builder.append(line);
//            }
//
//            JsonObject object = new Gson().fromJson(builder.toString(), JsonObject.class);
//            JsonArray array = object.getAsJsonArray("items");
//            List<ItemStack> items = new ArrayList<>();
//            for (JsonElement obj : array) {
//                JsonObject item = obj.getAsJsonObject();
//                ResourceLocation rl = new ResourceLocation("minecraft", item.get("material").getAsString().toLowerCase());
//                if (rl.toString().equals("minecraft:skull_item")) {
//                    rl = new ResourceLocation("minecraft", "player_head");
//                }
//
//                ItemStack i = new ItemStack(BuiltInRegistries.ITEM.get(rl));
//                if (i.getItem() == Items.PLAYER_HEAD && item.has("skin")) {
//                    String base64Skin = item.get("skin").getAsString();
//
//                    GameProfile profile = new GameProfile(UUID.randomUUID(), null);
//                    profile.getProperties().put("textures", new Property("textures", base64Skin));
//                    CompoundTag tag = new CompoundTag();
//                    tag.put("SkullOwner", NbtUtils.writeGameProfile(new CompoundTag(), profile));
//                    i.setTag(tag);
//                }
//                i.setHoverName(Component.literal(item.get("name").getAsString()));
//                if (item.has("color") && i.getItem().toString().toLowerCase().contains("leather")) {
//                    int red = Integer.parseInt(item.get("color").getAsString().split(",")[0]);
//                    int green = Integer.parseInt(item.get("color").getAsString().split(",")[1]);
//                    int blue = Integer.parseInt(item.get("color").getAsString().split(",")[2]);
//                    ((DyeableLeatherItem) i.getItem()).setColor(i, new Color(red, green, blue).getRGB());
//                }
//                items.add(i);
//            }
//
//            for (ItemStack toAdd : items) {
//                if (toAdd.isEmpty()) continue;
//                SKYBLOCK_ITEMS.add(toAdd);
//            }
//        } catch (IOException ignored) {
//
//        }
//        return SKYBLOCK_ITEMS;
        return NonNullList.of(Items.SPRUCE_WOOD.getDefaultInstance());
    }

    public static NonNullList<ItemStack> bedwars() {
        Constants.LOG.debug(String.valueOf(RenderSystem.maxSupportedTextureSize()));
//        TextureAtlas atlas = Minecraft.getInstance().getModelManager().getAtlas(TextureAtlas.LOCATION_BLOCKS);
//        Constants.LOG.debug(atl);
        if (!BEDWAR_ITEMS.isEmpty()) {
            return BEDWAR_ITEMS;
        }
        ItemStack red_helmet = new ItemStack(Items.LEATHER_HELMET);
        ((DyeableLeatherItem) red_helmet.getItem()).setColor(red_helmet, 16711680);
        ItemStack red_chestplate = new ItemStack(Items.LEATHER_CHESTPLATE);
        ((DyeableLeatherItem) red_chestplate.getItem()).setColor(red_chestplate, 16711680);
        ItemStack red_leggings = new ItemStack(Items.LEATHER_LEGGINGS);
        ((DyeableLeatherItem) red_leggings.getItem()).setColor(red_leggings, 16711680);
        ItemStack red_boots = new ItemStack(Items.LEATHER_BOOTS);
        ((DyeableLeatherItem) red_boots.getItem()).setColor(red_boots, 16711680);
        BEDWAR_ITEMS.add(red_helmet);
        BEDWAR_ITEMS.add(red_chestplate);
        BEDWAR_ITEMS.add(red_leggings);
        BEDWAR_ITEMS.add(red_boots);
        // blue armor
        ItemStack blue_helmet = new ItemStack(Items.LEATHER_HELMET);
        ((DyeableLeatherItem) blue_helmet.getItem()).setColor(blue_helmet, 255);
        ItemStack blue_chestplate = new ItemStack(Items.LEATHER_CHESTPLATE);
        ((DyeableLeatherItem) blue_chestplate.getItem()).setColor(blue_chestplate, 255);
        ItemStack blue_leggings = new ItemStack(Items.LEATHER_LEGGINGS);
        ((DyeableLeatherItem) blue_leggings.getItem()).setColor(blue_leggings, 255);
        ItemStack blue_boots = new ItemStack(Items.LEATHER_BOOTS);
        ((DyeableLeatherItem) blue_boots.getItem()).setColor(blue_boots, 255);

        BEDWAR_ITEMS.add(blue_helmet);
        BEDWAR_ITEMS.add(blue_chestplate);
        BEDWAR_ITEMS.add(blue_leggings);
        BEDWAR_ITEMS.add(blue_boots);

        // green armor
        ItemStack green_helmet = new ItemStack(Items.LEATHER_HELMET);
        ((DyeableLeatherItem) green_helmet.getItem()).setColor(green_helmet, 32768);
        ItemStack green_chestplate = new ItemStack(Items.LEATHER_CHESTPLATE);
        ((DyeableLeatherItem) green_chestplate.getItem()).setColor(green_chestplate, 32768);
        ItemStack green_leggings = new ItemStack(Items.LEATHER_LEGGINGS);
        ((DyeableLeatherItem) green_leggings.getItem()).setColor(green_leggings, 32768);
        ItemStack green_boots = new ItemStack(Items.LEATHER_BOOTS);
        ((DyeableLeatherItem) green_boots.getItem()).setColor(green_boots, 32768);

        BEDWAR_ITEMS.add(green_helmet);
        BEDWAR_ITEMS.add(green_chestplate);
        BEDWAR_ITEMS.add(green_leggings);
        BEDWAR_ITEMS.add(green_boots);

        // yellow armor
        ItemStack yellow_helmet = new ItemStack(Items.LEATHER_HELMET);
        ((DyeableLeatherItem) yellow_helmet.getItem()).setColor(yellow_helmet, 16776960);
        ItemStack yellow_chestplate = new ItemStack(Items.LEATHER_CHESTPLATE);
        ((DyeableLeatherItem) yellow_chestplate.getItem()).setColor(yellow_chestplate, 16776960);
        ItemStack yellow_leggings = new ItemStack(Items.LEATHER_LEGGINGS);
        ((DyeableLeatherItem) yellow_leggings.getItem()).setColor(yellow_leggings, 16776960);
        ItemStack yellow_boots = new ItemStack(Items.LEATHER_BOOTS);
        ((DyeableLeatherItem) yellow_boots.getItem()).setColor(yellow_boots, 16776960);

        BEDWAR_ITEMS.add(yellow_helmet);
        BEDWAR_ITEMS.add(yellow_chestplate);
        BEDWAR_ITEMS.add(yellow_leggings);
        BEDWAR_ITEMS.add(yellow_boots);

        // aqua armor
        ItemStack aqua_helmet = new ItemStack(Items.LEATHER_HELMET);
        ((DyeableLeatherItem) aqua_helmet.getItem()).setColor(aqua_helmet, 65535);
        ItemStack aqua_chestplate = new ItemStack(Items.LEATHER_CHESTPLATE);
        ((DyeableLeatherItem) aqua_chestplate.getItem()).setColor(aqua_chestplate, 65535);
        ItemStack aqua_leggings = new ItemStack(Items.LEATHER_LEGGINGS);
        ((DyeableLeatherItem) aqua_leggings.getItem()).setColor(aqua_leggings, 65535);
        ItemStack aqua_boots = new ItemStack(Items.LEATHER_BOOTS);
        ((DyeableLeatherItem) aqua_boots.getItem()).setColor(aqua_boots, 65535);

        BEDWAR_ITEMS.add(aqua_helmet);
        BEDWAR_ITEMS.add(aqua_chestplate);
        BEDWAR_ITEMS.add(aqua_leggings);
        BEDWAR_ITEMS.add(aqua_boots);

        // white armor
        ItemStack white_helmet = new ItemStack(Items.LEATHER_HELMET);
        ((DyeableLeatherItem) white_helmet.getItem()).setColor(white_helmet, 16776960);
        ItemStack white_chestplate = new ItemStack(Items.LEATHER_CHESTPLATE);
        ((DyeableLeatherItem) white_chestplate.getItem()).setColor(white_chestplate, 16776960);
        ItemStack white_leggings = new ItemStack(Items.LEATHER_LEGGINGS);
        ((DyeableLeatherItem) white_leggings.getItem()).setColor(white_leggings, 16776960);
        ItemStack white_boots = new ItemStack(Items.LEATHER_BOOTS);
        ((DyeableLeatherItem) white_boots.getItem()).setColor(white_boots, 16776960);

        BEDWAR_ITEMS.add(white_helmet);
        BEDWAR_ITEMS.add(white_chestplate);
        BEDWAR_ITEMS.add(white_leggings);
        BEDWAR_ITEMS.add(white_boots);

        // pink armor
        ItemStack pink_helmet = new ItemStack(Items.LEATHER_HELMET);
        ((DyeableLeatherItem) pink_helmet.getItem()).setColor(pink_helmet, 8388736);
        ItemStack pink_chestplate = new ItemStack(Items.LEATHER_CHESTPLATE);
        ((DyeableLeatherItem) pink_chestplate.getItem()).setColor(pink_chestplate, 8388736);
        ItemStack pink_leggings = new ItemStack(Items.LEATHER_LEGGINGS);
        ((DyeableLeatherItem) pink_leggings.getItem()).setColor(pink_leggings, 8388736);
        ItemStack pink_boots = new ItemStack(Items.LEATHER_BOOTS);
        ((DyeableLeatherItem) pink_boots.getItem()).setColor(pink_boots, 8388736);

        BEDWAR_ITEMS.add(pink_helmet);
        BEDWAR_ITEMS.add(pink_chestplate);
        BEDWAR_ITEMS.add(pink_leggings);
        BEDWAR_ITEMS.add(pink_boots);

        // gray armor
        ItemStack gray_helmet = new ItemStack(Items.LEATHER_HELMET);
        ((DyeableLeatherItem) gray_helmet.getItem()).setColor(gray_helmet, 8421504);
        ItemStack gray_chestplate = new ItemStack(Items.LEATHER_CHESTPLATE);
        ((DyeableLeatherItem) gray_chestplate.getItem()).setColor(gray_chestplate, 8421504);
        ItemStack gray_leggings = new ItemStack(Items.LEATHER_LEGGINGS);
        ((DyeableLeatherItem) gray_leggings.getItem()).setColor(gray_leggings, 8421504);
        ItemStack gray_boots = new ItemStack(Items.LEATHER_BOOTS);
        ((DyeableLeatherItem) gray_boots.getItem()).setColor(gray_boots, 8421504);

        BEDWAR_ITEMS.add(gray_helmet);
        BEDWAR_ITEMS.add(gray_chestplate);
        BEDWAR_ITEMS.add(gray_leggings);
        BEDWAR_ITEMS.add(gray_boots);
        return BEDWAR_ITEMS;
    }
}
