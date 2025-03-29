package com.nyfaria.newnpcmod.network.packets.c2s;

import com.nyfaria.newnpcmod.CommonClass;
import com.nyfaria.newnpcmod.Constants;
import commonnetwork.networking.data.PacketContext;
import commonnetwork.networking.data.Side;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

public record SetTPToPointC2S() {
    public static final ResourceLocation LOCATION = new ResourceLocation(Constants.MODID, "set_tp_to_point_c2s");


    public static SetTPToPointC2S decode(FriendlyByteBuf buf) {
        return new SetTPToPointC2S();
    }

    public static void handle(PacketContext<SetTPToPointC2S> ctx) {
        if (!Side.CLIENT.equals(ctx.side())) {
            ServerPlayer player = ctx.sender();
            CommonClass.POSITION_POINTS.put(player.getUUID(), CommonClass.PositionPoint.from(player));
            player.sendSystemMessage(Component.translatable("message." + Constants.MODID + ".set_tp_point"), true);
        }
    }

    public void encode(FriendlyByteBuf buf) {
    }
}
