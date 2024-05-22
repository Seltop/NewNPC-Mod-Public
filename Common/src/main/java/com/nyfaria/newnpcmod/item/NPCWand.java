package com.nyfaria.newnpcmod.item;

import com.nyfaria.newnpcmod.client.CommonClientClass;
import com.nyfaria.newnpcmod.client.screens.NPCFinderScreen;
import com.nyfaria.newnpcmod.client.screens.NPCScreen;
import com.nyfaria.newnpcmod.entity.NPCEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

public class NPCWand extends Item {
    public NPCWand(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand interactionHand) {
        if(level.isClientSide){
            CommonClientClass.openNPCFinderScreen();
            return InteractionResultHolder.sidedSuccess(player.getItemInHand(interactionHand), level.isClientSide());
        }
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(interactionHand), level.isClientSide());
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if(context.getLevel().isClientSide){
            BlockPos pos = context.getClickedPos();
            if(context.getClickedFace() == Direction.UP){
                pos = pos.above();
            } else if(context.getClickedFace() == Direction.DOWN){
                pos = pos.below();
            } else if(context.getClickedFace() == Direction.NORTH){
                pos = pos.north();
            } else if(context.getClickedFace() == Direction.SOUTH){
                pos = pos.south();
            } else if(context.getClickedFace() == Direction.EAST){
                pos = pos.east();
            } else if(context.getClickedFace() == Direction.WEST){
                pos = pos.west();
            }
            CommonClientClass.openNPCScreen(pos.getCenter().add(0,-.5,0));
            return InteractionResult.SUCCESS;
        }
        return super.useOn(context);
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player $$1, LivingEntity livingEntity, InteractionHand $$3) {
        if(livingEntity instanceof NPCEntity){
            if(livingEntity.level().isClientSide){
                CommonClientClass.openNPCScreen(livingEntity.position(),((NPCEntity) livingEntity).getNpcId(),((NPCEntity) livingEntity).getNpcData());
            }
            return InteractionResult.SUCCESS;
        }
        return super.interactLivingEntity(stack, $$1, livingEntity, $$3);
    }
}
