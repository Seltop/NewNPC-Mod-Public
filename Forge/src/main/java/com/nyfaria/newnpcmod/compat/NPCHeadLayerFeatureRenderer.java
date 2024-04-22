////
//// Source code recreated from a .class file by IntelliJ IDEA
//// (powered by FernFlower decompiler)
////
//
//package com.nyfaria.newnpcmod.compat;
//
//import com.google.common.collect.Sets;
//import com.mojang.blaze3d.vertex.PoseStack;
//import com.mojang.blaze3d.vertex.VertexConsumer;
//import com.nyfaria.newnpcmod.compat.SkinLayersCompatHelper;
//import com.nyfaria.newnpcmod.client.models.CustomPlayerModel;
//import com.nyfaria.newnpcmod.entity.NPCEntity;
//import dev.tr7zw.skinlayers.SkinLayersModBase;
//import dev.tr7zw.skinlayers.SkinUtil;
//import dev.tr7zw.skinlayers.accessor.PlayerEntityModelAccessor;
//import dev.tr7zw.skinlayers.accessor.PlayerSettings;
//import net.minecraft.client.Minecraft;
//import net.minecraft.client.renderer.MultiBufferSource;
//import net.minecraft.client.renderer.RenderType;
//import net.minecraft.client.renderer.entity.LivingEntityRenderer;
//import net.minecraft.client.renderer.entity.RenderLayerParent;
//import net.minecraft.client.renderer.entity.layers.RenderLayer;
//import net.minecraft.world.entity.EquipmentSlot;
//import net.minecraft.world.entity.player.PlayerModelPart;
//import net.minecraft.world.item.Item;
//import net.minecraft.world.item.ItemStack;
//import net.minecraft.world.item.Items;
//
//import java.util.Set;
//
//public class NPCHeadLayerFeatureRenderer extends RenderLayer<NPCEntity, CustomPlayerModel<NPCEntity>> {
//    private Set<Item> hideHeadLayers;
//    private static final Minecraft mc = Minecraft.getInstance();
//    private final boolean thinArms;
//
//    public NPCHeadLayerFeatureRenderer(RenderLayerParent<NPCEntity, CustomPlayerModel<NPCEntity>> renderLayerParent) {
//        super(renderLayerParent);
//        this.hideHeadLayers = Sets.newHashSet(new Item[]{Items.ZOMBIE_HEAD, Items.CREEPER_HEAD, Items.DRAGON_HEAD, Items.SKELETON_SKULL, Items.WITHER_SKELETON_SKULL});
//        this.thinArms = ((PlayerEntityModelAccessor)this.getParentModel()).hasThinArms();
//    }
//
//    public void render(PoseStack poseStack, MultiBufferSource multiBufferSource, int i, NPCEntity player, float f, float g, float h, float j, float k, float l) {
//        if (!player.isInvisible() && SkinLayersModBase.config.enableHat) {
//            if (mc.level != null) {
//                if (!(mc.player.distanceToSqr(player) > (double)(SkinLayersModBase.config.renderDistanceLOD * SkinLayersModBase.config.renderDistanceLOD))) {
//                    ItemStack itemStack = player.getItemBySlot(EquipmentSlot.HEAD);
//                    if (itemStack == null || !this.hideHeadLayers.contains(itemStack.getItem())) {
//                        if (itemStack == null || itemStack.getItem() != Items.PLAYER_HEAD || SkinLayersModBase.disguiseHeadsCompatibility) {
//                            PlayerSettings settings = (PlayerSettings)player;
//                            if (SkinLayersCompatHelper.setup3dLayers(player, settings, this.thinArms, (CustomPlayerModel)this.getParentModel())) {
//                                VertexConsumer vertexConsumer = multiBufferSource.getBuffer(RenderType.entityTranslucent(player.getSkinTextureLocation(), true));
//                                int overlay = LivingEntityRenderer.getOverlayCoords(player, 0.0F);
//                                this.renderCustomHelmet(settings, player, poseStack, vertexConsumer, i, overlay);
//                            }
//                        }
//                    }
//                }
//            }
//        }
//    }
//
//    public void renderCustomHelmet(PlayerSettings settings, NPCEntity NPCEntity, PoseStack matrixStack, VertexConsumer vertices, int light, int overlay) {
//        if (settings.getHeadMesh() != null) {
//            if (((CustomPlayerModel)this.getParentModel()).head.visible && NPCEntity.isModelPartShown(PlayerModelPart.HAT)) {
//                float voxelSize = SkinLayersModBase.config.headVoxelSize;
//                matrixStack.pushPose();
//                ((CustomPlayerModel)this.getParentModel()).head.translateAndRotate(matrixStack);
//                matrixStack.translate(0.0, -0.25, 0.0);
//                matrixStack.scale(voxelSize, voxelSize, voxelSize);
//                matrixStack.translate(0.0, 0.25, 0.0);
//                matrixStack.translate(0.0, -0.04, 0.0);
//                settings.getHeadMesh().render(((CustomPlayerModel)this.getParentModel()).head, matrixStack, vertices, light, overlay, 1.0F, 1.0F, 1.0F, 1.0F);
//                matrixStack.popPose();
//            }
//        }
//    }
//}
