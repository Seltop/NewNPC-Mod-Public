package com.nyfaria.newnpcmod.item;

import com.nyfaria.newnpcmod.client.screens.NPCFinderScreen;
import com.nyfaria.newnpcmod.client.screens.NPCScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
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
            Minecraft.getInstance().setScreen(new NPCFinderScreen());
            return InteractionResultHolder.sidedSuccess(player.getItemInHand(interactionHand), level.isClientSide());
        }
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(interactionHand), level.isClientSide());
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if(context.getLevel().isClientSide){
            Minecraft.getInstance().setScreen(new NPCScreen(context.getClickLocation()));
            return InteractionResult.SUCCESS;
        }
        return super.useOn(context);
    }
}
