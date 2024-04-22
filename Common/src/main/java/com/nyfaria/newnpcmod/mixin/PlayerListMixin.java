package com.nyfaria.newnpcmod.mixin;

import com.nyfaria.newnpcmod.api.NPCManager;
import com.nyfaria.newnpcmod.client.CommonClientClass;
import net.minecraft.network.Connection;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.io.IOException;

@Mixin(PlayerList.class)
public class PlayerListMixin {

    @Inject(method = "placeNewPlayer", at = @At("TAIL"))
    private void placeNewPlayer(Connection $$0, ServerPlayer player, CallbackInfo ci) {
        NPCManager.loadPreMades(player.serverLevel(), player);
        NPCManager.sendExistingToPlayer(player);
//        try {
//            CommonClientClass.runTimeDataFix();
//        } catch (IOException e) {
//            throw new RuntimeException(e);
//        }
    }
}
