//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//

package com.nyfaria.newnpcmod.compat;

import com.google.common.collect.Sets;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.nyfaria.newnpcmod.client.models.CustomPlayerModel;
import com.nyfaria.newnpcmod.entity.NPCEntity;
import dev.tr7zw.skinlayers.SkinLayersModBase;
import dev.tr7zw.skinlayers.accessor.PlayerEntityModelAccessor;
import dev.tr7zw.skinlayers.accessor.PlayerSettings;
import dev.tr7zw.skinlayers.api.Mesh;
import dev.tr7zw.skinlayers.api.PlayerData;
import dev.tr7zw.skinlayers.versionless.util.wrapper.SolidPixelWrapper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Supplier;

public class CustomLayerFeatureRenderer extends RenderLayer<NPCEntity, CustomPlayerModel<NPCEntity>> {
    static final Minecraft mc = Minecraft.getInstance();
    final Set<Item> hideHeadLayers;
    final List<Layer> bodyLayers;
    final boolean thinArms;

    public CustomLayerFeatureRenderer(RenderLayerParent<NPCEntity, CustomPlayerModel<NPCEntity>> renderLayerParent) {
        super(renderLayerParent);
        this.hideHeadLayers = Sets.newHashSet(new Item[]{Items.ZOMBIE_HEAD, Items.CREEPER_HEAD, Items.DRAGON_HEAD, Items.SKELETON_SKULL, Items.WITHER_SKELETON_SKULL});
        this.bodyLayers = new ArrayList();
        this.thinArms = ((PlayerEntityModelAccessor)this.getParentModel()).hasThinArms();
        this.bodyLayers.add(new Layer(PlayerData::getHeadMesh, false, PlayerModelPart.HAT, CustomLayerFeatureRenderer.Shape.HEAD, () -> {
            return ((CustomPlayerModel)this.getParentModel()).head;
        }, (player) -> {
            ItemStack itemStack = player.getItemBySlot(EquipmentSlot.HEAD);
            return itemStack != null && this.hideHeadLayers.contains(itemStack.getItem()) ? false : SkinLayersModBase.config.enableHat;
        }));
        this.bodyLayers.add(new Layer(PlayerData::getLeftLegMesh, false, PlayerModelPart.LEFT_PANTS_LEG, CustomLayerFeatureRenderer.Shape.LEGS, () -> {
            return ((CustomPlayerModel)this.getParentModel()).leftLeg;
        }, (player) -> {
            return SkinLayersModBase.config.enableLeftPants;
        }));
        this.bodyLayers.add(new Layer(PlayerData::getRightLegMesh, false, PlayerModelPart.RIGHT_PANTS_LEG, CustomLayerFeatureRenderer.Shape.LEGS, () -> {
            return ((CustomPlayerModel)this.getParentModel()).rightLeg;
        }, (player) -> {
            return SkinLayersModBase.config.enableRightPants;
        }));
        this.bodyLayers.add(new Layer(PlayerData::getLeftArmMesh, false, PlayerModelPart.LEFT_SLEEVE, this.thinArms ? CustomLayerFeatureRenderer.Shape.ARMS_SLIM : CustomLayerFeatureRenderer.Shape.ARMS, () -> {
            return ((CustomPlayerModel)this.getParentModel()).leftArm;
        }, (player) -> {
            return SkinLayersModBase.config.enableLeftSleeve;
        }));
        this.bodyLayers.add(new Layer(PlayerData::getRightArmMesh, true, PlayerModelPart.RIGHT_SLEEVE, this.thinArms ? CustomLayerFeatureRenderer.Shape.ARMS_SLIM : CustomLayerFeatureRenderer.Shape.ARMS, () -> {
            return ((CustomPlayerModel)this.getParentModel()).rightArm;
        }, (player) -> {
            return SkinLayersModBase.config.enableRightSleeve;
        }));
        this.bodyLayers.add(new Layer(PlayerData::getTorsoMesh, false, PlayerModelPart.JACKET, CustomLayerFeatureRenderer.Shape.BODY, () -> {
            return ((CustomPlayerModel)this.getParentModel()).body;
        }, (player) -> {
            return SkinLayersModBase.config.enableJacket;
        }));
    }

