package com.nyfaria.newnpcmod.client.screenshot;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import javax.imageio.ImageIO;

import com.nyfaria.newnpcmod.client.ImageFixer;
import marvin.color.MarvinColorModelConverter;
import marvin.image.MarvinImage;
import marvin.io.MarvinImageIO;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;

public class ScreenshotFeatureHelper {
    public ScreenshotFeatureHelper() {
    }

    public static NativeImage screenshot(int renderQuality) {
        return ScreenshotHelper.takeHighQualityScreenshot(Minecraft.getInstance().getMainRenderTarget(), renderQuality);
    }

    private static File getFile(File pGameDirectory) {
        String s = Util.getFilenameFormattedDateTime();
        int i = 1;

        while(true) {
            File file1 = new File(pGameDirectory, s + (i == 1 ? "" : "_" + i) + ".png");
            if (!file1.exists()) {
                return file1;
            }

            ++i;
        }
    }

    public static void saveImage(MarvinImage importedImage) {
        File screenshots = new File(Minecraft.getInstance().gameDirectory, "screenshots");
        screenshots.mkdir();
        File target = getFile(screenshots);
        MarvinImageIO.saveImage(importedImage, target.getPath());
        if (IrisAPIHelper.isAvailable()) {
            ImageFixer.fix(target.getPath(), 0);
        }

    }

    public static void saveImage(NativeImage image) {
        byte[] bytes = new byte[0];

        try {
            bytes = image.asByteArray();
        } catch (IOException var6) {
	        var6.printStackTrace();
        }

        InputStream is = new ByteArrayInputStream(bytes);
        BufferedImage bufferedImage = null;

        try {
            bufferedImage = ImageIO.read(is);
        } catch (IOException var5) {
            IOException e = var5;
            e.printStackTrace();
        }

        MarvinImage importedImage = new MarvinImage(bufferedImage);
        saveImage(importedImage);
    }

    public static MarvinImage fromNativeImage(NativeImage image) {
        byte[] bytes = new byte[0];

        try {
            bytes = image.asByteArray();
        } catch (IOException var6) {
            IOException e = var6;
            e.printStackTrace();
        }

        InputStream is = new ByteArrayInputStream(bytes);
        BufferedImage bufferedImage = null;

        try {
            bufferedImage = ImageIO.read(is);
        } catch (IOException var5) {
            IOException e = var5;
            e.printStackTrace();
        }

        return new MarvinImage(bufferedImage);
    }

    public static MarvinImage processTransparentVersion(NativeImage image) {
        return processTransparentVersion(fromNativeImage(image));
    }

    public static MarvinImage processTransparentVersion(MarvinImage image) {
        MarvinImage imageOut = new MarvinImage(image.getWidth(), image.getHeight());
        greenToTransparency(image, imageOut);
        return imageOut;
    }

    public static MarvinImage saveTransparentVersion(NativeImage image) {
        MarvinImage imageOut = processTransparentVersion(image);
        saveImage(imageOut);
        return imageOut;
    }

    private static void greenToTransparency(MarvinImage imageIn, MarvinImage imageOut) {
        for(int y = 0; y < imageIn.getHeight(); ++y) {
            for(int x = 0; x < imageIn.getWidth(); ++x) {
                int color = imageIn.getIntColor(x, y);
                int r = imageIn.getIntComponent0(x, y);
                int g = imageIn.getIntComponent1(x, y);
                int b = imageIn.getIntComponent2(x, y);
                double[] hsv = MarvinColorModelConverter.rgbToHsv(new int[]{color});
                if (g == 255 && r == 0 && b == 0) {
                    imageOut.setIntColor(x, y, 0, 127, 127, 127);
                } else {
                    imageOut.setIntColor(x, y, color);
                }
            }
        }

    }

    private static void reduceGreen(MarvinImage image) {
        for(int y = 0; y < image.getHeight(); ++y) {
            for(int x = 0; x < image.getWidth(); ++x) {
                int r = image.getIntComponent0(x, y);
                int g = image.getIntComponent1(x, y);
                int b = image.getIntComponent2(x, y);
                int color = image.getIntColor(x, y);
                double[] hsv = MarvinColorModelConverter.rgbToHsv(new int[]{color});
                if (hsv[0] >= 60.0 && hsv[0] <= 130.0 && hsv[1] >= 0.15 && hsv[2] > 0.15) {
                    if (r * b != 0 && (double)(g * g / (r * b)) >= 1.5) {
                        image.setIntColor(x, y, 255, (int)((double)r * 1.4), g, (int)((double)b * 1.4));
                    } else {
                        image.setIntColor(x, y, 255, (int)((double)r * 1.2), g, (int)((double)b * 1.2));
                    }
                }
            }
        }

    }

    private static void setPixelRGBA(int pX, int pY, int pAbgrColor, int width, long pixels) {
        long i = ((long)pX + (long)pY * (long)width) * 4L;
        MemoryUtil.memPutInt(pixels + i, pAbgrColor);
    }

    private static int getPixelRGBA(int pX, int pY, int width, long pixels) {
        long i = ((long)pX + (long)pY * (long)width) * 4L;
        return MemoryUtil.memGetInt(pixels + i);
    }

    public static MarvinImage takeTransparentScreenshot() {
        RenderTarget pFramebuffer = Minecraft.getInstance().getMainRenderTarget();
        int width = pFramebuffer.width;
        int height = pFramebuffer.height;
        int size = width * height * 4;
        long pixels = MemoryUtil.nmemAlloc((long)size);
        MarvinImage marvinImage = new MarvinImage(width, height);
        RenderSystem.bindTexture(pFramebuffer.getColorTextureId());
        RenderSystem.assertOnRenderThread();
        GlStateManager._pixelStore(3333, 4);
        GlStateManager._getTexImage(3553, 0, 6408, 5121, pixels);

        for(int i = 0; i < height; ++i) {
            for(int j = 0; j < width; ++j) {
                setPixelRGBA(j, i, getPixelRGBA(j, i, width, pixels) | -16777216, width, pixels);
            }
        }

        MemoryStack memorystack = MemoryStack.stackPush();

        try {
            int i = 4;
            int j = width * i;
            long k = memorystack.nmalloc(j);

            for(int l = 0; l < height / 2; ++l) {
                int i1 = l * width * i;
                int j1 = (height - 1 - l) * width * i;
                MemoryUtil.memCopy(pixels + (long)i1, k, (long)j);
                MemoryUtil.memCopy(pixels + (long)j1, pixels + (long)i1, (long)j);
                MemoryUtil.memCopy(k, pixels + (long)j1, (long)j);
            }
        } catch (Throwable var16) {
            if (memorystack != null) {
                try {
                    memorystack.close();
                } catch (Throwable var15) {
                    var16.addSuppressed(var15);
                }
            }

            throw var16;
        }

        if (memorystack != null) {
            memorystack.close();
        }

        return marvinImage;
    }
}
