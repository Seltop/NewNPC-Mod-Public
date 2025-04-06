package com.nyfaria.newnpcmod.client.renderers.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.nyfaria.newnpcmod.api.NPCData;
import com.nyfaria.newnpcmod.entity.NPCEntity;
import net.minecraft.client.model.ArmedModel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HeadedModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.commands.arguments.coordinates.RotationArgument;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

public class NPCItemInHandLayer<T extends NPCEntity, M extends EntityModel<T> & ArmedModel & HeadedModel> extends ItemInHandLayer<T, M> {
   private final ItemInHandRenderer itemInHandRenderer;
   private static final float X_ROT_MIN = (-(float)Math.PI / 6F);
   private static final float X_ROT_MAX = ((float)Math.PI / 2F);

   public NPCItemInHandLayer(RenderLayerParent<T, M> pRenderer, ItemInHandRenderer pItemInHandRenderer) {
      super(pRenderer, pItemInHandRenderer);
      this.itemInHandRenderer = pItemInHandRenderer;
   }

   protected void renderArmWithItem(LivingEntity pLivingEntity, ItemStack pItemStack, ItemDisplayContext pDisplayContext, HumanoidArm pArm, PoseStack pPoseStack, MultiBufferSource pBuffer, int pPackedLight) {
      NPCData data = ((NPCEntity)pLivingEntity).getNpcData();

      if (pItemStack.is(Items.SPYGLASS) && data.isUsingHand(pArm)) {
         this.renderArmWithSpyglass(pLivingEntity, pItemStack, pArm, pPoseStack, pBuffer, pPackedLight);
      } else {
         pPoseStack.pushPose();

         Vec3 translation = data.itemTransforms.get(pArm).translation().scale(0.0625F);
         pPoseStack.translate(translation.x, translation.y, translation.z);

         Vec3 rotation = data.itemTransforms.get(pArm).rotation();
         pPoseStack.mulPose(Axis.XP.rotationDegrees((float) rotation.x));
         pPoseStack.mulPose(Axis.YP.rotationDegrees((float) rotation.y));
         pPoseStack.mulPose(Axis.ZP.rotationDegrees((float) rotation.z));

         super.renderArmWithItem(pLivingEntity, pItemStack, pDisplayContext, pArm, pPoseStack, pBuffer, pPackedLight);

         pPoseStack.popPose();
      }

   }

   private void renderArmWithSpyglass(LivingEntity pEntity, ItemStack pStack, HumanoidArm pArm, PoseStack pPoseStack, MultiBufferSource pBuffer, int pCombinedLight) {
      pPoseStack.pushPose();
      ModelPart modelpart = this.getParentModel().getHead();
      float f = modelpart.xRot;
      modelpart.xRot = Mth.clamp(modelpart.xRot, (-(float)Math.PI / 6F), ((float)Math.PI / 2F));
      modelpart.translateAndRotate(pPoseStack);
      modelpart.xRot = f;
      CustomHeadLayer.translateToHead(pPoseStack, false);
      boolean flag = pArm == HumanoidArm.LEFT;
      pPoseStack.translate((flag ? -2.5F : 2.5F) / 16.0F, -0.0625F, 0.0F);
      this.itemInHandRenderer.renderItem(pEntity, pStack, ItemDisplayContext.HEAD, false, pPoseStack, pBuffer, pCombinedLight);
      pPoseStack.popPose();
   }
}