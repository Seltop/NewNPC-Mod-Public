package com.nyfaria.newnpcmod.item;

import com.nyfaria.newnpcmod.api.NPCManager;
import com.nyfaria.newnpcmod.entity.NPCEntity;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class NPCDelete extends Item {

	public NPCDelete(Properties pProperties) {
		super(pProperties);
	}

	@Override
	public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity entity, InteractionHand hand) {
		if(!entity.level().isClientSide) {
			if (entity instanceof NPCEntity npc) {
				npc.discard();
				return InteractionResult.SUCCESS;
			}
		}
		return super.interactLivingEntity(stack, player, entity, hand);
	}
}
