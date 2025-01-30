package com.nyfaria.newnpcmod.network.packets.s2c;

import com.nyfaria.newnpcmod.Constants;
import com.nyfaria.newnpcmod.api.CustomSkinManager;
import com.nyfaria.newnpcmod.api.SkinDownloader;
import com.nyfaria.newnpcmod.client.screens.NPCScreen;
import commonnetwork.networking.data.PacketContext;
import commonnetwork.networking.data.Side;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

public record SkinFromPlayerPacketS2C(String name, String textureUrl) {
    public static final ResourceLocation LOCATION = new ResourceLocation(Constants.MODID, "skin_from_player_s2c");


    public static SkinFromPlayerPacketS2C decode(FriendlyByteBuf buf) {
        return new SkinFromPlayerPacketS2C(buf.readUtf(), buf.readUtf());
    }

    public static void handle(PacketContext<SkinFromPlayerPacketS2C> ctx) {
        if (Side.CLIENT.equals(ctx.side())) {
            try {
                CustomSkinManager.getOrCreateSkinTexture(ctx.message().name, SkinDownloader.getTextureBufferFromURL(ctx.message().textureUrl));
                if (Minecraft.getInstance().screen instanceof NPCScreen) {
                    ((NPCScreen) Minecraft.getInstance().screen).entity.setTexture(ctx.message().textureUrl);
                    NPCScreen.getNpcData().setCachedSkinData(SkinDownloader.getTextureBufferFromURL(ctx.message().textureUrl));
                    ((NPCScreen) Minecraft.getInstance().screen).skinSelectionWidget.rebuild();
                }
            } catch (Exception ignored) {
            }
        }
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeUtf(name);
        buf.writeUtf(textureUrl);
    }
}
