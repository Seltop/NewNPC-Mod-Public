package com.nyfaria.newnpcmod.network.packets.c2s;

import com.nyfaria.newnpcmod.Constants;
import com.nyfaria.newnpcmod.api.SkinDownloader;
import com.nyfaria.newnpcmod.network.packets.s2c.SkinFromPlayerPacketS2C;
import commonnetwork.api.Network;
import commonnetwork.networking.data.PacketContext;
import commonnetwork.networking.data.Side;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

public record SkinFromPlayerPacketC2S(String storedName, String playerName) {
    public static final ResourceLocation LOCATION = new ResourceLocation(Constants.MODID, "skin_from_player_c2s");


    public static SkinFromPlayerPacketC2S decode(FriendlyByteBuf buf) {
        return new SkinFromPlayerPacketC2S(buf.readUtf(),buf.readUtf());
    }

    public static void handle(PacketContext<SkinFromPlayerPacketC2S> ctx) {
        if (!Side.CLIENT.equals(ctx.side())) {
            try {
                String skinURL = SkinDownloader.getSkinFromUserName(ctx.message().playerName, ctx.sender().server);
                Network.getNetworkHandler().sendToClient(new SkinFromPlayerPacketS2C(ctx.message().storedName, skinURL), ctx.sender());
            } catch (Exception ignored) {
                Constants.LOG.debug(ignored.getMessage());
            }
        }
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeUtf(storedName);
        buf.writeUtf(playerName);
    }
}
