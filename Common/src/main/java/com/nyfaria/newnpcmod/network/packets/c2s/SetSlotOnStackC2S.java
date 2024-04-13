package com.nyfaria.newnpcmod.network.packets.c2s;

import com.nyfaria.newnpcmod.api.NPCData;
import com.nyfaria.newnpcmod.entity.NPCEntity;
import com.nyfaria.newnpcmod.init.EntityInit;
import com.nyfaria.newnpcmod.Constants;
import commonnetwork.networking.data.PacketContext;
import commonnetwork.networking.data.Side;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

public record SetSlotOnStackC2S(String slot, String name) {
    public static final ResourceLocation LOCATION = new ResourceLocation(Constants.MODID, "set_slot_on_stack_c2s");


    public static SetSlotOnStackC2S decode(FriendlyByteBuf buf) {
        return new SetSlotOnStackC2S(buf.readUtf(), buf.readUtf());
    }

    public static void handle(PacketContext<SetSlotOnStackC2S> ctx)  {
        if (!Side.CLIENT.equals(ctx.side())) {
            ctx.sender().getMainHandItem().getOrCreateTag().putString(ctx.message().slot(), ctx.message().name());
        }
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeUtf(slot);
        buf.writeUtf(name);
    }
}
