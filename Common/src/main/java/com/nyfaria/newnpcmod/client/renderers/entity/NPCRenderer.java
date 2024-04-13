package com.nyfaria.newnpcmod.client.renderers.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.nyfaria.newnpcmod.api.BodyPartTransforms;
import com.nyfaria.newnpcmod.api.SkinType;
import com.nyfaria.newnpcmod.entity.NPCEntity;
import it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.AgeableListModel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EnderDragonRenderer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;

public class NPCRenderer<T extends NPCEntity> extends EntityRenderer<T> {

    EntityRendererProvider.Context context;
    LivingEntity currentEntity;

    public NPCRenderer(EntityRendererProvider.Context $$0) {
        super($$0);
        this.context = $$0;
    }

    @Override
    protected void renderNameTag(T $$0, Component $$1, PoseStack $$2, MultiBufferSource $$3, int $$4) {
        super.renderNameTag($$0, $$1, $$2, $$3, $$4);
    }

    @Override
    public void render(T entity, float yaw, float partielTicks, PoseStack poseStack, MultiBufferSource buffer, int i) {

        poseStack.mulPose(Axis.YP.rotationDegrees((float)entity.getNpcData().getyRot()));
        poseStack.mulPose(Axis.XP.rotationDegrees((float)entity.getNpcData().getxRot()));
        poseStack.mulPose(Axis.ZP.rotationDegrees((float)entity.getNpcData().getzRot()));
        if (entity.getNpcData().isActivated() && (entity.getNpcData().getEntityType() == EntityType.PLAYER)) {
            CustomPlayerRenderer playerRenderer = new CustomPlayerRenderer(context, entity.getNpcData().getUrlSkinType() != SkinType.DEFAULT);
            playerRenderer.render(entity, yaw, partielTicks, poseStack, buffer, i);
        } else {
            if (currentEntity == null || currentEntity.getType() != (entity.getNpcData().getEntityType())) {
                currentEntity = entity.getNpcData().getEntityType().create(Minecraft.getInstance().level);
            }
            if(currentEntity == null)return;
            if(currentEntity instanceof AgeableMob) {
                ((AgeableMob)currentEntity).setBaby(false);
            }
            EntityRenderer entityRenderer = Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(currentEntity);
            EntityModel model;
            if(entityRenderer instanceof EnderDragonRenderer enderDragonRenderer) {
                model = enderDragonRenderer.model;
                ((EnderDragonRenderer.DragonModel)model).entity = (EnderDragon) currentEntity;
            } else {
                model = ((LivingEntityRenderer) entityRenderer).getModel();
            }
            model.setupAnim(currentEntity, 0,0,0,0,0);
            Object2ObjectMap<String, BodyPartTransforms> ogTransforms = new Object2ObjectOpenHashMap<>();
            entity.getNpcData().getBodyPartTransforms().forEach((part, transform) -> {
                Field field = Arrays.stream(model.getClass().getDeclaredFields()).filter(f -> f.getName().equals(part)).findFirst().orElse(Arrays.stream(model.getClass().getSuperclass().getDeclaredFields()).filter(f -> f.getName().equals(part)).findFirst().orElse(null));
                if (field != null) {
                    try {
                        field.setAccessible(true);
                        ModelPart modelPart = (ModelPart) field.get(model);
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
            model.young = false;
            poseStack.scale(1.0F, -1.0F, 1.0F);
            poseStack.translate(0.0D, -1.501D, 0.0D);
            model.renderToBuffer(poseStack, buffer.getBuffer(model.renderType(entityRenderer.getTextureLocation(currentEntity))), i, LivingEntityRenderer.getOverlayCoords(entity, 0.0F), 1.0F, 1.0F, 1.0F, 1.0F);
            poseStack.translate(0.0D, 1.501D, 0.0D);
            poseStack.scale(1.0F, -1.0F, 1.0F);
            model.setupAnim(currentEntity, 0,0,0,0,0);
            ogTransforms.forEach((part, transform) -> {
                Field field = Arrays.stream(model.getClass().getDeclaredFields()).filter(f -> f.getName().equals(part)).findFirst().orElse(Arrays.stream(model.getClass().getSuperclass().getDeclaredFields()).filter(f -> f.getName().equals(part)).findFirst().orElse(null));
                if (field != null) {
                    try {
                        field.setAccessible(true);
                        ModelPart modelPart = (ModelPart) field.get(model);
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
    }

    @Override
    protected boolean shouldShowName(T $$0) {
        return $$0.shouldShowName();
    }

    @Override
    public ResourceLocation getTextureLocation(T t) {
        return t.getSkinTextureLocation();
    }
}
