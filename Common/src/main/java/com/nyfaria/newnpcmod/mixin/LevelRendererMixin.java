package com.nyfaria.newnpcmod.mixin;

import com.google.common.collect.Lists;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.vertex.PoseStack;
import com.nyfaria.newnpcmod.client.screenshot.ScreenShotManager;
import com.nyfaria.newnpcmod.entity.NPCEntity;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

import javax.annotation.Nullable;
import java.awt.*;

@Mixin(LevelRenderer.class)
public class LevelRendererMixin {


    @Shadow @Nullable private ClientLevel level;

    @Shadow @Final private EntityRenderDispatcher entityRenderDispatcher;

    @Inject(method ="renderLevel", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel;entitiesForRendering()Ljava/lang/Iterable;"/*, ordinal = 11*/))
    public void renderLevelMixin(PoseStack $$0, float $$1, long $$2, boolean $$3, Camera $$4, GameRenderer $$5, LightTexture $$6, Matrix4f $$7, CallbackInfo ci) {
        if (!ScreenShotManager.IS_RENDERING_SKY) {
            Color color = ScreenShotManager.SKY_COLOR;
            GlStateManager._clearColor(color.getRed() / 255f, color.getGreen() / 255f, color.getBlue() / 255f, 1f);
            GlStateManager._clear(GL11.GL_COLOR_BUFFER_BIT, false);
        }
    }
    @Inject(method = "renderClouds", at = @At("HEAD"), cancellable = true)
    public void dontRenderClouds(PoseStack $$0, Matrix4f $$1, float $$2, double $$3, double $$4, double $$5, CallbackInfo ci) {
        if(!ScreenShotManager.IS_RENDERING_SKY) {
            ci.cancel();
        }
    }
    @Inject(method = "renderLevel", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/profiling/ProfilerFiller;popPush(Ljava/lang/String;)V", ordinal = 3), locals = LocalCapture.CAPTURE_FAILHARD)
    public void renderLevelMixin2(PoseStack $$0, float $$1, long $$2, boolean $$3, Camera $$4, GameRenderer $$5, LightTexture $$6, Matrix4f $$7, CallbackInfo ci, ProfilerFiller filler, Vec3 pos, double d0, double d1, double d2, Matrix4f m4f, boolean flag, Frustum frust) {
        if(!ScreenShotManager.SCREENSHOTTING) {
            ScreenShotManager.VISIBLE_NPCS = Lists.newArrayList(level.entitiesForRendering()).stream().filter(entity -> {
                return entity instanceof NPCEntity && entityRenderDispatcher.shouldRender(entity, frust, pos.x(), pos.y(), pos.z());
            }).toList();
            ScreenShotManager.VISIBLE_NPC_COUNT = ScreenShotManager.VISIBLE_NPCS.size();
        }
    }
}
