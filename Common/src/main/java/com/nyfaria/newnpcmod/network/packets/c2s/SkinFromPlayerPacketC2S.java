package com.nyfaria.newnpcmod.network.packets.c2s;

import com.nyfaria.newnpcmod.Constants;
import com.nyfaria.newnpcmod.api.SkinDownloader;
import com.nyfaria.newnpcmod.network.packets.s2c.SkinFromPlayerPacketS2C;
import commonnetwork.api.Network;
import commonnetwork.networking.data.PacketContext;
import commonnetwork.networking.data.Side;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

public record SkinFromPlayerPacketC2S(String storedName, String playerName, boolean isURL) {
    public static final ResourceLocation LOCATION = new ResourceLocation(Constants.MODID, "skin_from_player_c2s");


    public static SkinFromPlayerPacketC2S decode(FriendlyByteBuf buf) {
        return new SkinFromPlayerPacketC2S(buf.readUtf(), buf.readUtf(), buf.readBoolean());
    }

    public static void handle(PacketContext<SkinFromPlayerPacketC2S> ctx) {
        if (!Side.CLIENT.equals(ctx.side())) {
            try {
                String skinURL = ctx.message().isURL ? null : SkinDownloader.getSkinFromUserName(ctx.message().playerName, ctx.sender().server);
                ctx.sender().level().players().forEach(player ->
                        Network.getNetworkHandler().sendToClient(new SkinFromPlayerPacketS2C(ctx.message().storedName, ctx.message().isURL ? ctx.message().playerName : skinURL), (ServerPlayer) player)
                );

            } catch (Exception ignored) {
                Constants.LOG.debug(ignored.getMessage());
            }
        }
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeUtf(storedName);
        buf.writeUtf(playerName);
        buf.writeBoolean(isURL);
    }
}
