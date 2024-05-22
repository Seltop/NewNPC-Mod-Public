package com.nyfaria.newnpcmod.mixin;

import com.nyfaria.newnpcmod.client.screenshot.ScreenShotManager;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public class MouseHandlerMixin {
    @Inject(method = "onMove", at = @At("HEAD"), cancellable = true)
    public void onMove(long $$0, double $$1, double $$2, CallbackInfo ci) {
        if(ScreenShotManager.SCREENSHOTTING) {
            ci.cancel();
        }
    }
    @Inject(method = "onPress", at = @At("HEAD"), cancellable = true)
    public void onMove(long $$0, int $$1, int $$2, int $$3, CallbackInfo ci) {
        if(ScreenShotManager.SCREENSHOTTING) {
            ci.cancel();
        }
    }

}
