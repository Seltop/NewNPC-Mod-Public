package com.nyfaria.newnpcmod.network.packets.c2s;

import com.nyfaria.newnpcmod.api.NPCManager;
import com.nyfaria.newnpcmod.Constants;
import commonnetwork.networking.data.PacketContext;
import commonnetwork.networking.data.Side;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

public record DeleteNPCC2S(int pos) {
    public static final ResourceLocation LOCATION = new ResourceLocation(Constants.MODID, "delete_npc_c2s");


    public static DeleteNPCC2S decode(FriendlyByteBuf buf) {
        return new DeleteNPCC2S(buf.readInt());
    }

    public static void handle(PacketContext<DeleteNPCC2S> ctx)  {
        if (!Side.CLIENT.equals(ctx.side())) {
            try {
                Entity entity = ctx.sender().level().getEntity(ctx.message().pos);
                boolean exists = entity != null;
                NPCManager.removeExisting(ctx.message().pos, ctx.sender().level(), exists);
            } catch (Exception ignored) {
            }
        }
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeInt(pos);
    }
}
