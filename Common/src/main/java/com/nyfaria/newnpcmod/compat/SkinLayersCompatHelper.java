package com.nyfaria.newnpcmod.compat;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.RemovalListener;
import com.google.common.cache.RemovalNotification;
import com.mojang.blaze3d.platform.NativeImage;
import com.nyfaria.newnpcmod.api.CustomSkinTexture;
import com.nyfaria.newnpcmod.entity.NPCEntity;
import dev.tr7zw.skinlayers.SkinLayersModBase;
import dev.tr7zw.skinlayers.accessor.HttpTextureAccessor;
import dev.tr7zw.skinlayers.accessor.PlayerSettings;
import dev.tr7zw.skinlayers.accessor.SkullSettings;
import dev.tr7zw.skinlayers.api.SkinLayersAPI;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import org.apache.logging.log4j.Logger;

import java.util.Optional;
import java.util.concurrent.TimeUnit;

public class SkinLayersCompatHelper {
    private static Cache<AbstractTexture, NativeImage> cache;


    static NativeImage getSkinTexture(NPCEntity player) {
        return getTexture(player.getSkinTextureLocation(), (SkullSettings) null);
    }

    static NativeImage getTexture(ResourceLocation resourceLocation, SkullSettings settings) {
        try {
            Optional<Resource> optionalRes = Minecraft.getInstance().getResourceManager().getResource(resourceLocation);
            NativeImage cachedImage;
            if (optionalRes.isPresent()) {
                Resource resource = (Resource) optionalRes.get();
                cachedImage = NativeImage.read(resource.open());
                return cachedImage;
            } else {
                AbstractTexture texture = Minecraft.getInstance().getTextureManager().getTexture(resourceLocation);

                if (texture == null) {
                    return null;
                } else {
                    cachedImage = (NativeImage) cache.getIfPresent(texture);
                    if (cachedImage != null) {
                        try {
                            cachedImage.getPixelRGBA(0, 0);
                            return cachedImage;
                        } catch (Exception var12) {
                            cache.invalidate(texture);
                        }
                    }

                    if (texture instanceof CustomSkinTexture) {
                        NativeImage img = ((CustomSkinTexture) texture).asNative();
                        if (img != null)
                            cache.put(texture, img);
                        return img;
                    } else if (texture instanceof HttpTextureAccessor) {
                        HttpTextureAccessor httpTexture = (HttpTextureAccessor) texture;

                        try {
                            NativeImage img = httpTexture.getImage();
                            if (img != null) {
                                cache.put(texture, img);
                                return img;
                            }
                        } catch (Exception var10) {
                        }

                        return null;
                    } else if (texture instanceof DynamicTexture) {
                        try {
                            NativeImage img = ((DynamicTexture) texture).getPixels();
                            if (img != null) {
                                img.getPixelRGBA(0, 0);
                                return img;
                            }
                        } catch (Exception var11) {
                        }

                        return null;
                    } else {
                        settings.setInitialized(true);
                        Logger var10000 = SkinLayersModBase.LOGGER;
                        String var9 = texture.getClass().getName();
                        var10000.warn("Unable to handle skin " + resourceLocation + ". Potentially a conflict with another mod. (" + var9 + ")");
                        return null;
                    }
                }
            }
        } catch (Exception var13) {
            Exception ex = var13;
            SkinLayersModBase.LOGGER.error("Error while resolving a skin texture.", ex);
            return null;
        }
    }

    public static boolean setup3dLayers(NPCEntity abstractClientPlayerEntity, PlayerSettings settings, boolean thinArms, PlayerModel<NPCEntity> model) {
        ResourceLocation skinLocation = abstractClientPlayerEntity.getSkinTextureLocation();
        if (skinLocation == null) {
            return false;
        } /*else if (skinLocation.equals(settings.getCurrentSkin()) && thinArms == settings.hasThinArms()) {
            return settings.getHeadMesh() != null;
        }*/ else {
            NativeImage skin = getSkinTexture(abstractClientPlayerEntity);
            if (skin != null && skin.getWidth() == 64 && skin.getHeight() == 64) {
                settings.setLeftLegMesh(SkinLayersAPI.getMeshHelper().create3DMesh(skin, 4, 12, 4, 0, 48, true, 0.0F));
                settings.setRightLegMesh(SkinLayersAPI.getMeshHelper().create3DMesh(skin, 4, 12, 4, 0, 32, true, 0.0F));
                if (thinArms) {
                    settings.setLeftArmMesh(SkinLayersAPI.getMeshHelper().create3DMesh(skin, 3, 12, 4, 48, 48, true, -2.0F));
                    settings.setRightArmMesh(SkinLayersAPI.getMeshHelper().create3DMesh(skin, 3, 12, 4, 40, 32, true, -2.0F));
                } else {
                    settings.setLeftArmMesh(SkinLayersAPI.getMeshHelper().create3DMesh(skin, 4, 12, 4, 48, 48, true, -2.0F));
                    settings.setRightArmMesh(SkinLayersAPI.getMeshHelper().create3DMesh(skin, 4, 12, 4, 40, 32, true, -2.0F));
                }

                settings.setTorsoMesh(SkinLayersAPI.getMeshHelper().create3DMesh(skin, 8, 12, 4, 16, 32, true, 0.0F));
                settings.setHeadMesh(SkinLayersAPI.getMeshHelper().create3DMesh(skin, 8, 8, 8, 32, 0, false, 0.6F));
                settings.setCurrentSkin(skinLocation);
                settings.setThinArms(thinArms);
                return true;
            } else {
                settings.setCurrentSkin(skinLocation);
                settings.setThinArms(thinArms);
                settings.clearMeshes();
                return false;
            }
        }
    }

//    public static boolean setup3dLayers(GameProfile gameprofile, SkullSettings settings) {
//        if (gameprofile == null) {
//            return false;
//        } else {
//            ResourceLocation playerSkin = NMSWrapper.getPlayerSkin(gameprofile);
//            if (playerSkin == null) {
//                return false;
//            } else {
//                NativeImage skin = getTexture(playerSkin, settings);
//                if (skin != null && skin.getWidth() == 64 && skin.getHeight() == 64) {
//                    settings.setupHeadLayers(SkinLayersAPI.getMeshHelper().create3DMesh(skin, 8, 8, 8, 32, 0, false, 0.6F));
//                    settings.setInitialized(true);
//                    return true;
//                } else {
//                    return false;
//                }
//            }
//        }
//    }

    static {
        cache = CacheBuilder.newBuilder().expireAfterAccess(60L, TimeUnit.SECONDS).removalListener(new RemovalListener<AbstractTexture, NativeImage>() {
            public void onRemoval(RemovalNotification<AbstractTexture, NativeImage> notification) {
                try {
                    ((NativeImage) notification.getValue()).close();
                } catch (Exception var3) {
                    Exception ex = var3;
                    SkinLayersModBase.LOGGER.error("Error while closing a texture.", ex);
                }

            }
        }).build();
    }
}
