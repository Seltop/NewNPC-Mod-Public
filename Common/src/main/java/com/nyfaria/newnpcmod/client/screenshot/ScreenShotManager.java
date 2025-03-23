
package com.nyfaria.newnpcmod.client.screenshot;

import com.mojang.blaze3d.platform.NativeImage;
import com.nyfaria.newnpcmod.mixin.EntityRenderDispatcherMixin;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import marvin.image.MarvinImage;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ParticleStatus;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

public class ScreenShotManager {
    public static MarvinImage FULL_FRAME;
    public static MarvinImage BACKGROUND;
    private static Level prevLevel;
    public static boolean otherContainer = false;
    public static boolean renderingShadows;
    public static boolean isHidingGui;
    public static boolean IRIS_SHADERS_WERE_ENABLED = false;
    public static boolean HIDE_PARTICLES = false;
    public static boolean IS_RENDERING_SKY = true;
    public static boolean IS_RENDERING_BLOCKS = true;
    public static boolean IS_RENDERING_ENTITIES = true;
    public static int RENDER_METHOD = 0;
    public static Color SKY_COLOR;
    public static long TICKS;
    public static long SCREENSHOT_BEGIN_TICK;
    public static boolean SCREENSHOTTING;
    public static int SCREENSHOT_COUNT;
    public static int TOTAL_SCREENSHOT_COUNT;
    public static int RENDER_QUALITY;
    public static int CURRENT_ENTITY;
    public static int VISIBLE_NPC_COUNT;
    public static List<Entity> VISIBLE_NPCS;
    public static Entity CURRENT_NPC;
    private static final List<NativeImage> images;

    public ScreenShotManager() {
    }

    public static void onRenderTick() {
        Minecraft mc = Minecraft.getInstance();
        if (SCREENSHOTTING && TICKS - SCREENSHOT_BEGIN_TICK >= 40L) {
            if (mc.screen != null) {
                mc.screen.onClose();
                mc.screen = null;
                if (RENDER_METHOD != 0) {
                    if (RENDER_METHOD == 1) {
                        SCREENSHOT_COUNT = 1;
                    }

                    renderingShadows = ((EntityRenderDispatcherMixin)mc.getEntityRenderDispatcher()).shouldRenderShadow();
                    mc.getEntityRenderDispatcher().setRenderShadow(false);
                    isHidingGui = mc.options.hideGui;
                    mc.options.hideGui = true;
                }

                SCREENSHOT_BEGIN_TICK = TICKS;
                return;
            }

            System.out.println("Screenshotting!");
            NativeImage image = ScreenshotFeatureHelper.screenshot(RENDER_QUALITY);
            if (SCREENSHOT_COUNT == 1) {
                images.clear();
                IS_RENDERING_ENTITIES = false;
                IS_RENDERING_BLOCKS = true;
                IS_RENDERING_SKY = true;
                FULL_FRAME = ScreenshotFeatureHelper.fromNativeImage(image);
                SCREENSHOT_BEGIN_TICK = TICKS;
                ++SCREENSHOT_COUNT;
                HIDE_PARTICLES = true;
                IS_RENDERING_ENTITIES = false;
                IS_RENDERING_BLOCKS = true;
                IS_RENDERING_SKY = true;
                Minecraft.getInstance().options.particles().set(ParticleStatus.ALL);
            } else if (SCREENSHOT_COUNT == 2) {
                BACKGROUND = ScreenshotFeatureHelper.fromNativeImage(image);
                HIDE_PARTICLES = false;
                IS_RENDERING_ENTITIES = true;
                IS_RENDERING_BLOCKS = false;
                IS_RENDERING_SKY = false; // <- This is the line that makes the sky green. Change to false & see comment further down to re-enable functionality.
                SCREENSHOT_BEGIN_TICK = TICKS;
                ++SCREENSHOT_COUNT;
                boolean shaders = IrisAPIHelper.areShadersEnabled();
                if (shaders) {
                    IRIS_SHADERS_WERE_ENABLED = true;
                    IrisAPIHelper.setShadersEnabledAndApply(false);
                }
            } else if (SCREENSHOT_COUNT == 3) {
                CURRENT_ENTITY = 0;
                CURRENT_NPC = VISIBLE_NPCS.get(CURRENT_ENTITY);
                SCREENSHOT_BEGIN_TICK = TICKS;
                ++SCREENSHOT_COUNT;
                images.add(image);
            } else if ((CURRENT_ENTITY < VISIBLE_NPC_COUNT && VISIBLE_NPC_COUNT > 1 && SCREENSHOT_COUNT != -1)) {
                ++CURRENT_ENTITY;
                if (CURRENT_ENTITY >= VISIBLE_NPC_COUNT) {
                    SCREENSHOT_COUNT = -1;
                } else {
                    CURRENT_NPC = VISIBLE_NPCS.get(CURRENT_ENTITY);
                    SCREENSHOT_BEGIN_TICK = TICKS;
                    ++SCREENSHOT_COUNT;
                }

                images.add(image);
            } else {
                SCREENSHOT_COUNT = -1;
            }

            if (SCREENSHOT_COUNT == -1) {
                if (!IS_RENDERING_SKY) {
                    HIDE_PARTICLES = false;
                }


                IS_RENDERING_ENTITIES = true;
                IS_RENDERING_BLOCKS = true;
                IS_RENDERING_SKY = true;
                HIDE_PARTICLES = false;
                if (IRIS_SHADERS_WERE_ENABLED && !IrisAPIHelper.areShadersEnabled()) {
                    IrisAPIHelper.setShadersEnabledAndApply(true);
                    IRIS_SHADERS_WERE_ENABLED = false;
                }

                if (RENDER_METHOD == 1) {
                    Util.ioPool().execute(() -> {
                        images.forEach((imageFL) -> {
                            CombineByMask combineByMask = new CombineByMask();
                            combineByMask.load();
                            combineByMask.setAttribute("combinationImage", FULL_FRAME.clone());
                            MarvinImage transparent = ScreenshotFeatureHelper.fromNativeImage(imageFL);
                            combineByMask.process(transparent.clone(), transparent);
                            ScreenshotFeatureHelper.saveImage(transparent);
                        });
                        ScreenshotFeatureHelper.saveImage(BACKGROUND);
                        BACKGROUND = null;
                        FULL_FRAME = null;
                        mc.player.sendSystemMessage(Component.literal("Your screenshots have been processed!").withStyle(ChatFormatting.DARK_GREEN));
                    });
                    SCREENSHOTTING = false;
                    SCREENSHOT_COUNT = 0;
                    CURRENT_NPC = null;
                    if (RENDER_METHOD != 0) {
                        mc.getEntityRenderDispatcher().setRenderShadow(renderingShadows);
                        mc.options.hideGui = isHidingGui;
                    }
                }
            }
        }

    }

    static {
        SKY_COLOR = Color.GREEN;
        TICKS = 0L;
        SCREENSHOT_BEGIN_TICK = 0L;
        SCREENSHOTTING = false;
        SCREENSHOT_COUNT = 0;
        TOTAL_SCREENSHOT_COUNT = 2;
        RENDER_QUALITY = 1;
        CURRENT_ENTITY = 0;
        VISIBLE_NPC_COUNT = 0;
        VISIBLE_NPCS = new ArrayList<>();
        CURRENT_NPC = null;
        images = new ArrayList<>();
    }
}
