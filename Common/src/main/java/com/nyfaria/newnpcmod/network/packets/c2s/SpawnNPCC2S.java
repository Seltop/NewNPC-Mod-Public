package com.nyfaria.newnpcmod.network.packets.c2s;

import com.nyfaria.newnpcmod.api.NPCData;
import com.nyfaria.newnpcmod.api.NPCManager;
import com.nyfaria.newnpcmod.entity.NPCEntity;
import com.nyfaria.newnpcmod.init.EntityInit;
import com.nyfaria.newnpcmod.Constants;
import commonnetwork.networking.data.PacketContext;
import commonnetwork.networking.data.Side;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

public record SpawnNPCC2S(Vec3 pos, NPCData playerName) {
    public static final ResourceLocation LOCATION = new ResourceLocation(Constants.MODID, "spawn_npc_c2s");


    public static SpawnNPCC2S decode(FriendlyByteBuf buf) {
        NPCData data = new NPCData();
        data.deserialize(buf.readNbt());
        return new SpawnNPCC2S(new Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble()), data);
    }

    public static void handle(PacketContext<SpawnNPCC2S> ctx)  {
        if (!Side.CLIENT.equals(ctx.side())) {
            try {
                NPCEntity entity = EntityInit.NPC.get().create(ctx.sender().level());
                entity.getEntityData().set(NPCEntity.NPC_ID, NPCManager.getNextId());
                entity.getEntityData().set(NPCEntity.NPC_DATA, ctx.message().playerName);
                entity.setPos(ctx.message().pos.x + ctx.message().playerName.getxTrans(), ctx.message().pos.y + ctx.message().playerName.getyTrans(), ctx.message().pos.z + ctx.message().playerName.getzTrans());
                ctx.sender().level().addFreshEntity(entity);
                NPCManager.addExisting(entity.getNpcId(), entity.blockPosition(), ctx.message().playerName, ctx.sender().level());
            } catch (Exception ignored) {
            }
        }
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeNbt(playerName.serialize());
        buf.writeDouble(pos.x);
        buf.writeDouble(pos.y);
        buf.writeDouble(pos.z);
    }
}
