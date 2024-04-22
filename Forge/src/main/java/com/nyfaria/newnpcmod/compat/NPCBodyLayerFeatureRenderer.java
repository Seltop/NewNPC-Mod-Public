////
//// Source code recreated from a .class file by IntelliJ IDEA
//// (powered by FernFlower decompiler)
////
//
//package com.nyfaria.newnpcmod.compat;
//
//import com.mojang.blaze3d.vertex.PoseStack;
//import com.mojang.blaze3d.vertex.VertexConsumer;
//import com.nyfaria.newnpcmod.compat.SkinLayersCompatHelper;
//import com.nyfaria.newnpcmod.client.models.CustomPlayerModel;
//import com.nyfaria.newnpcmod.entity.NPCEntity;
//import dev.tr7zw.skinlayers.SkinLayersModBase;
//import dev.tr7zw.skinlayers.SkinUtil;
//import dev.tr7zw.skinlayers.accessor.PlayerEntityModelAccessor;
//import dev.tr7zw.skinlayers.accessor.PlayerSettings;
//import dev.tr7zw.skinlayers.api.LayerFeatureTransformerAPI;
//import dev.tr7zw.skinlayers.api.Mesh;
//import dev.tr7zw.skinlayers.api.PlayerData;
//import dev.tr7zw.skinlayers.render.SolidPixelWrapper;
//import java.util.ArrayList;
//import java.util.Iterator;
//import java.util.List;
//import java.util.function.Function;
//import java.util.function.Supplier;
//import net.minecraft.client.Minecraft;
//import net.minecraft.client.model.PlayerModel;
//import net.minecraft.client.model.geom.ModelPart;
//import net.minecraft.client.renderer.MultiBufferSource;
//import net.minecraft.client.renderer.RenderType;
//import net.minecraft.client.renderer.entity.LivingEntityRenderer;
//import net.minecraft.client.renderer.entity.RenderLayerParent;
//import net.minecraft.client.renderer.entity.layers.RenderLayer;
//import net.minecraft.world.entity.player.PlayerModelPart;
//
//public class NPCBodyLayerFeatureRenderer extends RenderLayer<NPCEntity, CustomPlayerModel<NPCEntity>> {
//    private final boolean thinArms = ((PlayerEntityModelAccessor)this.getParentModel()).hasThinArms();
//    private static final Minecraft mc = Minecraft.getInstance();
//    private final List<Layer> bodyLayers = new ArrayList();
//
//    public NPCBodyLayerFeatureRenderer(RenderLayerParent<NPCEntity, CustomPlayerModel<NPCEntity>> renderLayerParent) {
//        super(renderLayerParent);
//        this.bodyLayers.add(new Layer(PlayerData::getLeftLegMesh, false, PlayerModelPart.LEFT_PANTS_LEG, NPCBodyLayerFeatureRenderer.Shape.LEGS, () -> {
//            return ((PlayerModel)this.getParentModel()).leftLeg;
//        }, () -> {
//            return SkinLayersModBase.config.enableLeftPants;
//        }));
//        this.bodyLayers.add(new Layer(PlayerData::getRightLegMesh, false, PlayerModelPart.RIGHT_PANTS_LEG, NPCBodyLayerFeatureRenderer.Shape.LEGS, () -> {
//            return ((PlayerModel)this.getParentModel()).rightLeg;
//        }, () -> {
//            return SkinLayersModBase.config.enableRightPants;
//        }));
//        this.bodyLayers.add(new Layer(PlayerData::getLeftArmMesh, false, PlayerModelPart.LEFT_SLEEVE, this.thinArms ? NPCBodyLayerFeatureRenderer.Shape.ARMS_SLIM : NPCBodyLayerFeatureRenderer.Shape.ARMS, () -> {
//            return ((PlayerModel)this.getParentModel()).leftArm;
//        }, () -> {
//            return SkinLayersModBase.config.enableLeftSleeve;
//        }));
//        this.bodyLayers.add(new Layer(PlayerData::getRightArmMesh, true, PlayerModelPart.RIGHT_SLEEVE, this.thinArms ? NPCBodyLayerFeatureRenderer.Shape.ARMS_SLIM : NPCBodyLayerFeatureRenderer.Shape.ARMS, () -> {
//            return ((PlayerModel)this.getParentModel()).rightArm;
//        }, () -> {
//            return SkinLayersModBase.config.enableRightSleeve;
//        }));
//        this.bodyLayers.add(new Layer(PlayerData::getTorsoMesh, false, PlayerModelPart.JACKET, NPCBodyLayerFeatureRenderer.Shape.BODY, () -> {
//            return ((PlayerModel)this.getParentModel()).body;
//        }, () -> {
//            return SkinLayersModBase.config.enableJacket;
//        }));
//    }
//
//    public void render(PoseStack poseStack, MultiBufferSource multiBufferSource, int i, NPCEntity player, float f, float g, float h, float j, float k, float l) {
//        if (player.getNpcData().getCachedSkinData()!=null && !player.isInvisible()) {
//            if (mc.level != null) {
//                if (!(mc.player.distanceToSqr(player) > (double)(SkinLayersModBase.config.renderDistanceLOD * SkinLayersModBase.config.renderDistanceLOD))) {
//                    PlayerSettings settings = (PlayerSettings)player;
//                    if (SkinLayersCompatHelper.setup3dLayers(player, settings, this.thinArms, (PlayerModel)this.getParentModel())) {
//                        VertexConsumer vertexConsumer = multiBufferSource.getBuffer(RenderType.entityTranslucent(player.getSkinTextureLocation(), true));
//                        int m = LivingEntityRenderer.getOverlayCoords(player, 0.0F);
//                        this.renderLayers(player, settings, poseStack, vertexConsumer, i, m);
//                    }
//                }
//            }
//        }
//    }
//
//    public void renderLayers(NPCEntity abstractClientPlayer, PlayerSettings settings, PoseStack matrixStack, VertexConsumer vertices, int light, int overlay) {
//        float pixelScaling = SkinLayersModBase.config.baseVoxelSize;
//        float heightScaling = 1.035F;
//        float widthScaling = SkinLayersModBase.config.baseVoxelSize;
//        Iterator var10 = this.bodyLayers.iterator();
//
//        while(var10.hasNext()) {
//            Layer layer = (Layer)var10.next();
//            Mesh mesh = (Mesh)layer.meshGetter.apply(settings);
//            if (mesh != null && abstractClientPlayer.isModelPartShown(layer.modelPart) && ((ModelPart)layer.vanillaGetter.get()).visible && (Boolean)layer.configGetter.get()) {
//                matrixStack.pushPose();
////                LayerFeatureTransformerAPI.getTransformer().transform(abstractClientPlayer, matrixStack, (ModelPart)layer.vanillaGetter.get());
//                ((ModelPart)layer.vanillaGetter.get()).translateAndRotate(matrixStack);
//                float x = 0.0F;
//                float y = 0.0F;
//                if (layer.shape == NPCBodyLayerFeatureRenderer.Shape.ARMS) {
//                    x = 0.998F;
//                } else if (layer.shape == NPCBodyLayerFeatureRenderer.Shape.ARMS_SLIM) {
//                    x = 0.499F;
//                }
//
//                if (layer.shape == NPCBodyLayerFeatureRenderer.Shape.BODY) {
//                    widthScaling = SkinLayersModBase.config.bodyVoxelWidthSize;
//                }
//
//                if (layer.mirrored) {
//                    x *= -1.0F;
//                }
//
//                matrixStack.scale(widthScaling, heightScaling, pixelScaling);
//                y = layer.shape.yOffsetMagicValue;
//                mesh.setPosition(x, y, 0.0F);
//                mesh.render((ModelPart)layer.vanillaGetter.get(), matrixStack, vertices, light, overlay, 1.0F, 1.0F, 1.0F, 1.0F);
//                matrixStack.popPose();
//            }
//        }
//
//    }
//
//    private static record Layer(Function<PlayerSettings, Mesh> meshGetter, boolean mirrored, PlayerModelPart modelPart, Shape shape, Supplier<ModelPart> vanillaGetter, Supplier<Boolean> configGetter) {
//        private Layer(Function<PlayerSettings, Mesh> meshGetter, boolean mirrored, PlayerModelPart modelPart, Shape shape, Supplier<ModelPart> vanillaGetter, Supplier<Boolean> configGetter) {
//            this.meshGetter = meshGetter;
//            this.mirrored = mirrored;
//            this.modelPart = modelPart;
//            this.shape = shape;
//            this.vanillaGetter = vanillaGetter;
//            this.configGetter = configGetter;
//        }
//
//        public Function<PlayerSettings, Mesh> meshGetter() {
//            return this.meshGetter;
//        }
//
//        public boolean mirrored() {
//            return this.mirrored;
//        }
//
//        public PlayerModelPart modelPart() {
//            return this.modelPart;
//        }
//
//        public Shape shape() {
//            return this.shape;
//        }
//
//        public Supplier<ModelPart> vanillaGetter() {
//            return this.vanillaGetter;
//        }
//
//        public Supplier<Boolean> configGetter() {
//            return this.configGetter;
//        }
//    }
//
//    private static enum Shape {
//        HEAD(0.0F, new SolidPixelWrapper.Dimensions(8, 8, 8)),
//        BODY(-0.2F, new SolidPixelWrapper.Dimensions(8, 12, 4)),
//        LEGS(-0.2F, new SolidPixelWrapper.Dimensions(4, 14, 4)),
//        ARMS(-0.1F, new SolidPixelWrapper.Dimensions(4, 14, 4)),
//        ARMS_SLIM(-0.1F, new SolidPixelWrapper.Dimensions(3, 14, 4));
//
//        private final float yOffsetMagicValue;
//        private final SolidPixelWrapper.Dimensions dimensions;
//
//        private Shape(float yOffsetMagicValue, SolidPixelWrapper.Dimensions dimensions) {
//            this.dimensions = dimensions;
//            this.yOffsetMagicValue = yOffsetMagicValue;
//        }
//    }
//}
