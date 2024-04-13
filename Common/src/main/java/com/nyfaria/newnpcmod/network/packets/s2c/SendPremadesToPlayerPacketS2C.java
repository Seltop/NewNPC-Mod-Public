package com.nyfaria.newnpcmod.network.packets.s2c;

import com.nyfaria.newnpcmod.api.NPCData;
import com.nyfaria.newnpcmod.client.CommonClientClass;
import com.nyfaria.newnpcmod.Constants;
import commonnetwork.networking.data.PacketContext;
import commonnetwork.networking.data.Side;
import it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;

public record SendPremadesToPlayerPacketS2C(Object2ObjectMap<String,NPCData> data){
    public static final ResourceLocation LOCATION = new ResourceLocation(Constants.MODID, "send_premades_to_player_s2c");


    public static SendPremadesToPlayerPacketS2C decode(FriendlyByteBuf buf) {
        CompoundTag dataTag = buf.readNbt();
        Object2ObjectMap<String,NPCData> data = new Object2ObjectOpenHashMap<>();
        for (String key : dataTag.getAllKeys()) {
            NPCData npcData = new NPCData();
            npcData.deserialize(dataTag.getCompound(key));
            data.put(key,npcData);
        }
        return new SendPremadesToPlayerPacketS2C(data);
    }

    public static void handle(PacketContext<SendPremadesToPlayerPacketS2C> ctx)  {
        if (Side.CLIENT.equals(ctx.side())) {
            try {
                CommonClientClass.DATA_STORE = ctx.message().data();
            } catch (Exception ignored) {
            }
        }
    }

    public void encode(FriendlyByteBuf buf) {
        CompoundTag dataTag = new CompoundTag();
        data.forEach((s, npcData) -> dataTag.put(s, npcData.serialize()));
        buf.writeNbt(dataTag);
    }
}
