
package com.nyfaria.newnpcmod.client.screenshot;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;

import java.io.File;
import java.lang.reflect.Field;

import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.apache.commons.io.FileUtils;
import org.jetbrains.annotations.Nullable;

public class ScreenshotHelper {
    public ScreenshotHelper() {
    }

    private static void _grab(File pGameDirectory, @Nullable String pScreenshotName, RenderTarget pBuffer, int screenShotSize) {
        NativeImage nativeimage = takeHighQualityScreenshot(pBuffer, screenShotSize);
        File file1 = new File(pGameDirectory, "screenshots");
        file1.mkdir();
        File file2;
        if (pScreenshotName == null) {
            file2 = FileUtils.getFile(file1);
        } else {
            file2 = new File(file1, pScreenshotName);
        }

        File file3 = file2;
        Object object1 = null;
        Util.ioPool().execute(() -> {
            try {
                nativeimage.writeToFile(file3);
                MutableComponent var8 = Component.literal(file3.getName()).withStyle(ChatFormatting.UNDERLINE).withStyle((p_168606_1_) -> {
                    return p_168606_1_.withClickEvent(new ClickEvent(ClickEvent.Action.OPEN_FILE, file3.getAbsolutePath()));
                });
            } catch (Exception var6) {
                Exception exception1 = var6;
                exception1.printStackTrace();
            } finally {
                nativeimage.close();
            }

        });
    }

    public static NativeImage takeHighQualityScreenshot(RenderTarget pBuffer, int renderQuality) {
        boolean isAntialiasing = ScreenShotManager.IRIS_SHADERS_WERE_ENABLED;
        Minecraft minecraft = Minecraft.getInstance();
        Window window = minecraft.getWindow();
        int i = window.getWidth();
        int j = window.getHeight();
        int k = minecraft.options.guiScale().get();
        int l = window.calculateScale(minecraft.options.guiScale().get(), minecraft.options.forceUnicodeFont().get());
        boolean flag = !isAntialiasing && renderQuality > 1;
        if (flag) {
            minecraft.options.guiScale().set(l * renderQuality);

            try {
                MojangWindowUtil.frameBufferResize(window, i * renderQuality, j * renderQuality);
            } catch (Exception var11) {
                Exception exception = var11;
                exception.printStackTrace();
            }

            GlStateManager._clear(16640, false);
            minecraft.getMainRenderTarget().bindWrite(true);
            RenderSystem.getModelViewStack().pushPose();
            minecraft.gameRenderer.render(minecraft.getFrameTime(), System.nanoTime(), true);
            RenderSystem.getModelViewStack().popPose();
            RenderSystem.applyModelViewMatrix();
        }

        NativeImage nativeimage = takeScreenshot(pBuffer);
        if (flag) {
            minecraft.getMainRenderTarget().unbindWrite();
            minecraft.options.guiScale().set(k);
            MojangWindowUtil.frameBufferResize(window, i, j);
        }

        return nativeimage;
    }

    private static void downloadFromFramebuffer(NativeImage image) {
        RenderSystem.assertOnRenderThread();
        GlStateManager._pixelStore(3333, 4);

        try {
            Field pixelsField = NativeImage.class.getDeclaredField("pixels");
            pixelsField.setAccessible(true);
            long pixels = pixelsField.getLong(image);
            GlStateManager._readPixels(0, 0, image.getWidth(), image.getHeight(), 6408, 5121, pixels);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            e.printStackTrace();
        }
    }

    public static NativeImage takeScreenshot(RenderTarget pFramebuffer) {
        boolean isAntialiasing = IrisAPIHelper.areShadersEnabled();
        if (isAntialiasing) {
            NativeImage nativeimage1 = new NativeImage(pFramebuffer.width, pFramebuffer.height, false);
            downloadFromFramebuffer(nativeimage1);
            nativeimage1.flipY();
            return nativeimage1;
        } else {
            int i = pFramebuffer.width;
            int j = pFramebuffer.height;
            NativeImage nativeimage = new NativeImage(i, j, false);
            RenderSystem.bindTexture(pFramebuffer.getColorTextureId());
            nativeimage.downloadTexture(0, true);
            nativeimage.flipY();
            return nativeimage;
        }
    }
}
