package com.nyfaria.newnpcmod.item;

import com.nyfaria.newnpcmod.api.NPCManager;
import com.nyfaria.newnpcmod.entity.NPCEntity;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class NPCRotator extends Item {
    public NPCRotator(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack itemStack, Player player, LivingEntity livingEntity, InteractionHand interactionHand) {
        if(livingEntity instanceof NPCEntity entity){
            if (player.isShiftKeyDown()) {
                entity.setRotatorTargetHeadOnly(!entity.isRotatorTargetHeadOnly());
            }

            if(entity.getRotatorTarget() != null && !player.isShiftKeyDown()){
                NPCManager.updateExisting(entity.getNpcId(), entity.blockPosition(), entity.getNpcData(), player.level(), true);
                entity.setRotatorTarget(null);
                return InteractionResult.SUCCESS;
            }
            entity.setRotatorTarget(player.getUUID());
            return InteractionResult.SUCCESS;
        }
        return super.interactLivingEntity(itemStack, player, livingEntity, interactionHand);
    }
}
