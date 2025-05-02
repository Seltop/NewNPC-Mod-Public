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
        Int2ObjectMap<NPCData> data = new Int2ObjectOpenHashMap<>();

//        CompoundTag dataTag = buf.readNbt();
//        for (String key : dataTag.getAllKeys()) {
//            NPCData npcData = new NPCData();
//            npcData.deserialize(dataTag.getCompound(key));
//            data.put(Integer.parseInt(key),npcData);
//        }

        int size = buf.readInt();
        int chunks = size / 10;

        if (size % 10 != 0) {
            chunks++;
        }

        try {
            for (int i = 0; i < chunks; i++) {
                CompoundTag dataTag = buf.readNbt();
                for (String key : dataTag.getAllKeys()) {
                    NPCData npcData = new NPCData();
                    npcData.deserialize(dataTag.getCompound(key));
                    data.put(Integer.parseInt(key), npcData);
                }
            }
        } catch (Exception e) {
	        Constants.LOG.error("Error decoding SendExistingToPlayerPacketS2C: {}", e.getMessage());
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
        // CompoundTag dataTag = new CompoundTag();
        // data.forEach((s, npcData) -> dataTag.put(s+"", npcData.serialize()));
        // buf.writeNbt(dataTag);
        // split up into 10 data chunks
        int chunks = data.size() / 10;

        if (data.size() % 10 != 0) {
            chunks++;
        }

        try {
            buf.writeInt(data.size());
            for (int i = 0; i < chunks; i++) {
                CompoundTag dataTag = new CompoundTag();
                int start = i * 10;
                int end = Math.min((i + 1) * 10, data.size());
                for (int j = start; j < end; j++) {
                    NPCData npc = data.get(j);
                    if (npc == null) npc = new NPCData();

                    dataTag.put(j + "", npc.serialize());
                }
                buf.writeNbt(dataTag);
            }
        } catch (Exception e) {
	        Constants.LOG.error("Error encoding SendExistingToPlayerPacketS2C: {}", e.getMessage());
        }
    }
}
