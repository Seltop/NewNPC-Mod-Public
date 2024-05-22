package com.nyfaria.newnpcmod.api;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import com.mojang.authlib.minecraft.MinecraftSessionService;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import org.apache.commons.io.IOUtils;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.system.MemoryStack;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.ByteBuffer;
import java.util.HashMap;
import java.util.Map;

public class SkinDownloader {
    public static final DynamicCommandExceptionType ERROR_PROFILE_NOT_FOUND = new DynamicCommandExceptionType(arg1 ->
            Component.translatable("error.newnpcmod.profile_not_found", arg1));


    public static String getSkinFromUserName(String username, MinecraftServer server) throws Exception{
        GameProfile gameProfile = server.getProfileCache().get(username).orElse(null);

        if (gameProfile == null)
            throw ERROR_PROFILE_NOT_FOUND.create(username);

        MinecraftSessionService sessionService = server.getSessionService();
        GameProfile filledProfile = sessionService.fillProfileProperties(gameProfile, true);
        MinecraftProfileTexture skinProfileTexture = sessionService.getTextures(filledProfile, true).get(MinecraftProfileTexture.Type.SKIN);
        return skinProfileTexture.getUrl();
    }
    public static ByteBuffer getTextureBufferFromURL(String url) throws IOException {
        return ByteBuffer.wrap(IOUtils.toByteArray(new URL(url)));
    }
    public static ByteBuffer getCapeTextureBufferFromURL(String url) throws IOException {
        BufferedImage image = ImageIO.read(new URL(url));
        BufferedImage resizedImage = new BufferedImage(512, 256, BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics2D = resizedImage.createGraphics();
        graphics2D.drawImage(image, 0, 0, 512, 256, null);
        graphics2D.dispose();
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(resizedImage, "png", baos);
        return ByteBuffer.wrap(baos.toByteArray());
    }
}
