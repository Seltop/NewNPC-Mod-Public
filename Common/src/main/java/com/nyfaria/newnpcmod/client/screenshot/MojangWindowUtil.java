package com.nyfaria.newnpcmod.client.screenshot;

import com.mojang.blaze3d.platform.Window;
import net.minecraft.client.Minecraft;

public final class MojangWindowUtil {
    public MojangWindowUtil() {
    }

    public static void frameBufferResize(Window window, int width, int height) {
        int prevWidth = window.getWidth();
        int prevHeight = window.getHeight();
        if (width != 0 && height != 0) {
            window.setWidth(width);
            window.setHeight(height);
            if (window.getScreenWidth() != prevWidth || window.getScreenHeight() != prevHeight) {
                Minecraft.getInstance().resizeDisplay();
            }
        }
    }
}