    public void render(PoseStack poseStack, MultiBufferSource multiBufferSource, int i, NPCEntity player, float f, float g, float h, float j, float k, float l) {
        if (!player.isInvisible()) {
            if (mc.level != null) {
                if (!(mc.player.distanceToSqr(player) > (double)(SkinLayersModBase.config.renderDistanceLOD * SkinLayersModBase.config.renderDistanceLOD))) {
                    PlayerSettings settings = (PlayerSettings)player;
                    if (SkinLayersCompatHelper.setup3dLayers(player, settings, this.thinArms, this.getParentModel())) {
                        VertexConsumer vertexConsumer = multiBufferSource.getBuffer(RenderType.entityTranslucent(player.getSkinTextureLocation(), true));
                        int m = LivingEntityRenderer.getOverlayCoords(player, 0.0F);
                        this.renderLayers(player, settings, poseStack, vertexConsumer, i, m);
                    }
                }
            }
        }
    }

    public void renderLayers(NPCEntity NPCEntity, PlayerSettings settings, PoseStack matrixStack, VertexConsumer vertices, int light, int overlay) {
        float pixelScaling = SkinLayersModBase.config.baseVoxelSize;
        float heightScaling = 1.035F;
        float widthScaling = SkinLayersModBase.config.baseVoxelSize;
        Iterator var10 = this.bodyLayers.iterator();

        while(var10.hasNext()) {
            Layer layer = (Layer)var10.next();
            Mesh mesh = (Mesh)layer.meshGetter.apply(settings);
            if (mesh != null && NPCEntity.isModelPartShown(layer.modelPart) && layer.vanillaGetter.get().visible && (Boolean)layer.configGetter.apply(NPCEntity)) {
                matrixStack.pushPose();
//                LayerFeatureTransformerAPI.getTransformer().transform(NPCEntity, matrixStack, (ModelPart)layer.vanillaGetter.get());
                layer.vanillaGetter.get().translateAndRotate(matrixStack);
                float x = 0.0F;
                float y = 0.0F;
                if (layer.shape == CustomLayerFeatureRenderer.Shape.ARMS) {
                    x = 0.998F;
                } else if (layer.shape == CustomLayerFeatureRenderer.Shape.ARMS_SLIM) {
                    x = 0.499F;
                }

                if (layer.shape == CustomLayerFeatureRenderer.Shape.BODY) {
                    widthScaling = SkinLayersModBase.config.bodyVoxelWidthSize;
                }

                if (layer.mirrored) {
                    x *= -1.0F;
                }

                if (layer.shape == CustomLayerFeatureRenderer.Shape.HEAD) {
                    float voxelSize = SkinLayersModBase.config.headVoxelSize;
                    matrixStack.translate(0.0, -0.25, 0.0);
                    matrixStack.scale(voxelSize, voxelSize, voxelSize);
                    matrixStack.translate(0.0, 0.25, 0.0);
                    matrixStack.translate(0.0, -0.04, 0.0);
                } else {
                    matrixStack.scale(widthScaling, heightScaling, pixelScaling);
                    y = layer.shape.yOffsetMagicValue;
                }

                mesh.setPosition(x, y, 0.0F);
                mesh.render((ModelPart)layer.vanillaGetter.get(), matrixStack, vertices, light, overlay, 1.0F, 1.0F, 1.0F, 1.0F);
                matrixStack.popPose();
            }
        }

    }

    private static class Layer {
        final Function<PlayerSettings, Mesh> meshGetter;
        final boolean mirrored;
        final PlayerModelPart modelPart;
        final Shape shape;
        final Supplier<ModelPart> vanillaGetter;
        final Function<NPCEntity, Boolean> configGetter;

        public Layer(Function<PlayerSettings, Mesh> meshGetter, boolean mirrored, PlayerModelPart modelPart, Shape shape, Supplier<ModelPart> vanillaGetter, Function<NPCEntity, Boolean> configGetter) {
            this.meshGetter = meshGetter;
            this.mirrored = mirrored;
            this.modelPart = modelPart;
            this.shape = shape;
            this.vanillaGetter = vanillaGetter;
            this.configGetter = configGetter;
        }
    }

    private static enum Shape {
        HEAD(0.0F, new SolidPixelWrapper.Dimensions(8, 8, 8)),
        BODY(-0.2F, new SolidPixelWrapper.Dimensions(8, 12, 4)),
        LEGS(-0.2F, new SolidPixelWrapper.Dimensions(4, 14, 4)),
        ARMS(-0.1F, new SolidPixelWrapper.Dimensions(4, 14, 4)),
        ARMS_SLIM(-0.1F, new SolidPixelWrapper.Dimensions(3, 14, 4));

        final float yOffsetMagicValue;
        final SolidPixelWrapper.Dimensions dimensions;

        Shape(float yOffsetMagicValue, SolidPixelWrapper.Dimensions dimensions) {
            this.dimensions = dimensions;
            this.yOffsetMagicValue = yOffsetMagicValue;
        }
    }
}
