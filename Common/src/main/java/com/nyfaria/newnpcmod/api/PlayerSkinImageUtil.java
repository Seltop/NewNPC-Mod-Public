package com.nyfaria.newnpcmod.api;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.resources.ResourceLocation;
import org.lwjgl.system.MemoryStack;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.HashMap;
import java.util.Map;

public class PlayerSkinImageUtil {
    private static final Map<ByteBuffer, SkinType> SKIN_TYPES = new HashMap<>();

    public static SkinType guessSkinType(ByteBuffer data) {
        SkinType skinType = SKIN_TYPES.get(data);

        if (skinType != null)
            return skinType;

        try (MemoryStack memoryStack = MemoryStack.stackPush()) {
            ByteBuffer lwjglData = memoryStack.malloc(data.capacity());
            lwjglData.put(data);
            data.rewind();
            lwjglData.rewind();

            try (NativeImage image = NativeImage.read(lwjglData)) {
                int w = image.getWidth();
                int h = image.getHeight();
                if (w == h * 2) {
                    skinType = SkinType.DEFAULT; // it's actually "legacy", but there will always be a filter to convert them into "default".
                } else if (w == h) {
                    int r = Math.max(w / 64, 1);
                    skinType = ((image.getPixelRGBA(55 * r, 20 * r) & 0xFF000000) >>> 24) == 0 ? SkinType.SLIM : SkinType.DEFAULT;
                }
            } catch (IOException e) {
            }
        }

        // Couldn't find it, just go default
        if (skinType == null)
            skinType = SkinType.DEFAULT;

        SKIN_TYPES.put(data, skinType);

        return skinType;
    }

    @SuppressWarnings("ConstantConditions")
    public static ByteBuffer applyLegacySkinFixes(ByteBuffer buffer) {
        try (MemoryStack memoryStack = MemoryStack.stackPush()) {
            ByteBuffer lwjglData = memoryStack.malloc(buffer.capacity());
            lwjglData.put(buffer);
            buffer.rewind();
            lwjglData.rewind();

            try (NativeImage input = NativeImage.read(lwjglData); NativeImage output = new NativeImage(input.getWidth(), input.getWidth(), true)) {
                int r = Math.max(input.getWidth() / 64, 1);
                boolean f = input.getWidth() == input.getHeight() * 2;
                output.copyFrom(input);
                if (f) {
                    output.fillRect(0 * r, 32 * r, 64 * r, 32 * r, 0);
                    output.copyRect(4 * r, 16 * r, 16 * r, 32 * r, 4 * r, 4 * r, true, false);
                    output.copyRect(8 * r, 16 * r, 16 * r, 32 * r, 4 * r, 4 * r, true, false);
                    output.copyRect(0 * r, 20 * r, 24 * r, 32 * r, 4 * r, 12 * r, true, false);
                    output.copyRect(4 * r, 20 * r, 16 * r, 32 * r, 4 * r, 12 * r, true, false);
                    output.copyRect(8 * r, 20 * r, 8 * r, 32 * r, 4 * r, 12 * r, true, false);
                    output.copyRect(12 * r, 20 * r, 16 * r, 32 * r, 4 * r, 12 * r, true, false);
                    output.copyRect(44 * r, 16 * r, -8 * r, 32 * r, 4 * r, 4 * r, true, false);
                    output.copyRect(48 * r, 16 * r, -8 * r, 32 * r, 4 * r, 4 * r, true, false);
                    output.copyRect(40 * r, 20 * r, 0 * r, 32 * r, 4 * r, 12 * r, true, false);
                    output.copyRect(44 * r, 20 * r, -8 * r, 32 * r, 4 * r, 12 * r, true, false);
                    output.copyRect(48 * r, 20 * r, -16 * r, 32 * r, 4 * r, 12 * r, true, false);
                    output.copyRect(52 * r, 20 * r, -8 * r, 32 * r, 4 * r, 12 * r, true, false);
                }

                setAreaOpaque(output, 0 * r, 0 * r, 32 * r, 16 * r);
                if (f)
                    setAreaTransparent(output, 32 * r, 0 * r, 64 * r, 32 * r);
                setAreaOpaque(output, 0 * r, 16 * r, 64 * r, 32 * r);
                setAreaOpaque(output, 16 * r, 48 * r, 48 * r, 64 * r);

                return ByteBuffer.wrap(output.asByteArray());
            } catch (IOException e) {
                return buffer;
            }
        }
    }

    private static void setAreaOpaque(NativeImage image, int x, int y, int width, int height) {
        for (int i = x; i < width; i++)
            for (int j = y; j < height; j++)
                image.setPixelRGBA(i, j, image.getPixelRGBA(i, j) | 0xFF000000);
    }

    private static void setAreaTransparent(NativeImage image, int x, int y, int width, int height) {
        for (int i = x; i < width; i++)
            for (int j = y; j < height; j++)
                if ((image.getPixelRGBA(i, j) >> 24 & 0xFF) < 128)
                    return;

        for (int l = x; l < width; l++)
            for (int i1 = y; i1 < height; i1++)
                image.setPixelRGBA(l, i1, image.getPixelRGBA(l, i1) & 0xFFFFFF);
    }

    public static boolean isValidNativeImage(ByteBuffer data) {
        if(data == null)
            return false;
        try (MemoryStack memoryStack = MemoryStack.stackPush()) {
            ByteBuffer lwjglData = memoryStack.malloc(data.capacity());
            lwjglData.put(data);
            data.rewind();
            lwjglData.rewind();

            try (NativeImage image = NativeImage.read(lwjglData)) {
                return true;
            }
        } catch (Exception e) {
            return false;
        }
    }

//    public static ResourceLocation getSkin(ByteBuffer skinData) {
//        if (skinData == null)
//            return null;
//
//        CustomSkinTexture texture = CustomSkinManager.getOrCreateSkinTexture(skinData);
//        return texture == null ? null : texture.getLocation();
//    }
}
