package com.nyfaria.newnpcmod.network.packets.c2s;

import com.nyfaria.newnpcmod.CommonClass;
import com.nyfaria.newnpcmod.api.NPCManager;
import com.nyfaria.newnpcmod.Constants;
import commonnetwork.networking.data.PacketContext;
import commonnetwork.networking.data.Side;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

public record TPToPointC2S() {
    public static final ResourceLocation LOCATION = new ResourceLocation(Constants.MODID, "tp_to_point_c2s");


    public static TPToPointC2S decode(FriendlyByteBuf buf) {
        return new TPToPointC2S();
    }

    public static void handle(PacketContext<TPToPointC2S> ctx)  {
        if (!Side.CLIENT.equals(ctx.side()) && CommonClass.POSITION_POINTS.containsKey(ctx.sender().getUUID())) {
            CommonClass.POSITION_POINTS.get(ctx.sender().getUUID()).execute(ctx.sender());
        }
    }

    public void encode(FriendlyByteBuf buf) {
    }
}
