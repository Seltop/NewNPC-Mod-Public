package com.nyfaria.newnpcmod.client.renderers.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.nyfaria.newnpcmod.api.BlockLightGetter;
import com.nyfaria.newnpcmod.api.BodyPartTransforms;
import com.nyfaria.newnpcmod.api.EntityData;
import com.nyfaria.newnpcmod.api.SkinType;
import com.nyfaria.newnpcmod.client.screenshot.ScreenShotManager;
import com.nyfaria.newnpcmod.entity.NPCEntity;
import com.nyfaria.newnpcmod.init.EntityDataInit;
import com.nyfaria.newnpcmod.platform.Services;
import it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HorseModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EnderDragonRenderer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Saddleable;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Objects;

public class NPCRenderer<T extends NPCEntity> extends LivingEntityRenderer<T, EntityModel<T>> {

    EntityRendererProvider.Context context;
    int blockLight;
    EntityModel entityModel;

    public NPCRenderer(EntityRendererProvider.Context $$0) {
        super($$0, null, 0.5F);
        this.context = $$0;
    }

    @Override
    public void render(T entity, float yaw, float partielTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        if(!entity.getNpcData().isActivated()) {
            shadowRadius = 0;
            return;
        }

        if ((entity.getNpcData().getEntityType() == EntityType.PLAYER)) {
            if(entity.currentEntity != null) {
                entity.currentEntity = null;
            }
            poseStack.mulPose(Axis.YP.rotationDegrees((float)entity.getNpcData().getyRot()));
            poseStack.mulPose(Axis.XP.rotationDegrees((float)entity.getNpcData().getxRot()));
            poseStack.mulPose(Axis.ZP.rotationDegrees((float)entity.getNpcData().getzRot()));
            CustomPlayerRenderer playerRenderer = new CustomPlayerRenderer(context, entity.getNpcData().getUrlSkinType() != SkinType.DEFAULT);
            blockLight = ((BlockLightGetter<LivingEntity>) playerRenderer).getLightValue(entity, entity.blockPosition());
            shadowRadius = playerRenderer.shadowRadius * entity.getNpcData().getScale()/5f;
            playerRenderer.render(entity, yaw, partielTicks, poseStack, buffer, packedLight);
        } else {
            if (entity.currentEntity == null || entity.currentEntity.getType() != (entity.getNpcData().getEntityType())) {
                entity.currentEntity = entity.getNpcData().getEntityType().create(Minecraft.getInstance().level);
                if (entity.currentEntity instanceof Saddleable && entity.getNpcData().isSaddled) {
                    ((Saddleable) entity.currentEntity).equipSaddle(null);
                }
            }
            if(entity.currentEntity == null)return;
            if(entity.currentEntity instanceof AgeableMob) {
                ((AgeableMob)entity.currentEntity).setBaby(false);
            }

            entity.currentEntity.hurtTime = entity.hurtTime;
            entity.currentEntity.moveTo(entity.position());
            EntityRenderer entityRenderer = Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(entity.currentEntity);
            EntityData entityData = EntityDataInit.getRegistry(Minecraft.getInstance().level.registryAccess()).get(BuiltInRegistries.ENTITY_TYPE.getKey(entity.getNpcData().getEntityType()));
            if(entityRenderer instanceof EnderDragonRenderer enderDragonRenderer) {
                entityModel = enderDragonRenderer.model;
                ((EnderDragonRenderer.DragonModel)entityModel).entity = (EnderDragon) entity.currentEntity;
            } else {
                entityModel = ((LivingEntityRenderer) entityRenderer).getModel();
            }
            entityModel.prepareMobModel(entity.currentEntity, 0, 0, 0);
            entityModel.setupAnim(entity.currentEntity, 0,0,entity.getNpcData().isHasLivingAnimations() && !ScreenShotManager.SCREENSHOTTING ? entity.tickCount : 0,0,0);
            Object2ObjectMap<String, BodyPartTransforms> ogTransforms = new Object2ObjectOpenHashMap<>();
            entity.getNpcData().getBodyPartTransforms().forEach((part, transform) -> {
                Field field = Arrays.stream(entityModel.getClass().getDeclaredFields())
                        .filter(f -> f.getName().equals(!Services.PLATFORM.isDevelopmentEnvironment() ? entityData.bodyPartNames().get(part) : part)).findFirst().orElse(Arrays.stream(entityModel.getClass().getSuperclass().getDeclaredFields()).filter(f -> f.getName().equals(!Services.PLATFORM.isDevelopmentEnvironment() ? entityData.bodyPartNames().get(part) : part)).findFirst().orElse(Arrays.stream(entityModel.getClass().getSuperclass().getSuperclass().getDeclaredFields()).filter(f -> f.getName().equals(!Services.PLATFORM.isDevelopmentEnvironment() ? entityData.bodyPartNames().get(part) : part)).findFirst().orElse(null)));
                if (field != null) {
                    try {
                        field.setAccessible(true);
                        ModelPart modelPart = (ModelPart) field.get(entityModel);
                        BodyPartTransforms OGTransform = new BodyPartTransforms(part,modelPart.x, modelPart.y, modelPart.z, modelPart.xRot, modelPart.yRot, modelPart.zRot);
                        ogTransforms.put(part, OGTransform);
                        modelPart.xRot += (float) Math.toRadians(transform.xRot);
                        modelPart.yRot += (float) Math.toRadians(transform.yRot);
                        modelPart.zRot += (float) Math.toRadians(transform.zRot);
                        modelPart.x += (float) transform.x;
                        modelPart.y += (float) transform.y;
                        modelPart.z += (float) transform.z;
                    } catch (IllegalAccessException e) {
                        e.printStackTrace();
                    }
                }
            });
            if(entityRenderer instanceof LivingEntityRenderer livingEntityRenderer) {
                entityModel.young = false;
                poseStack.pushPose();
                poseStack.mulPose(Axis.YP.rotationDegrees((float)entity.getNpcData().getyRot()));
                poseStack.mulPose(Axis.XP.rotationDegrees((float)entity.getNpcData().getxRot()));
                poseStack.mulPose(Axis.ZP.rotationDegrees((float)entity.getNpcData().getzRot()));
                poseStack.scale(-1.0F, -1.0F, 1.0F);
                try {
                    livingEntityRenderer.scale(entity.currentEntity, poseStack, partielTicks);
                } catch (Exception ignored){}
                float scale = entity.getNpcData().getScale()/5f;
                poseStack.scale(scale,scale,scale);
                poseStack.translate(0.0D, -1.501D, 0.0D);
                shadowRadius = livingEntityRenderer.shadowRadius * scale;
                blockLight = ((BlockLightGetter<LivingEntity>) livingEntityRenderer).getLightValue(entity.currentEntity, entity.blockPosition());
                boolean flag = livingEntityRenderer.isBodyVisible(entity.currentEntity);
                boolean flag1 = !flag && !entity.currentEntity.isInvisibleTo(Minecraft.getInstance().player);
                boolean flag2 = Minecraft.getInstance().shouldEntityAppearGlowing(entity.currentEntity);
                RenderType rendertype =livingEntityRenderer.getRenderType(entity.currentEntity, flag, flag1, flag2);
                if(!Objects.equals(getTextureLocation(entity), new ResourceLocation("textures/entity/player/wide/steve.png"))){
                    rendertype = getRenderType(entity, flag, flag1, flag2);
                }
                entityModel.renderToBuffer(poseStack, buffer.getBuffer(rendertype), packedLight, LivingEntityRenderer.getOverlayCoords(entity.currentEntity, 0), 1.0F, 1.0F, 1.0F, flag1 ? 0.15F : 1.0F);
//                poseStack.translate(0,-5,0);
                livingEntityRenderer.layers.forEach(layer -> {
                    ((RenderLayer) layer).render(poseStack, buffer, packedLight, entity.currentEntity, 0, 0, partielTicks, entity.currentEntity.tickCount, 0, 0);
                });
//                poseStack.scale(1,1,-1);
                poseStack.popPose();
                if(shouldShowName(entity)) {
                    poseStack.pushPose();
                    poseStack.scale(scale,scale,scale);
                    renderNameTag(entity, entity.getDisplayName(), poseStack, buffer, packedLight);
                    poseStack.popPose();
                }
            }
            entityModel.setupAnim(entity.currentEntity, 0,0,entity.tickCount,0,0);
            ogTransforms.forEach((part, transform) -> {
                Field field = Arrays.stream(entityModel.getClass().getDeclaredFields()).filter(f -> f.getName().equals(!Services.PLATFORM.isDevelopmentEnvironment() ? entityData.bodyPartNames().get(part) : part)).findFirst().orElse(Arrays.stream(entityModel.getClass().getSuperclass().getDeclaredFields()).filter(f -> f.getName().equals(!Services.PLATFORM.isDevelopmentEnvironment() ? entityData.bodyPartNames().get(part) : part)).findFirst().orElse(null));
                if (field != null) {
                    try {
                        field.setAccessible(true);
                        ModelPart modelPart = (ModelPart) field.get(entityModel);
                        BodyPartTransforms OGTransform = new BodyPartTransforms(part,modelPart.xRot, modelPart.yRot, modelPart.zRot, modelPart.x, modelPart.y, modelPart.z);
                        ogTransforms.put(part, OGTransform);
                        modelPart.xRot = (float) transform.xRot;
                        modelPart.yRot = (float) transform.yRot;
                        modelPart.zRot = (float) transform.zRot;
                        modelPart.x = (float) transform.x;
                        modelPart.y = (float) transform.y;
                        modelPart.z = (float) transform.z;
                    } catch (IllegalAccessException e) {
                        e.printStackTrace();
                    }
                }
            });

        }
        poseStack.mulPose(Axis.YN.rotationDegrees((float)entity.getNpcData().getyRot()));
        poseStack.mulPose(Axis.XN.rotationDegrees((float)entity.getNpcData().getxRot()));
        poseStack.mulPose(Axis.ZN.rotationDegrees((float)entity.getNpcData().getzRot()));
    }

    @Override
    protected boolean shouldShowName(T $$0) {
        return $$0.shouldShowName();
    }

    @Override
    public ResourceLocation getTextureLocation(T t) {
        return t.getSkinTextureLocation();
    }



    @Nullable
    @Override
    @javax.annotation.Nullable
    public RenderType getRenderType(T $$0, boolean $$1, boolean $$2, boolean $$3) {
        ResourceLocation $$4 = this.getTextureLocation($$0);
        if ($$2) {
            return RenderType.itemEntityTranslucentCull($$4);
        } else if ($$1) {
            return this.entityModel.renderType($$4);
        } else {
            return $$3 ? RenderType.outline($$4) : null;
        }
    }

    @Override
    public int getBlockLightLevel(T $$0, BlockPos $$1) {
        return blockLight;
    }

}
