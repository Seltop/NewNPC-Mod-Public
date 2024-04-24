package com.nyfaria.newnpcmod.client;

import com.mojang.blaze3d.platform.NativeImage;
import com.nyfaria.newnpcmod.Constants;
import com.nyfaria.newnpcmod.api.CapeEnum;
import com.nyfaria.newnpcmod.api.CustomSkinManager;
import com.nyfaria.newnpcmod.api.SkinDownloader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;

import java.awt.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

public class ImageHandler {
    public static final ResourceLocation COLOR_WHEEL = new ResourceLocation(Constants.MODID, "color_wheel");


    public static void createTextures() {
        Minecraft.getInstance().getTextureManager().register(COLOR_WHEEL, makeColorWheel(1f));
        Arrays.stream(CapeEnum.values()).forEach(
                capeEnum -> {
                    try {
                        CustomSkinManager.getOrCreateMinecraftCapeTexture(SkinDownloader.getTextureBufferFromURL(capeEnum.getUrl()));
                    } catch (IOException exception) {
                        exception.printStackTrace();
                    }
                }
        );

        Path dir = Path.of(System.getProperty("user.home") + "\\.lunarclient\\textures\\assets\\lunar\\cosmetics\\cloaks");
        if (Files.isDirectory(dir)) {
            try {
                Files.list(dir).forEach(
                        path -> {
                            try {
                                if(!path.getFileName().toString().endsWith(".mcmeta")) {
                                    CustomSkinManager.getOrCreateLunarCapeTexture(SkinDownloader.getTextureBufferFromURL(path.toUri().toURL().toString()));
                                }
                            } catch (IOException e) {

                            }
                        }
                );
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }

    }


    public static DynamicTexture makeColorWheel(float value) {

        int radius = 200;
        final int diameter = radius * 2;
        final double radius2 = radius * radius;
        float hue, sat;
        final double PI2 = 2 * Math.PI;
        double dist2;
        int rgb;
        NativeImage buffer = new NativeImage(diameter, diameter, false);
        for (int x = 0; x < diameter; x++) {
            for (int y = 0; y < diameter; y++) {
                dist2 = distance2(x, y, radius, radius);
                if (dist2 > radius2) {
                    buffer.setPixelRGBA(x, y, 0xFFFFFF);
                    continue;
                }
                hue = (float) (Math.atan2(y - radius, x - radius) / PI2);
                sat = (float) Math.sqrt((float) dist2) / (float) radius;
                rgb = Color.HSBtoRGB(-hue - (1f / 3f), sat, value);
                buffer.setPixelRGBA(x, y, rgb);

            }
        }
        return new DynamicTexture(buffer);
    }

    static int distance2(int x1, int y1, int x2, int y2) {
        int a = x2 - x1;
        int b = y2 - y1;
        return a * a + b * b;
    }

    public static DynamicTexture makeColorWheelOld() {
        int rad = 200;
        NativeImage img = new NativeImage(rad, rad, false);
        // Center Point (MIDDLE, MIDDLE)
        int centerX = (img.getWidth() / 2);
        int centerY = (img.getHeight() / 2);
        int radius = (img.getWidth() / 2) * (img.getWidth() / 2);

        // Red Source is (RIGHT, MIDDLE)
        int redX = img.getWidth();
        int redY = img.getHeight() / 2;
        int redRad = img.getWidth() * img.getWidth();

        // Green Source is (LEFT, MIDDLE)
        int greenX = 0;
        int greenY = img.getHeight() / 2;
        int greenRad = img.getWidth() * img.getWidth();

        // Blue Source is (MIDDLE, BOTTOM)
        int blueX = img.getWidth() / 2;
        int blueY = img.getHeight();
        int blueRad = img.getWidth() * img.getWidth();

        int rgb = 0xFFFFFF;
        for (int i = 0; i < img.getWidth(); i++) {
            for (int j = 0; j < img.getHeight(); j++) {
                int a = i - centerX;
                int b = j - centerY;

                int distance = a * a + b * b;
                if (distance < radius) {
                    int rdx = i - redX;
                    int rdy = j - redY;
                    int redDist = (rdx * rdx + rdy * rdy);
                    int redVal = (int) (255 - ((redDist / (float) redRad) * 256));

                    int gdx = i - greenX;
                    int gdy = j - greenY;
                    int greenDist = (gdx * gdx + gdy * gdy);
                    int greenVal = (int) (255 - ((greenDist / (float) greenRad) * 256));

                    int bdx = i - blueX;
                    int bdy = j - blueY;
                    int blueDist = (bdx * bdx + bdy * bdy);
                    int blueVal = (int) (255 - ((blueDist / (float) blueRad) * 256));

                    img.setPixelRGBA(i, j, FastColor.ARGB32.color(255, blueVal, greenVal, redVal));
                } else {
                    img.setPixelRGBA(i, j, 0xFFFFFF);
                }
            }
        }
        return new DynamicTexture(img);
    }
}
