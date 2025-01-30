package com.nyfaria.newnpcmod.item;

import com.google.common.collect.Lists;
import com.nyfaria.newnpcmod.api.NPCData;
import com.nyfaria.newnpcmod.api.NPCManager;
import com.nyfaria.newnpcmod.entity.NPCEntity;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class NPCDeactivator extends Item {
    public NPCDeactivator(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if(!level.isClientSide){
            Int2ObjectMap<NPCManager.ExistingNPCs> newMap = new Int2ObjectOpenHashMap<>();
            for(int npc : NPCManager.EXISTING_NPCS.keySet()){
                NPCEntity entity = (NPCEntity) Lists.newArrayList(((ServerLevel)level).getAllEntities().iterator()).stream().filter(entity1 -> entity1 instanceof NPCEntity entity2 && entity2.getNpcId() == npc).findFirst().orElse(null);
                NPCData data = NPCManager.EXISTING_NPCS.get(npc).data();
                BlockPos pos = NPCManager.EXISTING_NPCS.get(npc).pos();
                if(data != null){
                    data.setActivated(true);
                }
                if(entity != null){
                    entity.getNpcData().setActivated(true);
                }
                newMap.put(npc,new NPCManager.ExistingNPCs(data,pos, entity==null));
            }
            NPCManager.EXISTING_NPCS = newMap;
            level.players().forEach(NPCManager::sendExistingToPlayer);
        }
        return super.use(level, player, hand);
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity entity, InteractionHand hand) {
        if(entity.level().isClientSide) {
            if (entity instanceof NPCEntity npc) {
                npc.getNpcData().setActivated(false);
                NPCManager.updateExisting(npc.getNpcId(), npc.blockPosition(), npc.getNpcData(), player.level(), true);
                return InteractionResult.SUCCESS;
            }
        }
        return super.interactLivingEntity(stack, player, entity, hand);
    }
}
