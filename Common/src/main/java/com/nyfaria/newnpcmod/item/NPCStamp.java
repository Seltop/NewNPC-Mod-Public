package com.nyfaria.newnpcmod.item;

import com.nyfaria.newnpcmod.api.NPCData;
import com.nyfaria.newnpcmod.api.NPCManager;
import com.nyfaria.newnpcmod.entity.NPCEntity;
import com.nyfaria.newnpcmod.init.EntityInit;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;

public class NPCStamp extends Item {
    public NPCStamp(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if(context.getLevel().isClientSide)
            return InteractionResult.SUCCESS;
        if(context.getHand()!=InteractionHand.MAIN_HAND)
            return InteractionResult.SUCCESS;
        ItemStack stack = context.getItemInHand();
        if(stack.hasTag() && stack.getTag().contains("npcData")) {
            NPCEntity entity = EntityInit.NPC.get().create(context.getLevel());
            NPCData npcData = new NPCData();
            npcData.deserialize(stack.getOrCreateTag().getCompound("npcData"));
            if(context.getPlayer().isShiftKeyDown()){
                npcData.setxTrans(context.getClickLocation().x());
                npcData.setyTrans(context.getClickLocation().y());
                npcData.setzTrans(context.getClickLocation().z());
            } else {
                npcData.setxTrans(BlockPos.containing(context.getClickLocation()).getCenter().x());
                npcData.setyTrans(context.getClickLocation().y());
                npcData.setzTrans(BlockPos.containing(context.getClickLocation()).getCenter().z());
            }
            entity.getEntityData().set(NPCEntity.NPC_DATA, npcData);
            entity.setPos(npcData.getxTrans(), npcData.getyTrans(), npcData.getzTrans());
            entity.setNpcId(NPCManager.getNextId());
            NPCManager.addExisting(entity.getNpcId(), entity.blockPosition(),npcData,context.getLevel());
            context.getLevel().addFreshEntity(entity);
            return InteractionResult.SUCCESS;
        }
        return super.useOn(context);
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if(player.level().isClientSide)
            return InteractionResult.sidedSuccess(player.level().isClientSide);
        if(hand!=InteractionHand.MAIN_HAND)
            return InteractionResult.PASS;
        if(target instanceof NPCEntity entity){
            CompoundTag tag = entity.getNpcData().serialize();
            if(player.getMainHandItem().hasTag()){
                player.getMainHandItem().getTag().put("npcData",tag);
            } else {
                player.getMainHandItem().setTag(new CompoundTag());
                player.getMainHandItem().getTag().put("npcData", tag);
            }
            return InteractionResult.CONSUME;
        }
        return super.interactLivingEntity(stack, player, target, hand);
    }
}
