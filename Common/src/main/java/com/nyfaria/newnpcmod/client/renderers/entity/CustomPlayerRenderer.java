package com.nyfaria.newnpcmod.client.renderers.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.nyfaria.newnpcmod.client.renderers.layer.CustomCapeLayer;
import com.nyfaria.newnpcmod.client.models.CustomPlayerModel;
import com.nyfaria.newnpcmod.client.renderers.layer.NPCElytraLayer;
import com.nyfaria.newnpcmod.client.renderers.layer.NPCItemInHandLayer;
import com.nyfaria.newnpcmod.entity.NPCEntity;
import net.minecraft.client.model.HumanoidArmorModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.ArrowLayer;
import net.minecraft.client.renderer.entity.layers.BeeStingerLayer;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.layers.ElytraLayer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public class CustomPlayerRenderer extends LivingEntityRenderer<NPCEntity, CustomPlayerModel<NPCEntity>> {
    public CustomPlayerRenderer(EntityRendererProvider.Context pContext, boolean pUseSlimModel) {
        super(pContext, new CustomPlayerModel<>(pContext.bakeLayer(pUseSlimModel ? ModelLayers.PLAYER_SLIM : ModelLayers.PLAYER), pUseSlimModel), 0.5F);
        this.addLayer(new HumanoidArmorLayer<>(this, new HumanoidArmorModel(pContext.bakeLayer(pUseSlimModel ? ModelLayers.PLAYER_SLIM_INNER_ARMOR : ModelLayers.PLAYER_INNER_ARMOR)), new HumanoidArmorModel(pContext.bakeLayer(pUseSlimModel ? ModelLayers.PLAYER_SLIM_OUTER_ARMOR : ModelLayers.PLAYER_OUTER_ARMOR)), pContext.getModelManager()));
        this.addLayer(new NPCItemInHandLayer<>(this, pContext.getItemInHandRenderer()));
        this.addLayer(new ArrowLayer<>(pContext, this));
        this.addLayer(new CustomCapeLayer(this));
        this.addLayer(new CustomHeadLayer<>(this, pContext.getModelSet(), pContext.getItemInHandRenderer()));
        this.addLayer(new NPCElytraLayer<>(this, pContext.getModelSet()));
//        this.addLayer(new ParrotOnShoulderLayer<>(this, pContext.getModelSet()));
//        this.addLayer(new SpinAttackEffectLayer<>(this, pContext.getModelSet()));
        this.addLayer(new BeeStingerLayer<>(this));
    }

    public void render(NPCEntity pEntity, float pEntityYaw, float pPartialTicks, PoseStack pMatrixStack, MultiBufferSource pBuffer, int pPackedLight) {
        this.setModelProperties(pEntity);
        super.render(pEntity, pEntityYaw, pPartialTicks, pMatrixStack, pBuffer, pPackedLight);
    }

    @Override
    protected void renderNameTag(NPCEntity pEntity, Component $$1, PoseStack pMatrixStack, MultiBufferSource $$3, int $$4) {
        pMatrixStack.mulPose(Axis.ZN.rotationDegrees((float)pEntity.getNpcData().getzRot()));
        pMatrixStack.mulPose(Axis.XN.rotationDegrees((float)pEntity.getNpcData().getxRot()));
        pMatrixStack.mulPose(Axis.YN.rotationDegrees((float)pEntity.getNpcData().getyRot()));
        super.renderNameTag(pEntity, $$1, pMatrixStack, $$3, $$4);
    }

    public Vec3 getRenderOffset(NPCEntity pEntity, float pPartialTicks) {
        return pEntity.isCrouching() ? new Vec3(0.0D, -0.125D, 0.0D) : super.getRenderOffset(pEntity, pPartialTicks);
    }

    @Override
    protected float getAttackAnim(NPCEntity $$0, float $$1) {
        return 0;
    }

    @Override
    protected float getBob(NPCEntity $$0, float $$1) {
        return 0;
    }

    private void setModelProperties(NPCEntity pClientPlayer) {
        CustomPlayerModel<NPCEntity> playermodel = this.getModel();
        pClientPlayer.getNpcData().getBodyPartTransforms().forEach(
                (bodyPart, bodyPartTransforms) -> {
                    switch(bodyPart){
                        case "head":
                            playermodel.head.setRotation((float)Math.toRadians(bodyPartTransforms.getxRot()),(float)Math.toRadians(bodyPartTransforms.getyRot()),(float)Math.toRadians(bodyPartTransforms.getzRot()));
                            playermodel.head.offsetPos(new Vector3f((float) (bodyPartTransforms.getX()/16f), (float)(bodyPartTransforms.getY()/16f), (float) (bodyPartTransforms.getZ()/16f)));
                            break;
                        case "left_arm":
                            playermodel.leftArm.setRotation((float)Math.toRadians(bodyPartTransforms.getxRot()),(float)Math.toRadians(bodyPartTransforms.getyRot()),(float)Math.toRadians(bodyPartTransforms.getzRot()));
                            playermodel.leftArm.offsetPos(new Vector3f((float) (bodyPartTransforms.getX()/16f), (float) (bodyPartTransforms.getY()/16f), (float) (bodyPartTransforms.getZ()/16f)));
                            break;
                        case "right_arm":
                            playermodel.rightArm.setRotation((float)Math.toRadians(bodyPartTransforms.getxRot()),(float)Math.toRadians(bodyPartTransforms.getyRot()),(float)Math.toRadians(bodyPartTransforms.getzRot()));
                            playermodel.rightArm.offsetPos(new Vector3f((float) (bodyPartTransforms.getX()/16f), (float) (bodyPartTransforms.getY()/16f), (float) (bodyPartTransforms.getZ()/16f)));
                            break;
                        case "left_leg":
                            playermodel.leftLeg.setRotation((float)Math.toRadians(bodyPartTransforms.getxRot()),(float)Math.toRadians(bodyPartTransforms.getyRot()),(float)Math.toRadians(bodyPartTransforms.getzRot()));
                            playermodel.leftLeg.offsetPos(new Vector3f((float) (bodyPartTransforms.getX()/16f), (float) (bodyPartTransforms.getY()/16f), (float) (bodyPartTransforms.getZ()/16f)));
                            break;
                        case "right_leg":
                            playermodel.rightLeg.setRotation((float)Math.toRadians(bodyPartTransforms.getxRot()),(float)Math.toRadians(bodyPartTransforms.getyRot()),(float)Math.toRadians(bodyPartTransforms.getzRot()));
                            playermodel.rightLeg.offsetPos(new Vector3f((float) (bodyPartTransforms.getX()/16f), (float) (bodyPartTransforms.getY()/16f), (float) (bodyPartTransforms.getZ()/16f)));
                            break;
                        case "body":
                            playermodel.body.setRotation((float)Math.toRadians(bodyPartTransforms.getxRot()),(float)Math.toRadians(bodyPartTransforms.getyRot()),(float)Math.toRadians(bodyPartTransforms.getzRot()));
                            playermodel.body.offsetPos(new Vector3f((float) (bodyPartTransforms.getX()/16f), (float) (bodyPartTransforms.getY()/16f), (float) (bodyPartTransforms.getZ()/16f)));
                            break;
                    }
                }
        );
        playermodel.rightPants.copyFrom(playermodel.rightLeg);
        playermodel.leftPants.copyFrom(playermodel.leftLeg);
        playermodel.rightSleeve.copyFrom(playermodel.rightArm);
        playermodel.leftSleeve.copyFrom(playermodel.leftArm);
        playermodel.hat.copyFrom(playermodel.head);
        playermodel.jacket.copyFrom(playermodel.body);
//        if (pClientPlayer.isSpectator()) {
//            playermodel.setAllVisible(false);
//            playermodel.head.visible = true;
//            playermodel.hat.visible = true;
//        } else {
//            playermodel.setAllVisible(true);
//            playermodel.hat.visible = pClientPlayer.isModelPartShown(PlayerModelPart.HAT);
//            playermodel.jacket.visible = pClientPlayer.isModelPartShown(PlayerModelPart.JACKET);
//            playermodel.leftPants.visible = pClientPlayer.isModelPartShown(PlayerModelPart.LEFT_PANTS_LEG);
//            playermodel.rightPants.visible = pClientPlayer.isModelPartShown(PlayerModelPart.RIGHT_PANTS_LEG);
//            playermodel.leftSleeve.visible = pClientPlayer.isModelPartShown(PlayerModelPart.LEFT_SLEEVE);
//            playermodel.rightSleeve.visible = pClientPlayer.isModelPartShown(PlayerModelPart.RIGHT_SLEEVE);
//            playermodel.crouching = pClientPlayer.isCrouching();
//            HumanoidModel.ArmPose humanoidmodel$armpose = getArmPose(pClientPlayer, InteractionHand.MAIN_HAND);
//            HumanoidModel.ArmPose humanoidmodel$armpose1 = getArmPose(pClientPlayer, InteractionHand.OFF_HAND);
//            if (humanoidmodel$armpose.isTwoHanded()) {
//                humanoidmodel$armpose1 = pClientPlayer.getOffhandItem().isEmpty() ? HumanoidModel.ArmPose.EMPTY : HumanoidModel.ArmPose.ITEM;
//            }
//
//            if (pClientPlayer.getMainArm() == HumanoidArm.RIGHT) {
//                playermodel.rightArmPose = humanoidmodel$armpose;
//                playermodel.leftArmPose = humanoidmodel$armpose1;
//            } else {
//                playermodel.rightArmPose = humanoidmodel$armpose1;
//                playermodel.leftArmPose = humanoidmodel$armpose;
//            }
//        }

    }

    private static HumanoidModel.ArmPose getArmPose(NPCEntity pPlayer, InteractionHand pHand) {
        ItemStack itemstack = pPlayer.getItemInHand(pHand);
        if (itemstack.isEmpty()) {
            return HumanoidModel.ArmPose.EMPTY;
        } else {
            if (pPlayer.getUsedItemHand() == pHand && pPlayer.getUseItemRemainingTicks() > 0) {
                UseAnim useanim = itemstack.getUseAnimation();
                if (useanim == UseAnim.BLOCK) {
                    return HumanoidModel.ArmPose.BLOCK;
                }

                if (useanim == UseAnim.BOW) {
                    return HumanoidModel.ArmPose.BOW_AND_ARROW;
                }

                if (useanim == UseAnim.SPEAR) {
                    return HumanoidModel.ArmPose.THROW_SPEAR;
                }

                if (useanim == UseAnim.CROSSBOW && pHand == pPlayer.getUsedItemHand()) {
                    return HumanoidModel.ArmPose.CROSSBOW_CHARGE;
                }

                if (useanim == UseAnim.SPYGLASS) {
                    return HumanoidModel.ArmPose.SPYGLASS;
                }

                if (useanim == UseAnim.TOOT_HORN) {
                    return HumanoidModel.ArmPose.TOOT_HORN;
                }

                if (useanim == UseAnim.BRUSH) {
                    return HumanoidModel.ArmPose.BRUSH;
                }
            } else if (!pPlayer.swinging && itemstack.getItem() instanceof CrossbowItem && CrossbowItem.isCharged(itemstack)) {
                return HumanoidModel.ArmPose.CROSSBOW_HOLD;
            }

            return HumanoidModel.ArmPose.ITEM;
        }
    }

    /**
     * Returns the location of an entity's texture.
     */
    public ResourceLocation getTextureLocation(NPCEntity npcEntity) {
        if(npcEntity.getNpcData().getCachedSkinData() != null){
            return npcEntity.getSkinTextureLocation();
        }
        return new ResourceLocation("textures/entity/player/wide/steve.png");
    }

    protected void scale(NPCEntity pLivingEntity, PoseStack pMatrixStack, float pPartialTickTime) {
        float f = 0.9375F;
        pMatrixStack.scale(0.9375F, 0.9375F, 0.9375F);
    }





    protected void setupRotations(NPCEntity pEntityLiving, PoseStack pMatrixStack, float pAgeInTicks, float pRotationYaw, float pPartialTicks) {

//        float f = pEntityLiving.getSwimAmount(pPartialTicks);
//        if (pEntityLiving.isFallFlying()) {
//            super.setupRotations(pEntityLiving, pMatrixStack, pAgeInTicks, pRotationYaw, pPartialTicks);
//            float f1 = (float)pEntityLiving.getFallFlyingTicks() + pPartialTicks;
//            float f2 = Mth.clamp(f1 * f1 / 100.0F, 0.0F, 1.0F);
//            if (!pEntityLiving.isAutoSpinAttack()) {
//                pMatrixStack.mulPose(Axis.XP.rotationDegrees(f2 * (-90.0F - pEntityLiving.getXRot())));
//            }
//
//            Vec3 vec3 = pEntityLiving.getViewVector(pPartialTicks);
//            Vec3 vec31 = pEntityLiving.getDeltaMovementLerped(pPartialTicks);
//            double d0 = vec31.horizontalDistanceSqr();
//            double d1 = vec3.horizontalDistanceSqr();
//            if (d0 > 0.0D && d1 > 0.0D) {
//                double d2 = (vec31.x * vec3.x + vec31.z * vec3.z) / Math.sqrt(d0 * d1);
//                double d3 = vec31.x * vec3.z - vec31.z * vec3.x;
//                pMatrixStack.mulPose(Axis.YP.rotation((float)(Math.signum(d3) * Math.acos(d2))));
//            }
//        } else if (f > 0.0F) {
//            super.setupRotations(pEntityLiving, pMatrixStack, pAgeInTicks, pRotationYaw, pPartialTicks);
//            float f3 = -90.0F;
//            float f4 = Mth.lerp(f, 0.0F, f3);
//            pMatrixStack.mulPose(Axis.XP.rotationDegrees(f4));
//            if (pEntityLiving.isVisuallySwimming()) {
//                pMatrixStack.translate(0.0F, -1.0F, 0.3F);
//            }
//        } else {
//            super.setupRotations(pEntityLiving, pMatrixStack, pAgeInTicks, pRotationYaw, pPartialTicks);
//        }

    }

    @Override
    protected boolean shouldShowName(NPCEntity npcEntity) {
        return npcEntity.shouldShowName();
    }
}
