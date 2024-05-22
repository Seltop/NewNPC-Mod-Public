package com.nyfaria.newnpcmod.api;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.platform.TextureUtil;
import com.mojang.blaze3d.systems.RenderSystem;
import com.nyfaria.newnpcmod.Constants;
import net.minecraft.client.renderer.texture.SimpleTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import org.lwjgl.system.MemoryStack;

import java.io.IOException;
import java.lang.ref.WeakReference;
import java.nio.ByteBuffer;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

public class CustomSkinTexture extends SimpleTexture {
    private static final Set<UUID> usedIds = new HashSet<>();
    private final WeakReference<ByteBuffer> dataRef;

    public static CustomSkinTexture create(String name, ByteBuffer data) {
        return new CustomSkinTexture(new ResourceLocation(Constants.MODID, String.format("textures/generated/%s", name)), data);
    }
    public static CustomSkinTexture createLunarCapeTexture(String name, ByteBuffer data) {
        return new CustomSkinTexture(new ResourceLocation(Constants.MODID, String.format("textures/generated/%s", name)), data);
    }

    private CustomSkinTexture(ResourceLocation location, ByteBuffer data) {
        super(location);
        this.dataRef = new WeakReference<>(Objects.requireNonNull(data));
    }

    public ResourceLocation getLocation() {
        return this.location;
    }

    public NativeImage asNative(){
        ByteBuffer data = this.dataRef.get();

        if (data == null)
            return null;

        try (MemoryStack memoryStack = MemoryStack.stackPush()) {
            ByteBuffer lwjglData = memoryStack.malloc(data.capacity());
            lwjglData.put(data);
            data.rewind();
            lwjglData.rewind();
            return NativeImage.read(lwjglData);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
    @Override
    public void load(ResourceManager manager) {
        ByteBuffer data = this.dataRef.get();

        if (data == null)
            return;

        try (MemoryStack memoryStack = MemoryStack.stackPush()) {
            ByteBuffer lwjglData = memoryStack.malloc(data.capacity());
            lwjglData.put(data);
            data.rewind();
            lwjglData.rewind();
            NativeImage image = NativeImage.read(lwjglData);

            if (RenderSystem.isOnRenderThreadOrInit()) {
                upload(image);
            } else {
                RenderSystem.recordRenderCall(() -> upload(image));
            }
        } catch (Exception ignored) {
        }
    }

    private void upload(NativeImage image) {
        TextureUtil.prepareImage(getId(), 0, image.getWidth(), image.getHeight());
        image.upload(0, 0, 0, true);
    }
}
