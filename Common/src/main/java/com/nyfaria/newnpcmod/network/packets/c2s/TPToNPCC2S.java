package com.nyfaria.newnpcmod.network.packets.c2s;

import com.nyfaria.newnpcmod.api.NPCManager;
import com.nyfaria.newnpcmod.Constants;
import commonnetwork.networking.data.PacketContext;
import commonnetwork.networking.data.Side;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

public record TPToNPCC2S(int pos) {
    public static final ResourceLocation LOCATION = new ResourceLocation(Constants.MODID, "tp_to_npc_c2s");


    public static TPToNPCC2S decode(FriendlyByteBuf buf) {
        return new TPToNPCC2S(buf.readInt());
    }

    public static void handle(PacketContext<TPToNPCC2S> ctx)  {
        if (!Side.CLIENT.equals(ctx.side())) {
            BlockPos pos = NPCManager.EXISTING_NPCS.get(ctx.message().pos()).pos();
            ctx.sender().teleportTo(pos.getX(), pos.getY(), pos.getZ());
            ctx.sender().hurtMarked = true;
        }
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeInt(pos);
    }
}
