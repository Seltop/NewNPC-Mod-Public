package com.nyfaria.newnpcmod.network.packets.s2c;

import com.nyfaria.newnpcmod.Constants;
import com.nyfaria.newnpcmod.api.NPCData;
import com.nyfaria.newnpcmod.client.CommonClientClass;
import commonnetwork.networking.data.PacketContext;
import commonnetwork.networking.data.Side;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

public record SendExistingToPlayerPacketS2C(Int2ObjectMap<NPCData> data){
    public static final ResourceLocation LOCATION = new ResourceLocation(Constants.MODID, "send_existing_to_player_packet_s2c");


    public static SendExistingToPlayerPacketS2C decode(FriendlyByteBuf buf) {
        CompoundTag dataTag = buf.readNbt();
        Int2ObjectMap<NPCData> data = new Int2ObjectOpenHashMap<>();
        for (String key : dataTag.getAllKeys()) {
            NPCData npcData = new NPCData();
            npcData.deserialize(dataTag.getCompound(key));
            data.put(Integer.parseInt(key),npcData);
        }
        return new SendExistingToPlayerPacketS2C(data);
    }

    public static void handle(PacketContext<SendExistingToPlayerPacketS2C> ctx)  {
        if (Side.CLIENT.equals(ctx.side())) {
            try {
                CommonClientClass.EXISTING_NPCS = ctx.message().data();
            } catch (Exception ignored) {
            }
        }
    }

    public void encode(FriendlyByteBuf buf) {
        CompoundTag dataTag = new CompoundTag();
        data.forEach((s, npcData) -> dataTag.put(s+"", npcData.serialize()));
        buf.writeNbt(dataTag);
    }
}
