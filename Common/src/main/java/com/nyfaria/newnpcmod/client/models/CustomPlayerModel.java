package com.nyfaria.newnpcmod.client.models;

import com.nyfaria.newnpcmod.api.BodyPartTransforms;
import com.nyfaria.newnpcmod.api.NPCData;
import com.nyfaria.newnpcmod.entity.NPCEntity;
import net.minecraft.client.model.AnimationUtils;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;

public class CustomPlayerModel<T extends NPCEntity> extends PlayerModel<T> {
    public CustomPlayerModel(ModelPart $$0, boolean $$1) {
        super($$0, $$1);
    }

    @Override
    public void setupAnim(T npc, float $$1, float $$2, float $$3, float $$4, float $$5) {
        NPCData npcdata = npc.getNpcData();
        if (npc.getNpcData().isHasLivingAnimations()) {
            super.setupAnim(npc, $$1, $$2, npc.tickCount, $$4, $$5);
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
                AnimationUtils.animateCrossbowCharge(this.rightArm, this.leftArm, pLivingEntity, true);
                break;
            case CROSSBOW_HOLD:
                AnimationUtils.animateCrossbowHold(this.rightArm, this.leftArm, this.head, true);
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
                AnimationUtils.animateCrossbowCharge(this.rightArm, this.leftArm, pLivingEntity, false);
                break;
            case CROSSBOW_HOLD:
                AnimationUtils.animateCrossbowHold(this.rightArm, this.leftArm, this.head, false);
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
}
