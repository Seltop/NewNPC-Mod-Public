package com.nyfaria.newnpcmod.api;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;

import java.net.URL;
import java.nio.ByteBuffer;

public class NPCData {
    @Nullable
    private URL skinUrl=null;
    @Nullable
    private ByteBuffer cachedSkinData=null;
    private boolean invalidSKinUrl=true;
    private SkinType urlSkinType = SkinType.DEFAULT;
    private String name = "";
    private ResourceLocation fileSkin = new ResourceLocation("textures/entity/steve.png");
    private ResourceLocation fileCape = new ResourceLocation("textures/entity/steve.png");
    @Nullable
    private URL capeUrl = null;
    @Nullable
    private ByteBuffer cachedCapeData = null;
    private boolean invalidCapeUrl = true;
    private boolean showName= true;
    private EntityType<? extends LivingEntity> entityType;

    public NPCData() {
    }

    public URL getSkinUrl() {
        return skinUrl;
    }

    public void setSkinUrl(URL skinUrl) {
        this.skinUrl = skinUrl;
    }

    public ByteBuffer getCachedSkinData() {
        return cachedSkinData;
    }

    public void setCachedSkinData(ByteBuffer cachedSkinData) {
        this.cachedSkinData = cachedSkinData;
    }

    public boolean isInvalidSKinUrl() {
        return invalidSKinUrl;
    }

    public void setInvalidSKinUrl(boolean invalidSKinUrl) {
        this.invalidSKinUrl = invalidSKinUrl;
    }

    public SkinType getUrlSkinType() {
        return urlSkinType;
    }

    public void setUrlSkinType(SkinType urlSkinType) {
        this.urlSkinType = urlSkinType;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public ResourceLocation getFileSkin() {
        return fileSkin;
    }

    public void setFileSkin(ResourceLocation fileSkin) {
        this.fileSkin = fileSkin;
    }

    public ResourceLocation getFileCape() {
        return fileCape;
    }

    public void setFileCape(ResourceLocation fileCape) {
        this.fileCape = fileCape;
    }

    public URL getCapeUrl() {
        return capeUrl;
    }

    public void setCapeUrl(URL capeUrl) {
        this.capeUrl = capeUrl;
    }

    public ByteBuffer getCachedCapeData() {
        return cachedCapeData;
    }

    public void setCachedCapeData(ByteBuffer cachedCapeData) {
        this.cachedCapeData = cachedCapeData;
    }

    public boolean isInvalidCapeUrl() {
        return invalidCapeUrl;
    }

    public void setInvalidCapeUrl(boolean invalidCapeUrl) {
        this.invalidCapeUrl = invalidCapeUrl;
    }

    public boolean isShowName() {
        return showName;
    }

    public void setShowName(boolean showName) {
        this.showName = showName;
    }

    public EntityType<? extends LivingEntity> getEntityType() {
        return entityType;
    }

    public void setEntityType(EntityType<? extends LivingEntity> entityType) {
        this.entityType = entityType;
    }

    public CompoundTag serialize(){
        CompoundTag tag = new CompoundTag();
        if(skinUrl!=null){
            tag.putString("skinUrl",skinUrl.toString());
        }
        if(cachedSkinData!=null){
            tag.putByteArray("cachedSkinData",cachedSkinData.array());
        }
        tag.putBoolean("invalidSKinUrl",invalidSKinUrl);
        tag.putString("urlSkinType",urlSkinType.name());
        tag.putString("name",name);
        tag.putString("fileSkin",fileSkin.toString());
        tag.putString("fileCape",fileCape.toString());
        if(capeUrl!=null){
            tag.putString("capeUrl",capeUrl.toString());
        }
        if(cachedCapeData!=null){
            tag.putByteArray("cachedCapeData",cachedCapeData.array());
        }
        tag.putBoolean("invalidCapeUrl",invalidCapeUrl);
        tag.putBoolean("showName",showName);
        tag.putString("entityType",entityType.getRegistryName().toString());
        return tag;
    }

}
