package com.nyfaria.newnpcmod.network.packets.c2s;

import com.google.common.collect.Lists;
import com.nyfaria.newnpcmod.api.NPCData;
import com.nyfaria.newnpcmod.api.NPCManager;
import com.nyfaria.newnpcmod.api.SkinDownloader;
import com.nyfaria.newnpcmod.entity.NPCEntity;
import com.nyfaria.newnpcmod.Constants;
import commonnetwork.networking.data.PacketContext;
import commonnetwork.networking.data.Side;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;

import java.util.List;

public record UpdateNPCC2S(int id, NPCData npcData) {
    public static final ResourceLocation LOCATION = new ResourceLocation(Constants.MODID, "update_npc_c2s");


    public static UpdateNPCC2S decode(FriendlyByteBuf buf) {
        NPCData data = new NPCData();
        data.deserialize(buf.readNbt());
        return new UpdateNPCC2S(buf.readInt(), data);
    }

    public static void handle(PacketContext<UpdateNPCC2S> ctx)  {
        if (!Side.CLIENT.equals(ctx.side())) {
            try {
                List<Entity> list = Lists.newArrayList(((ServerLevel)ctx.sender().level()).getAllEntities());
                List<Entity> npcList = list.stream().filter(e-> e instanceof NPCEntity npce).toList();
                List<Entity> filtered = npcList.stream().filter(e->  ((NPCEntity)e).getNpcId() == ctx.message().id).toList();
                Entity entity = filtered.isEmpty() ? null : filtered.get(0);
                boolean exists = entity != null;
                if(exists) {
                    NPCData data = ctx.message().npcData;
                    if(data.getSkinUrl() != null) {
                        SkinDownloader.getTextureBufferFromURL(data.getSkinUrl().toString());
                    } else {

                    }
                    entity.getEntityData().set(NPCEntity.NPC_DATA, ctx.message().npcData);
                }
                entity.moveTo(ctx.message().npcData.getxTrans(), ctx.message().npcData.getyTrans(), ctx.message().npcData.getzTrans());


                NPCManager.updateExisting(ctx.message().id, entity.blockPosition(),ctx.message().npcData, ctx.sender().level(), exists);
            } catch (Exception ignored) {
            }
        }
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeNbt(npcData.serialize());
        buf.writeInt(id);
    }
}
