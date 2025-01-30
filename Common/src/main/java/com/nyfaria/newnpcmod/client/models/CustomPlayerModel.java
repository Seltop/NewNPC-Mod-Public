package com.nyfaria.newnpcmod.client.models;

import com.nyfaria.newnpcmod.api.BodyPartTransforms;
import com.nyfaria.newnpcmod.api.NPCData;
import com.nyfaria.newnpcmod.client.screenshot.ScreenShotManager;
import com.nyfaria.newnpcmod.entity.NPCEntity;
import net.minecraft.client.model.AnimationUtils;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.CrossbowItem;

public class CustomPlayerModel<T extends NPCEntity> extends PlayerModel<T> {
    public ModelPart lunar_cloak;
    public CustomPlayerModel(ModelPart $$0, boolean $$1) {
        super($$0, $$1);
//        this.lunar_cloak = $$0.getChild("lunar_cloak");
    }
    public static MeshDefinition createMesh(CubeDeformation pCubeDeformation, boolean pSlim) {
        MeshDefinition meshdefinition = HumanoidModel.createMesh(pCubeDeformation, 0.0F);
        PartDefinition partdefinition = meshdefinition.getRoot();
        partdefinition.addOrReplaceChild("ear", CubeListBuilder.create().texOffs(24, 0).addBox(-3.0F, -6.0F, -1.0F, 6.0F, 6.0F, 1.0F, pCubeDeformation), PartPose.ZERO);
        partdefinition.addOrReplaceChild("cloak", CubeListBuilder.create().texOffs(0, 0).addBox(-5.0F, 0.0F, -1.0F, 10.0F, 16.0F, 1.0F, pCubeDeformation, 1.0F, 0.5F), PartPose.offset(0.0F, 0.0F, 0.0F));
        partdefinition.addOrReplaceChild("lunar_cloak", CubeListBuilder.create().texOffs(0, 0).addBox(-5.0F, 0.0F, -1.0F, 10.0F, 16.0F, 1.0F, pCubeDeformation, 1.0F, 0.5F), PartPose.offset(0.0F, 0.0F, 0.0F));
        float f = 0.25F;
        if (pSlim) {
            partdefinition.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(32, 48).addBox(-1.0F, -2.0F, -2.0F, 3.0F, 12.0F, 4.0F, pCubeDeformation), PartPose.offset(5.0F, 2.5F, 0.0F));
            partdefinition.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(40, 16).addBox(-2.0F, -2.0F, -2.0F, 3.0F, 12.0F, 4.0F, pCubeDeformation), PartPose.offset(-5.0F, 2.5F, 0.0F));
            partdefinition.addOrReplaceChild("left_sleeve", CubeListBuilder.create().texOffs(48, 48).addBox(-1.0F, -2.0F, -2.0F, 3.0F, 12.0F, 4.0F, pCubeDeformation.extend(0.25F)), PartPose.offset(5.0F, 2.5F, 0.0F));
            partdefinition.addOrReplaceChild("right_sleeve", CubeListBuilder.create().texOffs(40, 32).addBox(-2.0F, -2.0F, -2.0F, 3.0F, 12.0F, 4.0F, pCubeDeformation.extend(0.25F)), PartPose.offset(-5.0F, 2.5F, 0.0F));
        } else {
            partdefinition.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(32, 48).addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, pCubeDeformation), PartPose.offset(5.0F, 2.0F, 0.0F));
            partdefinition.addOrReplaceChild("left_sleeve", CubeListBuilder.create().texOffs(48, 48).addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, pCubeDeformation.extend(0.25F)), PartPose.offset(5.0F, 2.0F, 0.0F));
            partdefinition.addOrReplaceChild("right_sleeve", CubeListBuilder.create().texOffs(40, 32).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, pCubeDeformation.extend(0.25F)), PartPose.offset(-5.0F, 2.0F, 0.0F));
        }

        partdefinition.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(16, 48).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, pCubeDeformation), PartPose.offset(1.9F, 12.0F, 0.0F));
        partdefinition.addOrReplaceChild("left_pants", CubeListBuilder.create().texOffs(0, 48).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, pCubeDeformation.extend(0.25F)), PartPose.offset(1.9F, 12.0F, 0.0F));
        partdefinition.addOrReplaceChild("right_pants", CubeListBuilder.create().texOffs(0, 32).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, pCubeDeformation.extend(0.25F)), PartPose.offset(-1.9F, 12.0F, 0.0F));
        partdefinition.addOrReplaceChild("jacket", CubeListBuilder.create().texOffs(16, 32).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, pCubeDeformation.extend(0.25F)), PartPose.ZERO);
        return meshdefinition;
    }
    @Override
    public void setupAnim(T npc, float $$1, float $$2, float $$3, float $$4, float $$5) {
        NPCData npcdata = npc.getNpcData();
        if (npc.getNpcData().isHasLivingAnimations()) {
            setupPlayerAnim(npc, $$1, $$2, ScreenShotManager.SCREENSHOTTING ? 0 : npc.tickCount, $$4, $$5, npcdata);
        }
        this.poseLeftArm(npc, npcdata);
        this.poseRightArm(npc, npcdata);
        if (npcdata.isSneaking()) {
            BodyPartTransforms headTransform = npcdata.getBodyPartTransforms().getOrDefault("head", new BodyPartTransforms("head", 0, 0, 0, 0, 0, 0));
            BodyPartTransforms bodyTransform = npcdata.getBodyPartTransforms().getOrDefault("body", new BodyPartTransforms("body", 0, 0, 0, 0, 0, 0));
            BodyPartTransforms leftArmTransform = npcdata.getBodyPartTransforms().getOrDefault("left_arm", new BodyPartTransforms("left_arm", 0, 0, 0, 0, 0, 0));
            BodyPartTransforms rightArmTransform = npcdata.getBodyPartTransforms().getOrDefault("right_arm", new BodyPartTransforms("right_arm", 0, 0, 0, 0, 0, 0));
            BodyPartTransforms leftLegTransform = npcdata.getBodyPartTransforms().getOrDefault("left_leg", new BodyPartTransforms("left_leg", 0, 0, 0, 0, 0, 0));
            BodyPartTransforms rightLegTransform = npcdata.getBodyPartTransforms().getOrDefault("right_leg", new BodyPartTransforms("right_leg", 0, 0, 0, 0, 0, 0));
            BodyPartTransforms cloakTransform = npcdata.getBodyPartTransforms().getOrDefault("cloak", new BodyPartTransforms("cape", 0, 0, 0, 0, 0, 0));
            this.body.xRot = (float) Math.toRadians(bodyTransform.getxRot()) + 0.5F;
            this.rightArm.xRot += 0.4F;
            this.leftArm.xRot += 0.4F;
            this.rightLeg.z = (float) rightLegTransform.getZ() + 4.0F;
            this.leftLeg.z = (float) leftLegTransform.getZ() + 4.0F;
            this.rightLeg.y = (float) rightLegTransform.getY() + 12.2F;
            this.leftLeg.y = (float) leftLegTransform.getY() + 12.2F;
            this.head.y = (float) headTransform.getY() + 4.2F;
            this.body.y = (float) bodyTransform.getY() + 3.2F;
            this.leftArm.y = (float) leftArmTransform.getY() + 5.2F;
            this.rightArm.y = (float) rightArmTransform.getY() + 5.2F;
            if (npc.getItemBySlot(EquipmentSlot.CHEST).isEmpty()) {
                this.cloak.z = 1.4F;
                this.cloak.y = 1.85F;
            } else {
                this.cloak.z = 0.3F;
                this.cloak.y = 0.8F;
            }
        }
        this.jacket.copyFrom(this.body);
        this.hat.copyFrom(this.head);
        this.leftPants.copyFrom(this.leftLeg);
        this.rightPants.copyFrom(this.rightLeg);
        this.leftSleeve.copyFrom(this.leftArm);
        this.rightSleeve.copyFrom(this.rightArm);
    }

    public void setupPlayerAnim(T pEntity, float pLimbSwing, float pLimbSwingAmount, float pAgeInTicks, float pNetHeadYaw, float pHeadPitch, NPCData npcdata) {
        BodyPartTransforms headTransform = npcdata.getBodyPartTransforms().getOrDefault("head", new BodyPartTransforms("head", 0, 0, 0, 0, 0, 0));
        BodyPartTransforms bodyTransform = npcdata.getBodyPartTransforms().getOrDefault("body", new BodyPartTransforms("body", 0, 0, 0, 0, 0, 0));
        BodyPartTransforms leftArmTransform = npcdata.getBodyPartTransforms().getOrDefault("left_arm", new BodyPartTransforms("left_arm", 0, 0, 0, 0, 0, 0));
        BodyPartTransforms rightArmTransform = npcdata.getBodyPartTransforms().getOrDefault("right_arm", new BodyPartTransforms("right_arm", 0, 0, 0, 0, 0, 0));
        BodyPartTransforms leftLegTransform = npcdata.getBodyPartTransforms().getOrDefault("left_leg", new BodyPartTransforms("left_leg", 0, 0, 0, 0, 0, 0));
        BodyPartTransforms rightLegTransform = npcdata.getBodyPartTransforms().getOrDefault("right_leg", new BodyPartTransforms("right_leg", 0, 0, 0, 0, 0, 0));
        BodyPartTransforms cloakTransform = npcdata.getBodyPartTransforms().getOrDefault("cloak", new BodyPartTransforms("cape", 0, 0, 0, 0, 0, 0));
        boolean flag = pEntity.getFallFlyingTicks() > 4;
        boolean flag1 = pEntity.isVisuallySwimming();
        this.head.yRot = (float) Math.toRadians(headTransform.yRot) + pNetHeadYaw * ((float) Math.PI / 180F);
        if (flag) {
            this.head.xRot = (-(float) Math.PI / 4F);
        } else if (this.swimAmount > 0.0F) {
            if (flag1) {
                this.head.xRot = (float) Math.toRadians(headTransform.xRot) + this.rotlerpRad(this.swimAmount, this.head.xRot, (-(float) Math.PI / 4F));
            } else {
                this.head.xRot = (float) Math.toRadians(headTransform.xRot) + this.rotlerpRad(this.swimAmount, this.head.xRot, pHeadPitch * ((float) Math.PI / 180F));
            }
        } else {
            this.head.xRot = (float) Math.toRadians(headTransform.xRot) + pHeadPitch * ((float) Math.PI / 180F);
        }

        this.body.yRot = (float) Math.toRadians(bodyTransform.yRot);
        this.rightArm.z = (float) Math.toRadians(rightArmTransform.getZ());
        this.rightArm.x = (float) Math.toRadians(rightArmTransform.getX()) + -5.0F;
        this.leftArm.z = (float) Math.toRadians(leftArmTransform.getZ());
        this.leftArm.x = (float) Math.toRadians(leftArmTransform.getX()) + 5.0F;
        float f = 1.0F;
        if (flag) {
            f = (float) pEntity.getDeltaMovement().lengthSqr();
            f /= 0.2F;
            f *= f * f;
        }

        if (f < 1.0F) {
            f = 1.0F;
        }

        this.rightArm.xRot = (float) Math.toRadians(rightArmTransform.xRot) + Mth.cos(pLimbSwing * 0.6662F + (float) Math.PI) * 2.0F * pLimbSwingAmount * 0.5F / f;
        this.leftArm.xRot = (float) Math.toRadians(leftArmTransform.xRot) + Mth.cos(pLimbSwing * 0.6662F) * 2.0F * pLimbSwingAmount * 0.5F / f;
        this.rightArm.zRot = (float) Math.toRadians(rightArmTransform.zRot);
        this.leftArm.zRot = (float) Math.toRadians(leftArmTransform.zRot);
        this.rightLeg.xRot = (float) Math.toRadians(rightLegTransform.xRot) + Mth.cos(pLimbSwing * 0.6662F) * 1.4F * pLimbSwingAmount / f;
        this.leftLeg.xRot = (float) Math.toRadians(leftLegTransform.xRot) + Mth.cos(pLimbSwing * 0.6662F + (float) Math.PI) * 1.4F * pLimbSwingAmount / f;
        this.rightLeg.yRot = (float) Math.toRadians(rightLegTransform.yRot);
        this.leftLeg.yRot = (float) Math.toRadians(leftLegTransform.yRot) + -0.005F;
        this.rightLeg.zRot = (float) Math.toRadians(rightLegTransform.zRot) + 0.005F;
        this.leftLeg.zRot = (float) Math.toRadians(leftLegTransform.zRot) + -0.005F;
        if (this.riding) {
            this.rightArm.xRot += (-(float) Math.PI / 5F);
            this.leftArm.xRot += (-(float) Math.PI / 5F);
            this.rightLeg.xRot = (float) Math.toRadians(rightLegTransform.xRot) + -1.4137167F;
            this.rightLeg.yRot = (float) Math.toRadians(rightLegTransform.yRot) + ((float) Math.PI / 10F);
            this.rightLeg.zRot = (float) Math.toRadians(rightLegTransform.zRot) + 0.07853982F;
            this.leftLeg.xRot = (float) Math.toRadians(leftLegTransform.xRot) + -1.4137167F;
            this.leftLeg.yRot = (float) Math.toRadians(leftLegTransform.yRot) + (-(float) Math.PI / 10F);
            this.leftLeg.zRot = (float) Math.toRadians(leftLegTransform.zRot) + -0.07853982F;
        }

        this.rightArm.yRot = (float) Math.toRadians(rightArmTransform.yRot);
        this.leftArm.yRot = (float) Math.toRadians(leftArmTransform.yRot);

        if (this.crouching) {
            this.body.xRot = (float)Math.toRadians( bodyTransform.xRot) + 0.5F;
            this.rightArm.xRot += 0.4F;
            this.leftArm.xRot += 0.4F;
            this.rightLeg.z = (float) Math.toRadians(rightLegTransform.z) + 4.0F;
            this.leftLeg.z = (float) Math.toRadians(leftLegTransform.z) + 4.0F;
            this.rightLeg.y = (float) Math.toRadians(rightLegTransform.y) + 12.2F;
            this.leftLeg.y = (float) Math.toRadians(leftLegTransform.y) + 12.2F;
            this.head.y = (float) Math.toRadians(headTransform.y) + 4.2F;
            this.body.y = (float) Math.toRadians(bodyTransform.y) + 3.2F;
            this.leftArm.y = (float) Math.toRadians(leftArmTransform.y) + 5.2F;
            this.rightArm.y = (float) Math.toRadians(rightArmTransform.y) + 5.2F;
        } else {
            this.body.xRot = (float) Math.toRadians(bodyTransform.xRot);
            this.rightLeg.z = (float) Math.toRadians(rightLegTransform.x);
            this.leftLeg.z = (float) Math.toRadians(leftLegTransform.x);
            this.rightLeg.y = (float) Math.toRadians(rightLegTransform.y) + 12.0F;
            this.leftLeg.y = (float) Math.toRadians(leftLegTransform.y) + 12.0F;
            this.head.y = (float) Math.toRadians(headTransform.y);
            this.body.y = (float) Math.toRadians(bodyTransform.y);
            this.leftArm.y = (float) Math.toRadians(leftArmTransform.y) + 2.0F;
            this.rightArm.y = (float) Math.toRadians(rightArmTransform.y) + 2.0F;
        }

        if (this.rightArmPose != HumanoidModel.ArmPose.SPYGLASS) {
            AnimationUtils.bobModelPart(this.rightArm, pAgeInTicks, 1.0F);
        }

        if (this.leftArmPose != HumanoidModel.ArmPose.SPYGLASS) {
            AnimationUtils.bobModelPart(this.leftArm, pAgeInTicks, -1.0F);
        }

        if (this.swimAmount > 0.0F) {
            float f5 = pLimbSwing % 26.0F;
            HumanoidArm humanoidarm = this.getAttackArm(pEntity);
            float f1 = humanoidarm == HumanoidArm.RIGHT && this.attackTime > 0.0F ? 0.0F : this.swimAmount;
            float f2 = humanoidarm == HumanoidArm.LEFT && this.attackTime > 0.0F ? 0.0F : this.swimAmount;
            if (!pEntity.isUsingItem()) {
                if (f5 < 14.0F) {
                    this.leftArm.xRot = (float) Math.toRadians(leftArmTransform.xRot) + this.rotlerpRad(f2, this.leftArm.xRot, 0.0F);
                    this.rightArm.xRot = (float) Math.toRadians(rightArmTransform.xRot) + Mth.lerp(f1, this.rightArm.xRot, 0.0F);
                    this.leftArm.yRot = (float) Math.toRadians(leftArmTransform.yRot) + this.rotlerpRad(f2, this.leftArm.yRot, (float) Math.PI);
                    this.rightArm.yRot = (float) Math.toRadians(rightArmTransform.yRot) + Mth.lerp(f1, this.rightArm.yRot, (float) Math.PI);
                    this.leftArm.zRot = (float) Math.toRadians(leftArmTransform.zRot) + this.rotlerpRad(f2, this.leftArm.zRot, (float) Math.PI + 1.8707964F * this.quadraticArmUpdate(f5) / this.quadraticArmUpdate(14.0F));
                    this.rightArm.zRot = (float) Math.toRadians(rightArmTransform.zRot) + Mth.lerp(f1, this.rightArm.zRot, (float) Math.PI - 1.8707964F * this.quadraticArmUpdate(f5) / this.quadraticArmUpdate(14.0F));
                } else if (f5 >= 14.0F && f5 < 22.0F) {
                    float f6 = (f5 - 14.0F) / 8.0F;
                    this.leftArm.xRot = (float) Math.toRadians(leftArmTransform.xRot) + this.rotlerpRad(f2, this.leftArm.xRot, ((float) Math.PI / 2F) * f6);
                    this.rightArm.xRot = (float) Math.toRadians(rightArmTransform.xRot) + Mth.lerp(f1, this.rightArm.xRot, ((float) Math.PI / 2F) * f6);
                    this.leftArm.yRot = (float) Math.toRadians(leftArmTransform.yRot) + this.rotlerpRad(f2, this.leftArm.yRot, (float) Math.PI);
                    this.rightArm.yRot = (float) Math.toRadians(rightArmTransform.yRot) + Mth.lerp(f1, this.rightArm.yRot, (float) Math.PI);
                    this.leftArm.zRot = (float) Math.toRadians(leftArmTransform.zRot) + this.rotlerpRad(f2, this.leftArm.zRot, 5.012389F - 1.8707964F * f6);
                    this.rightArm.zRot = (float) Math.toRadians(rightArmTransform.zRot) + Mth.lerp(f1, this.rightArm.zRot, 1.2707963F + 1.8707964F * f6);
                } else if (f5 >= 22.0F && f5 < 26.0F) {
                    float f3 = (f5 - 22.0F) / 4.0F;
                    this.leftArm.xRot = (float) Math.toRadians(leftArmTransform.xRot) + this.rotlerpRad(f2, this.leftArm.xRot, ((float) Math.PI / 2F) - ((float) Math.PI / 2F) * f3);
                    this.rightArm.xRot = (float) Math.toRadians(rightArmTransform.xRot) + Mth.lerp(f1, this.rightArm.xRot, ((float) Math.PI / 2F) - ((float) Math.PI / 2F) * f3);
                    this.leftArm.yRot = (float) Math.toRadians(leftArmTransform.yRot) + this.rotlerpRad(f2, this.leftArm.yRot, (float) Math.PI);
                    this.rightArm.yRot = (float) Math.toRadians(rightArmTransform.yRot) + Mth.lerp(f1, this.rightArm.yRot, (float) Math.PI);
                    this.leftArm.zRot = (float) Math.toRadians(leftArmTransform.zRot) + this.rotlerpRad(f2, this.leftArm.zRot, (float) Math.PI);
                    this.rightArm.zRot = (float) Math.toRadians(rightArmTransform.zRot) + Mth.lerp(f1, this.rightArm.zRot, (float) Math.PI);
                }
            }

            float f7 = 0.3F;
            float f4 = 0.33333334F;
            this.leftLeg.xRot = (float) Math.toRadians(leftLegTransform.xRot) + Mth.lerp(this.swimAmount, this.leftLeg.xRot, 0.3F * Mth.cos(pLimbSwing * 0.33333334F + (float) Math.PI));
            this.rightLeg.xRot = (float) Math.toRadians(rightLegTransform.xRot) + Mth.lerp(this.swimAmount, this.rightLeg.xRot, 0.3F * Mth.cos(pLimbSwing * 0.33333334F));
        }

        this.hat.copyFrom(this.head);
        this.leftPants.copyFrom(this.leftLeg);
        this.rightPants.copyFrom(this.rightLeg);
        this.leftSleeve.copyFrom(this.leftArm);
        this.rightSleeve.copyFrom(this.rightArm);
        this.jacket.copyFrom(this.body);
//        if (pEntity.getItemBySlot(EquipmentSlot.CHEST).isEmpty()) {
//            if (pEntity.isCrouching()) {
//                this.cloak.z = 1.4F;
//                this.cloak.y = 1.85F;
//            } else {
//                this.cloak.z = 0.0F;
//                this.cloak.y = 0.0F;
//            }
//        } else if (pEntity.isCrouching()) {
//            this.cloak.z = 0.3F;
//            this.cloak.y = 0.8F;
//        } else {
//            this.cloak.z = -1.1F;
//            this.cloak.y = -0.85F;
//        }

    }

    public HumanoidArm getAttackArm(T pEntity) {
        HumanoidArm humanoidarm = pEntity.getMainArm();
        return pEntity.swingingArm == InteractionHand.MAIN_HAND ? humanoidarm : humanoidarm.getOpposite();
    }

    private void poseRightArm(T pLivingEntity, NPCData npcdata) {
        float lYRot = npcdata.getBodyPartTransforms().containsKey("left_arm") ? (float) Math.toRadians(npcdata.getBodyPartTransforms().get("left_arm").getyRot()) : 0;
        float rYRot = npcdata.getBodyPartTransforms().containsKey("right_arm") ? (float) Math.toRadians(npcdata.getBodyPartTransforms().get("right_arm").getyRot()) : 0;
        float lXRot = npcdata.getBodyPartTransforms().containsKey("left_arm") ? (float) Math.toRadians(npcdata.getBodyPartTransforms().get("left_arm").getxRot()) : 0;
        float rXRot = npcdata.getBodyPartTransforms().containsKey("right_arm") ? (float) Math.toRadians(npcdata.getBodyPartTransforms().get("right_arm").getxRot()) : 0;
        switch (this.rightArmPose) {
            case EMPTY:
                this.rightArm.yRot = rYRot;
                break;
            case BLOCK:
                this.rightArm.xRot = rXRot + this.rightArm.xRot * 0.5F - 0.9424779F;
                this.rightArm.yRot = rYRot + (-(float) Math.PI / 6F);
                break;
            case ITEM:
                this.rightArm.xRot = rXRot + this.rightArm.xRot * 0.5F - ((float) Math.PI / 10F);
                this.rightArm.yRot = rYRot;
                break;
            case THROW_SPEAR:
                this.rightArm.xRot = rXRot + this.rightArm.xRot * 0.5F - (float) Math.PI;
                this.rightArm.yRot = rYRot;
                break;
            case BOW_AND_ARROW:
                this.rightArm.yRot = rYRot + -0.1F + this.head.yRot;
                this.leftArm.yRot = lYRot + 0.1F + this.head.yRot + 0.4F;
                this.rightArm.xRot = rXRot + (-(float) Math.PI / 2F) + this.head.xRot;
                this.leftArm.xRot = lXRot + (-(float) Math.PI / 2F) + this.head.xRot;
                break;
            case CROSSBOW_CHARGE:
                rightArm.yRot = rYRot + -0.8F;
                rightArm.xRot = rXRot + -0.97079635F;
                leftArm.xRot = lXRot + rightArm.xRot;
                float f = (float) CrossbowItem.getChargeDuration(pLivingEntity.getUseItem());
                float f1 = Mth.clamp((float) pLivingEntity.getTicksUsingItem(), 0.0F, f);
                float f2 = f1 / f;
                leftArm.yRot = rYRot + Mth.lerp(f2, 0.4F, 0.85F);
                leftArm.xRot = lXRot + Mth.lerp(f2, leftArm.xRot, (-(float) Math.PI / 2F));
                break;
            case CROSSBOW_HOLD:
                rightArm.yRot = rYRot + -0.3F + head.yRot;
                leftArm.yRot = lYRot + 0.6F + head.yRot;
                rightArm.xRot = rXRot + (-(float) Math.PI / 2F) + head.xRot + 0.1F;
                leftArm.xRot = lXRot + -1.5F + head.xRot;
                break;
            case BRUSH:
                this.rightArm.xRot = rXRot + this.rightArm.xRot * 0.5F - ((float) Math.PI / 5F);
                this.rightArm.yRot = rYRot;
                break;
            case SPYGLASS:
                this.rightArm.xRot = rXRot + Mth.clamp(this.head.xRot - 1.9198622F - (pLivingEntity.isCrouching() ? 0.2617994F : 0.0F), -2.4F, 3.3F);
                this.rightArm.yRot = rYRot + this.head.yRot - 0.2617994F;
                break;
            case TOOT_HORN:
                this.rightArm.xRot = rXRot + Mth.clamp(this.head.xRot, -1.2F, 1.2F) - 1.4835298F;
                this.rightArm.yRot = rYRot + this.head.yRot - ((float) Math.PI / 6F);
            default:
                break;
        }

    }

    private void poseLeftArm(T pLivingEntity, NPCData npcdata) {
        float lYRot = npcdata.getBodyPartTransforms().containsKey("left_arm") ? (float) Math.toRadians(npcdata.getBodyPartTransforms().get("left_arm").getyRot()) : 0;
        float rYRot = npcdata.getBodyPartTransforms().containsKey("right_arm") ? (float) Math.toRadians(npcdata.getBodyPartTransforms().get("right_arm").getyRot()) : 0;
        float lXRot = npcdata.getBodyPartTransforms().containsKey("left_arm") ? (float) Math.toRadians(npcdata.getBodyPartTransforms().get("left_arm").getxRot()) : 0;
        float rXRot = npcdata.getBodyPartTransforms().containsKey("right_arm") ? (float) Math.toRadians(npcdata.getBodyPartTransforms().get("right_arm").getxRot()) : 0;
        switch (this.leftArmPose) {
            case EMPTY:
                this.leftArm.yRot = lYRot;
                break;
            case BLOCK:
                this.leftArm.xRot = lXRot + this.leftArm.xRot * 0.5F - 0.9424779F;
                this.leftArm.yRot = lYRot + ((float) Math.PI / 6F);
                break;
            case ITEM:
                this.leftArm.xRot = lXRot + this.leftArm.xRot * 0.5F - ((float) Math.PI / 10F);
                this.leftArm.yRot = lYRot;
                break;
            case THROW_SPEAR:
                this.leftArm.xRot = lXRot + this.leftArm.xRot * 0.5F - (float) Math.PI;
                this.leftArm.yRot = lYRot;
                break;
            case BOW_AND_ARROW:
                this.rightArm.yRot = rYRot + -0.1F + this.head.yRot - 0.4F;
                this.leftArm.yRot = lYRot + 0.1F + this.head.yRot;
                this.rightArm.xRot = rXRot + (-(float) Math.PI / 2F) + this.head.xRot;
                this.leftArm.xRot = lXRot + (-(float) Math.PI / 2F) + this.head.xRot;
                break;
            case CROSSBOW_CHARGE:
                leftArm.yRot = lYRot + 0.8F;
                rightArm.xRot = rYRot + -0.97079635F;
                leftArm.xRot = rightArm.xRot;
                float f = (float) CrossbowItem.getChargeDuration(pLivingEntity.getUseItem());
                float f1 = Mth.clamp((float) pLivingEntity.getTicksUsingItem(), 0.0F, f);
                float f2 = f1 / f;
                rightArm.yRot = rYRot + Mth.lerp(f2, 0.4F, 0.85F) * -1;
                rightArm.xRot = rXRot + Mth.lerp(f2, rightArm.xRot, (-(float) Math.PI / 2F));
                break;
            case CROSSBOW_HOLD:
                leftArm.yRot = lYRot + 0.3F + head.yRot;
                rightArm.yRot = rYRot + -0.6F + head.yRot;
                leftArm.xRot = lXRot + (-(float) Math.PI / 2F) + head.xRot + 0.1F;
                rightArm.xRot = rXRot + -1.5F + head.xRot;
                break;
            case BRUSH:
                this.leftArm.xRot = lXRot + this.leftArm.xRot * 0.5F - ((float) Math.PI / 5F);
                this.leftArm.yRot = lYRot;
                break;
            case SPYGLASS:
                this.leftArm.xRot = lXRot + Mth.clamp(this.head.xRot - 1.9198622F - (pLivingEntity.isCrouching() ? 0.2617994F : 0.0F), -2.4F, 3.3F);
                this.leftArm.yRot = lYRot + this.head.yRot + 0.2617994F;
                break;
            case TOOT_HORN:
                this.leftArm.xRot = lXRot + Mth.clamp(this.head.xRot, -1.2F, 1.2F) - 1.4835298F;
                this.leftArm.yRot = lYRot + this.head.yRot + ((float) Math.PI / 6F);
            default:
                break;
        }

    }

    private float quadraticArmUpdate(float pLimbSwing) {
        return -65.0F * pLimbSwing + pLimbSwing * pLimbSwing;
    }
}
