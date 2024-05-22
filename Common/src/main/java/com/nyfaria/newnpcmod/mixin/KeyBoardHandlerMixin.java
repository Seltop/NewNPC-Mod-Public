package com.nyfaria.newnpcmod.mixin;

import com.nyfaria.newnpcmod.client.screenshot.ScreenShotManager;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardHandler.class)
public class KeyBoardHandlerMixin {
    @Inject(method = "keyPress", at = @At("HEAD"), cancellable = true)
    public void onMove(long $$0, int $$1, int $$2, int $$3, int $$4, CallbackInfo ci) {
        if(ScreenShotManager.SCREENSHOTTING) {
            ci.cancel();
        }
    }

}
